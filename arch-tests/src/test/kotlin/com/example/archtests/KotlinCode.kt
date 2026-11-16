package com.example.archtests

/**
 * Код без комментариев и содержимого строк: правила, которые ищут по тексту, не должны срабатывать
 * на `// раньше тут был Thread.sleep(…)` или на строку с примером в KDoc.
 *
 * Длина и переводы строк сохраняются — номер строки совпадения тот же, что в исходнике.
 * Кавычки остаются на месте, содержимое строк заменяется пробелами: `hasTestTag("x")` → `hasTestTag(" ")`.
 */
object KotlinCode {
    fun strip(text: String): String {
        val out = StringBuilder(text.length)
        var i = 0
        fun blank(c: Char) = if (c == '\n') '\n' else ' '
        while (i < text.length) {
            val c = text[i]
            val next = text.getOrNull(i + 1)
            when {
                c == '/' && next == '/' -> {
                    while (i < text.length && text[i] != '\n') { out.append(' '); i++ }
                }
                c == '/' && next == '*' -> {
                    var depth = 0
                    while (i < text.length) {
                        if (text.startsWith("/*", i)) { depth++; out.append("  "); i += 2; continue }
                        if (text.startsWith("*/", i)) { depth--; out.append("  "); i += 2; if (depth == 0) break; continue }
                        out.append(blank(text[i])); i++
                    }
                }
                text.startsWith("\"\"\"", i) -> {
                    out.append("\"\"\""); i += 3
                    while (i < text.length && !text.startsWith("\"\"\"", i)) { out.append(blank(text[i])); i++ }
                    if (i < text.length) { out.append("\"\"\""); i += 3 }
                }
                c == '"' -> {
                    out.append('"'); i++
                    while (i < text.length && text[i] != '"' && text[i] != '\n') {
                        if (text[i] == '\\' && i + 1 < text.length) { out.append("  "); i += 2; continue }
                        out.append(' '); i++
                    }
                    if (i < text.length && text[i] == '"') { out.append('"'); i++ }
                }
                c == '\'' && (next != null) && (text.getOrNull(i + 2) == '\'' || (next == '\\' && text.getOrNull(i + 3) == '\'')) -> {
                    val len = if (next == '\\') 4 else 3
                    out.append('\''); repeat(len - 2) { out.append(' ') }; out.append('\''); i += len
                }
                else -> { out.append(c); i++ }
            }
        }
        return out.toString()
    }

    /** Номер строки (с 1) для смещения в тексте. */
    fun lineAt(text: String, offset: Int) = text.substring(0, offset).count { it == '\n' } + 1
}
