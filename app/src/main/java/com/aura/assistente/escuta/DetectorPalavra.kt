package com.aura.assistente.escuta

import android.content.Context
import android.util.Log
import com.aura.assistente.core.Config
import com.openwakeword.OpenWakeWord

/**
 * Deteccao da palavra-chave NO PROPRIO APARELHO com a biblioteca
 * openWakeWord (open source, Apache 2.0).
 *
 * Sem chave, sem conta, sem assinatura e sem limite de treinos.
 * Nenhum audio sai do celular: a analise roda em um buffer de memoria
 * que e continuamente sobrescrito, igual ao funcionamento da Alexa.
 *
 * O pipeline tem tres etapas (todas locais):
 *   1. melspectrogram.onnx   - audio 16 kHz -> espectrograma mel
 *   2. embedding_model.onnx  - espectrograma -> vetor de 96 numeros
 *   3. classificador .onnx   - confianca de 0 a 1 por quadro de 80 ms
 */
class DetectorPalavra(private val ctx: Context) {

    private var detector: OpenWakeWord? = null

    /** Chamado quando a palavra-chave e detectada. */
    var aoDetectar: (() -> Unit)? = null

    /** Chamado com a pontuacao de cada quadro (util para depurar). */
    var aoPontuar: ((Float) -> Unit)? = null

    val estaLigado: Boolean get() = detector != null

    /**
     * Liga a escuta. Precisa ser chamada com o app visivel e a permissao
     * RECORD_AUDIO concedida (exigencia do Android 14 e superior para
     * servicos de microfone).
     */
    fun ligar(): Resultado {
        if (detector != null) return Resultado.JaLigado

        return try {
            val construtor = OpenWakeWord.Builder(ctx)
                .setThreshold(Config.LIMITE_DETECCAO)
                .setDebounceMs(Config.INTERVALO_DETECCAO)

            val usouPersonalizado =
                Config.USAR_MODELO_PERSONALIZADO && temArquivoPersonalizado()

            if (usouPersonalizado) {
                construtor.setModelAsset(Config.ARQUIVO_ONNX)
            } else {
                construtor.setModel(modeloEmbutido())
            }

            detector = construtor.build()
            detector?.start { pontuacao ->
                aoPontuar?.invoke(pontuacao)
                aoDetectar?.invoke()
            }

            Resultado.Ligado(usouPersonalizado)
        } catch (e: Exception) {
            Log.e("Aura", "Falha ao iniciar openWakeWord", e)
            detector = null
            Resultado.Erro(e.message ?: "falha desconhecida")
        }
    }

    fun desligar() {
        try {
            detector?.stop()
            detector?.release()
        } catch (e: Exception) {
            // o servico pode ter sido encerrado pelo sistema antes disto
        }
        detector = null
    }

    private fun temArquivoPersonalizado(): Boolean =
        try {
            ctx.assets.list("")?.contains(Config.ARQUIVO_ONNX) == true
        } catch (e: Exception) { false }

    private fun modeloEmbutido(): OpenWakeWord.BuiltInModel =
        when (Config.MODELO_EMBUTIDO.uppercase()) {
            "ALEXA"       -> OpenWakeWord.BuiltInModel.ALEXA
            "HEY_MYCROFT" -> OpenWakeWord.BuiltInModel.HEY_MYCROFT
            else          -> OpenWakeWord.BuiltInModel.HEY_JARVIS
        }

    /** Resultado da tentativa de ligar a escuta. */
    sealed class Resultado {
        /** palavraPersonalizada = true quando usou o modelo treinado "Aura". */
        data class Ligado(val palavraPersonalizada: Boolean) : Resultado()
        object JaLigado : Resultado()
        data class Erro(val motivo: String) : Resultado()
    }
}
