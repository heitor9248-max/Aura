package com.aura.assistente.voz

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import java.util.Locale

/** Escuta o usuario e fala as respostas da Aura. */
class Voz(ctx: Context) {

    private var tts: TextToSpeech? = null
    private var prontaTTS = false
    private var reconhecedor: SpeechRecognizer? = null
    private val contexto = ctx.applicationContext

    var aoOuvir: ((String) -> Unit)? = null
    var aoMudarEstado: ((Boolean) -> Unit)? = null   // true = ouvindo

    init {
        tts = TextToSpeech(contexto) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale("pt", "BR")
                tts?.setSpeechRate(1.02f)
                prontaTTS = true
            }
        }
    }

    fun falar(texto: String) {
        if (!prontaTTS || texto.isBlank()) return
        tts?.speak(texto, TextToSpeech.QUEUE_FLUSH, null, "aura")
    }

    fun pararDeFalar() {
        tts?.stop()
    }

    /** Comeca a escutar o microfone. */
    fun ouvir() {
        if (!SpeechRecognizer.isRecognitionAvailable(contexto)) {
            aoOuvir?.invoke("")
            return
        }
        if (reconhecedor == null) {
            reconhecedor = SpeechRecognizer.createSpeechRecognizer(contexto)
            reconhecedor?.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    aoMudarEstado?.invoke(true)
                }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() { aoMudarEstado?.invoke(false) }
                override fun onError(error: Int) {
                    aoMudarEstado?.invoke(false)
                    aoOuvir?.invoke("")
                }
                override fun onResults(results: Bundle?) {
                    aoMudarEstado?.invoke(false)
                    val listas = results?.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION)
                    aoOuvir?.invoke(listas?.firstOrNull().orEmpty())
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }

        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "pt-BR")
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        reconhecedor?.startListening(i)
    }

    fun pararDeOuvir() {
        reconhecedor?.stopListening()
        aoMudarEstado?.invoke(false)
    }

    fun liberar() {
        reconhecedor?.destroy()
        reconhecedor = null
        tts?.shutdown()
        tts = null
    }
}
