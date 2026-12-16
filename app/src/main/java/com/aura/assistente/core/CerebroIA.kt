package com.aura.assistente.core

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Conversa com o provedor de inteligencia artificial escolhido.
 * Historico simples mantido em memoria para dar contexto a conversa.
 */
class CerebroIA {

    private val cliente = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(40, TimeUnit.SECONDS)
        .build()

    private val historico = mutableListOf<Pair<String, String>>() // "user"/"model" -> texto

    /** Envia a pergunta e devolve a resposta em texto puro. */
    suspend fun perguntar(pergunta: String): String = withContext(Dispatchers.IO) {
        if (!Config.temChave) return@withContext MODO_BASICO

        val resposta = try {
            when (Config.PROVEDOR.lowercase()) {
                "gemini" -> chamarGemini(pergunta)
                "groq"   -> chamarCompativelOpenAI(
                    "https://api.groq.com/openai/v1/chat/completions",
                    Config.MODELO_GROQ, pergunta)
                "openai" -> chamarCompativelOpenAI(
                    "https://api.openai.com/v1/chat/completions",
                    Config.MODELO_OPENAI, pergunta)
                else -> "Provedor de inteligencia artificial nao configurado."
            }
        } catch (e: Exception) {
            "Nao consegui falar com o servidor agora. Verifique sua internet."
        }

        historico.add("user" to pergunta)
        historico.add("model" to resposta)
        if (historico.size > 20) historico.subList(0, 4).clear()
        return@withContext resposta
    }

    private fun chamarGemini(pergunta: String): String {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/" +
                Config.MODELO_GEMINI + ":generateContent?key=" + Config.CHAVE_API

        val contents = JSONArray()
        historico.takeLast(10).forEach { (papel, texto) ->
            contents.put(JSONObject().apply {
                put("role", if (papel == "user") "user" else "model")
                put("parts", JSONArray().put(JSONObject().put("text", texto)))
            })
        }
        contents.put(JSONObject().apply {
            put("role", "user")
            put("parts", JSONArray().put(JSONObject().put("text", pergunta)))
        })

        val corpo = JSONObject().apply {
            put("contents", contents)
            put("systemInstruction", JSONObject().apply {
                put("parts", JSONArray().put(
                    JSONObject().put("text", Config.PERSONALIDADE)))
            })
            put("generationConfig", JSONObject().apply {
                put("temperature", 0.7)
                put("maxOutputTokens", 300)
            })
        }

        val req = Request.Builder().url(url)
            .post(corpo.toString().toRequestBody("application/json".toMediaType()))
            .build()

        cliente.newCall(req).execute().use { r ->
            val txt = r.body?.string().orEmpty()
            if (!r.isSuccessful) return "Erro na inteligencia artificial (${r.code})."
            val candidatos = JSONObject(txt).optJSONArray("candidates") ?: return "Sem resposta."
            val partes = candidatos.optJSONObject(0)
                ?.optJSONObject("content")?.optJSONArray("parts") ?: return "Sem resposta."
            return partes.optJSONObject(0)?.optString("text").orEmpty().trim()
        }
    }

    private fun chamarCompativelOpenAI(url: String, modelo: String, pergunta: String): String {
        val mensagens = JSONArray()
        mensagens.put(JSONObject().apply {
            put("role", "system"); put("content", Config.PERSONALIDADE)
        })
        historico.takeLast(10).forEach { (papel, texto) ->
            mensagens.put(JSONObject().apply {
                put("role", if (papel == "user") "user" else "assistant")
                put("content", texto)
            })
        }
        mensagens.put(JSONObject().apply { put("role", "user"); put("content", pergunta) })

        val corpo = JSONObject().apply {
            put("model", modelo)
            put("messages", mensagens)
            put("temperature", 0.7)
            put("max_tokens", 300)
        }

        val req = Request.Builder().url(url)
            .addHeader("Authorization", "Bearer " + Config.CHAVE_API)
            .post(corpo.toString().toRequestBody("application/json".toMediaType()))
            .build()

        cliente.newCall(req).execute().use { r ->
            val txt = r.body?.string().orEmpty()
            if (!r.isSuccessful) return "Erro na inteligencia artificial (${r.code})."
            return JSONObject(txt).optJSONArray("choices")
                ?.optJSONObject(0)?.optJSONObject("message")
                ?.optString("content").orEmpty().trim()
        }
    }

    fun limparHistorico() = historico.clear()

    companion object {
        const val MODO_BASICO =
            "Ainda nao tenho inteligencia artificial configurada, " +
            "mas posso abrir aplicativos, fazer calculos, criar alarmes " +
            "e controlar o celular para voce."
    }
}
