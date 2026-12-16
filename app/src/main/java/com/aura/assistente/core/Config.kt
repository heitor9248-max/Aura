package com.aura.assistente.core

/**
 * CONFIGURACAO DA AURA
 * ==================================================================
 * Esta versao usa a biblioteca openWakeWord (open source, sem chave,
 * sem conta, sem limite de treinos). A deteccao da palavra-chave roda
 * 100% no aparelho: nenhum audio sai do celular.
 *
 * Unica chave aqui e a da INTELIGENCIA ARTIFICIAL, que e opcional.
 * Sem ela, a Aura funciona no MODO BASICO: comandos de celular,
 * calculos, alarmes, lembretes e lanterna.
 * ==================================================================
 */
object Config {

    // ---------------------------------------------------------------
    // 1. IDENTIDADE
    // ---------------------------------------------------------------
    const val NOME_ASSISTENTE = "Aura"

    // ---------------------------------------------------------------
    // 2. INTELIGENCIA ARTIFICIAL (opcional)
    //    Provedores: "gemini", "groq" ou "openai"
    //      Gemini: https://aistudio.google.com/app/apikey  (gratuito)
    //      Groq:   https://console.groq.com/keys           (gratuito)
    //      OpenAI: https://platform.openai.com/api-keys    (pago)
    // ---------------------------------------------------------------
    const val PROVEDOR = "groq"
    const val CHAVE_API = ". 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"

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

    // Nome antigo, mantido para compatibilidade
    val temChave: Boolean get() = temChaveIA

    // ---------------------------------------------------------------
    // 3. ESCUTA CONTINUA (palavra-chave)
    //
    //    openWakeWord NAO precisa de chave nem de conta. Os modelos ja
    //    vem embutidos na biblioteca.
    //
    //    MODELO_EMBUTIDO - escolha um dos modelos prontos:
    //        "HEY_JARVIS"  -> "Hey Jarvis"
    //        "ALEXA"       -> "Alexa"
    //        "HEY_MYCROFT" -> "Hey Mycroft"
    //
    //    MODELO_PERSONALIZADO - para a palavra "Aura":
    //        O modelo precisa ser treinado fora do app (no notebook
    //        oficial da openWakeWord, no Google Colab, de graca) e
    //        colocado na pasta assets com o nome abaixo. Enquanto o
    //        arquivo nao existir, o app usa o MODELO_EMBUTIDO.
    //
    //        Arquivo esperado: app/src/main/assets/aura.onnx
    // ---------------------------------------------------------------
    const val MODELO_EMBUTIDO = "HEY_JARVIS"
    const val ARQUIVO_ONNX = "aura.onnx"
    const val USAR_MODELO_PERSONALIZADO = false

    /** 0.01 a 0.99. Menor = mais sensivel. 0.5 e equilibrado. */
    const val LIMITE_DETECCAO = 0.5f

    /** Tempo minimo entre duas deteccoes, em milissegundos. */
    const val INTERVALO_DETECCAO = 2000L

    /** Segundos que a Aura continua ouvindo depois de cada comando. */
    const val SEGUNDOS_CONVERSA = 8
}
