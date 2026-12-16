package com.aura.assistente.core

/**
 * CONFIGURACAO DA AURA
 * ==================================================================
 * Provedor atual: CLAUDE (Anthropic).
 * Chave comeca com sk-ant-  e exige credito na conta.
 * ==================================================================
 */
object Config {

    const val NOME_ASSISTENTE = "Aura"

    // ---------------------------------------------------------------
    // INTELIGENCIA ARTIFICIAL - CLAUDE
    //    Chave: https://console.anthropic.com/settings/keys
    // ---------------------------------------------------------------
    const val PROVEDOR = "claude"

    /** COLE A CHAVE DO CLAUDE AQUI, entre as aspas. */
    const val CHAVE_API = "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 "

    const val MODELO_CLAUDE = "claude-sonnet-4-5"
    const val MODELO_GEMINI = "gemini-2.0-flash"
    const val MODELO_GROQ   = "llama-3.3-70b-versatile"
    const val MODELO_OPENAI = "gpt-4o-mini"

    const val PERSONALIDADE = """
Voce e a Aura, uma assistente virtual brasileira, simpatica, direta e prestativa.
Responda SEMPRE em portugues do Brasil, de forma curta e clara (no maximo 3 frases),
porque suas respostas serao faladas em voz alta.
Nunca use marcacao, asteriscos, emojis ou listas: apenas texto corrido e natural.
Se nao souber algo, diga que nao sabe. Nunca invente dados.
"""

    val temChaveIA: Boolean
        get() = CHAVE_API.isNotBlank() && CHAVE_API != "COLE_SUA_CHAVE_AQUI"

    val temChave: Boolean get() = temChaveIA

    // ---------------------------------------------------------------
    // ESCUTA CONTINUA (palavra-chave) - sem chave nenhuma
    // ---------------------------------------------------------------
    const val MODELO_EMBUTIDO = "HEY_JARVIS"
    const val ARQUIVO_ONNX = "aura.onnx"
    const val USAR_MODELO_PERSONALIZADO = false

    const val LIMITE_DETECCAO = 0.5f
    const val INTERVALO_DETECCAO = 2000L
    const val SEGUNDOS_CONVERSA = 8
}
