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
import com.aura.assistente.AuraBotao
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
 * Liga a voz, os comandos de celular, a inteligencia artificial,
 * a escuta continua da palavra-chave e o botao flutuante.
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

    private val _escutaContinua = mutableStateOf(false)
    val escutaContinua get() = _escutaContinua

    private val _aviso = mutableStateOf("")
    val aviso get() = _aviso

    private var conversaAberta = false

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
        voz.aoMudarEstado = { estado ->
            _ouvindo.value = estado
            mostrarBotao(estado)
        }
        voz.aoOuvir = { texto ->
            if (texto.isNotBlank()) tratar(texto, ecoar = true)
            else if (conversaAberta) encerrarConversa()
        }

        val filtro = IntentFilter(ServicoEscuta.ACAO_ATUALIZAR)
        ContextCompat.registerReceiver(app, receptor, filtro,
            ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    /** Mostra ou esconde o botao flutuante conforme o estado da escuta. */
    private fun mostrarBotao(ouvindoAgora: Boolean) {
        try {
            if (ouvindoAgora) AuraBotao.mostrar(getApplication())
            else AuraBotao.esconder(getApplication())
        } catch (e: Exception) {
            // Sem a permissao "Exibir sobre outros apps" o Android recusa.
        }
    }

    private fun acordouComPalavra() {
        _conversa.add(Mensagem("voce", "(Aura)"))
        conversaAberta = true
        _ouvindo.value = true
        mostrarBotao(true)
        ouvir()
    }

    private fun encerrarConversa() {
        conversaAberta = false
        _ouvindo.value = false
        mostrarBotao(false)
        if (_escutaContinua.value) ServicoEscuta.iniciar(getApplication())
    }

    fun ligarEscutaContinua() {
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

    fun ouvir() {
        mostrarBotao(true)
        voz.ouvir()
    }

    fun parar() {
        voz.pararDeOuvir()
        voz.pararDeFalar()
        _processando.value = false
        conversaAberta = false
        mostrarBotao(false)
    }

    fun enviar(texto: String) {
        if (texto.isBlank()) return
        tratar(texto, ecoar = true)
    }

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
        mostrarBotao(true)
        viewModelScope.launch {
            responder(cerebro.perguntar(frase))
            _processando.value = false
            mostrarBotao(false)
        }
    }

    private fun responder(texto: String) {
        _conversa.add(Mensagem("aura", texto))
        voz.falar(texto)
        if (conversaAberta) {
            _ouvindo.value = false
            conversaAberta = false
            mostrarBotao(false)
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
