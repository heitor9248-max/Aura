package com.aura.assistente.core

/** Resolve calculos falados: "quanto e 12 vezes 8". */
object Calculadora {

    private val palavras = mapOf(
        "mais" to "+", "menos" to "-", "vezes" to "*", "multiplicado por" to "*",
        "dividido por" to "/", "dividido" to "/", "por cento de" to "*0.01*"
    )

    fun calcular(frase: String): String? {
        var f = frase.lowercase()
            .replace("quanto e", "").replace("quanto é", "")
            .replace("calcule", "").replace("qual e o resultado de", "")
            .replace(",", ".").trim()
        if (f.isBlank()) return null

        // "por cento de" precisa vir antes de "por"
        f = f.replace("por cento de", "*0.01*")
        palavras.forEach { (p, s) -> if (p != "por cento de") f = f.replace(p, s) }

        val expressao = f.replace(Regex("[^0-9+\-*/(). ]"), "").trim()
        if (expressao.isBlank() || !expressao.any { it.isDigit() }) return null
        if (!expressao.any { it in "+-*/" }) return null
        return try {
            "O resultado e " + formatar(avaliar(expressao))
        } catch (e: Exception) { null }
    }

    /** Parser simples com precedencia de * e /. */
    private fun avaliar(expr: String): Double {
        val limpa = expr.replace(" ", "")
        val termos = mutableListOf<Double>()
        val ops = mutableListOf<Char>()
        var num = StringBuilder()
        for (c in limpa) {
            if (c.isDigit() || c == '.') num.append(c)
            else {
                if (num.isNotEmpty()) { termos.add(num.toString().toDouble()); num = StringBuilder() }
                ops.add(c)
            }
        }
        if (num.isNotEmpty()) termos.add(num.toString().toDouble())

        var i = 0
        while (i < ops.size) {
            val op = ops[i]
            if (op == '*' || op == '/') {
                val a = termos[i]; val b = termos[i + 1]
                val r = if (op == '*') a * b else a / b
                termos[i] = r; termos.removeAt(i + 1); ops.removeAt(i)
            } else i++
        }
        var resultado = termos[0]
        ops.forEachIndexed { idx, op ->
            resultado = if (op == '+') resultado + termos[idx + 1] else resultado - termos[idx + 1]
        }
        return resultado
    }

    private fun formatar(v: Double): String =
        if (v == v.toLong().toDouble()) v.toLong().toString()
        else "%.2f".format(v).replace(".", ",")
}
