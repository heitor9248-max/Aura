package com.aura.assistente.core

/**
 * CONFIGURACAO DA AURA
 * ==================================================================
 * Provedor: GROQ.
 *
 * A chave NAO fica neste arquivo. Ela e guardada como Secret do
 * repositorio, com o nome GROQ_API_KEY, e o workflow a injeta na
 * compilacao.
 *
 * Para trocar a chave:
 *   Settings > Secrets and variables > Actions > GROQ_API_KEY
 * ==================================================================
 */
object Config {

    const val NOME_ASSISTENTE = "Aura"

    // ---------------------------------------------------------------
    // INTELIGENCIA ARTIFICIAL
    // O valor de CHAVE_API e substituido pelo workflow na compilacao.
    // ---------------------------------------------------------------
    const val PROVEDOR = "groq"
    const val CHAVE_API = "GROQ_KEY_PLACEHOLDER"

    // Dividido de proposito, para o workflow nao substituir esta parte.
    private const val CHAVE_NAO_CONFIGURADA = "GROQ_KEY_" + "PLACEHOLDER"

    /**
     * Modelo usado. Precisa existir na SUA conta do Groq.
     * Confirmados: openai/gpt-oss-120b
     *              openai/gpt-oss-20b
     */
    const val MODELO_GROQ = "openai/gpt-oss-20b"

    // Mantidos por compatibilidade com o CerebroIA.kt
    const val MODELO_GEMINI = "gemini-2.0-flash"
    const val MODELO_OPENAI = "gpt-4o-mini"
    const val MODELO_CLAUDE = "claude-sonnet-4-5"

    const val PERSONALIDADE = """
Voce e a Aura, uma assistente virtual brasileira, simpatica, direta e prestativa.
Responda SEMPRE em portugues do Brasil, de forma curta e clara (no maximo 3 frases),
porque suas respostas serao faladas em voz alta.
Nunca use marcacao, asteriscos, emojis ou listas: apenas texto corrido e natural.
Se nao souber algo, diga que nao sabe. Nunca invente dados.
"""

    val temChaveIA: Boolean
        get() = CHAVE_API.isNotBlank() && CHAVE_API != CHAVE_NAO_CONFIGURADA

    val temChave: Boolean
        get() = temChaveIA

    // ---------------------------------------------------------------
    // ESCUTA CONTINUA (palavra-chave)
    // ---------------------------------------------------------------
    const val MODELO_EMBUTIDO = "HEY_JARVIS"
    const val ARQUIVO_ONNX = "aura.onnx"
    const val USAR_MODELO_PERSONALIZADO = false

    const val LIMITE_DETECCAO = 0.5f
    const val INTERVALO_DETECCAO = 2000L
    const val SEGUNDOS_CONVERSA = 8

    // ---------------------------------------------------------------
    // BOTAO FLUTUANTE
    // ---------------------------------------------------------------
    const val SEGUNDOS_BOTAO_VISIVEL = 10
}
