package com.aura.assistente.ui

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aura.assistente.core.Calculadora
import com.aura.assistente.core.CerebroIA
import com.aura.assistente.core.ComandosCelular
import com.aura.assistente.core.Config
import com.aura.assistente.core.Lembretes
import com.aura.assistente.escuta.ServicoEscuta
import com.aura.assistente.voz.Voz
import kotlinx.coroutines.launch

data class Mensagem(val de: String, val texto: String)

/**
 * Liga a voz, os comandos de celular, a inteligencia artificial e a
 * escuta continua da palavra-chave.
 *
 * Fluxo da escuta continua (igual ao da Alexa):
 *   servico escuta "Aura" -> detecta -> avisa a tela -> a Aura acorda,
 *   escuta o comando -> responde -> volta a escutar "Aura".
 */
class AuraViewModel(app: Application) : AndroidViewModel(app) {

    val voz = Voz(app)
    private val cerebro = CerebroIA()
    private val comandos = ComandosCelular(app)

    private val _conversa = mutableStateListOf(
        Mensagem("aura",
            "Oi! Eu sou a Aura. Toque no microfone, escreva aqui embaixo, " +
            "ou ligue a escuta continua e so diga meu nome.")
    )
    val conversa get() = _conversa

    private val _ouvindo = mutableStateOf(false)
    val ouvindo get() = _ouvindo

    private val _processando = mutableStateOf(false)
    val processando get() = _processando

    /** Escuta continua ligada (servico rodando). */
    private val _escutaContinua = mutableStateOf(false)
    val escutaContinua get() = _escutaContinua

    /** Texto curto mostrado abaixo da esfera. */
    private val _aviso = mutableStateOf("")
    val aviso get() = _aviso

    /** Conversa encadeada: depois de acordar, escuta sem repetir "Aura". */
    private var conversaAberta = false

    // ------------------------------------------------------------ Servico
    private val receptor = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            val texto = intent?.getStringExtra(ServicoEscuta.EXTRA_TEXTO).orEmpty()
            if (texto == ServicoEscuta.EXTRA_PALAVRA_DETECTADA) {
                acordouComPalavra()
            } else if (texto.isNotBlank()) {
                _aviso.value = texto
                if (texto.contains("ativa", ignoreCase = true)) {
                    _escutaContinua.value = true
                }
            }
        }
    }

    init {
        voz.aoMudarEstado = { _ouvindo.value = it }
        voz.aoOuvir = { texto ->
            if (texto.isNotBlank()) tratar(texto, ecoar = true)
            // Em conversa encadeada, volta a escutar sozinha
            else if (conversaAberta) encerrarConversa()
        }

        val filtro = IntentFilter(ServicoEscuta.ACAO_ATUALIZAR)
        ContextCompat.registerReceiver(app, receptor, filtro,
            ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    /** A palavra "Aura" foi detectada pelo servico. */
    private fun acordouComPalavra() {
        _conversa.add(Mensagem("voce", "(Aura)"))
        conversaAberta = true
        _ouvindo.value = true
        ouvir()
    }

    private fun encerrarConversa() {
        conversaAberta = false
        _ouvindo.value = false
        if (_escutaContinua.value) ServicoEscuta.iniciar(getApplication())
    }

    fun ligarEscutaContinua() {
        if (false) {
            _aviso.value = "A escuta continua esta pronta para uso: nenhuma chave e necessaria."
            _conversa.add(Mensagem("aura", _aviso.value))
            return
        }
        ServicoEscuta.iniciar(getApplication())
        _escutaContinua.value = true
        _aviso.value = "Escuta continua ligada. Diga \"Aura\" a qualquer momento."
        _conversa.add(Mensagem("aura", _aviso.value))
    }

    fun desligarEscutaContinua() {
        ServicoEscuta.parar(getApplication())
        _escutaContinua.value = false
        _aviso.value = "Escuta continua desligada."
        _conversa.add(Mensagem("aura", _aviso.value))
    }

    // ------------------------------------------------------------ Voz
    fun ouvir() = voz.ouvir()

    fun parar() {
        voz.pararDeOuvir()
        voz.pararDeFalar()
        _processando.value = false
        conversaAberta = false
    }

    fun enviar(texto: String) {
        if (texto.isBlank()) return
        tratar(texto, ecoar = true)
    }

    // ------------------------------------------------------------ Logica
    private fun tratar(frase: String, ecoar: Boolean = true) {
        if (ecoar) _conversa.add(Mensagem("voce", frase))

        val f = frase.lowercase().trim()

        if (f.contains("me lembre") || f.contains("me lembra")) {
            responder(criarLembrete(frase)); return
        }
        if (f.contains("meus lembretes") || f.contains("listar lembretes")) {
            responder(Lembretes.listar(getApplication())); return
        }
        if (f.contains("quanto e") || f.contains("quanto é") ||
            f.contains("calcule") || f.contains("resultado de")) {
            Calculadora.calcular(frase)?.let { responder(it); return }
        }

        comandos.executar(frase)?.let { responder(it); return }

        _processando.value = true
        viewModelScope.launch {
            responder(cerebro.perguntar(frase))
            _processando.value = false
        }
    }

    private fun responder(texto: String) {
        _conversa.add(Mensagem("aura", texto))
        voz.falar(texto)
        // Depois de responder, volta a escutar "Aura" se a escuta estiver ligada
        if (conversaAberta) {
            _ouvindo.value = false
            conversaAberta = false
            if (_escutaContinua.value) ServicoEscuta.iniciar(getApplication())
        }
    }

    private fun criarLembrete(frase: String): String {
        val texto = frase.substringAfter("me lembre de", frase)
            .substringAfter("me lembre", frase)
            .substringAfter("me lembra de", frase)
            .substringAfter("me lembra", frase)
            .trim()
        val regex = Regex("""(?:as|às)?\s*(\d{1,2})\s*(?:h|:|e)\s*(\d{2})?""")
        val achado = regex.find(frase.lowercase())
        val hora = achado?.groupValues?.get(1)?.toIntOrNull() ?: 9
        val minuto = achado?.groupValues?.get(2)?.toIntOrNull() ?: 0
        val limpo = texto.replace(regex, "").trim().ifBlank { "Lembrete" }
        return Lembretes.criar(getApplication(), limpo, hora, minuto)
    }

    fun limparConversa() {
        _conversa.clear()
        cerebro.limparHistorico()
        _conversa.add(Mensagem("aura", "Conversa reiniciada. Como posso ajudar?"))
    }

    fun nome() = Config.NOME_ASSISTENTE

    override fun onCleared() {
        try { getApplication<Application>().unregisterReceiver(receptor) } catch (e: Exception) {}
        voz.liberar()
        super.onCleared()
    }
}
