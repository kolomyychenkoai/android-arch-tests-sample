package com.example.archtests

import com.lemonappdev.konsist.api.container.KoScope
import com.lemonappdev.konsist.api.provider.KoLocationProvider
import com.lemonappdev.konsist.api.provider.KoPathProvider

/** Нарушение: файл от корня проекта, строка, что не так. */
data class Violation(val rule: String, val path: String, val line: Int, val message: String) {
    override fun toString() = "$path:$line: [$rule] $message"
}

/**
 * Правило: имя, что требует и проверка.
 *
 * Проверка возвращает список нарушений, а не падает сама: так одно правило даёт и проверку,
 * и список исключений, и сводку, и проверку плохих примеров.
 *
 * [subjects] — сколько вещей правило проверяет. Если ноль — это тоже нарушение: правило не должно
 * молча проходить, когда переименовали пакет или базовый класс.
 */
class Rule(
    val name: String,
    val summary: String,
    private val subjects: (KoScope) -> Int,
    private val check: Reporter.(KoScope) -> Unit,
) {
    fun violations(scope: KoScope): List<Violation> {
        if (subjects(scope) == 0) {
            return listOf(Violation(name, "-", 0, "правилу нечего проверять — проверьте пакеты и имена в ArchConfig"))
        }
        return Reporter(name).apply { check(scope) }.found
    }
}

class Reporter(private val rule: String) {
    val found = mutableListOf<Violation>()

    /** Нарушение в объявлении (класс, функция, импорт): файл и строка берутся из него. */
    fun <T> report(declaration: T, message: String) where T : KoPathProvider, T : KoLocationProvider {
        found += Violation(rule, relative(declaration.path), lineOf(declaration.location), message)
    }

    /** Нарушение в файле на заданной строке. */
    fun report(path: String, line: Int, message: String) {
        found += Violation(rule, relative(path), line, message)
    }

    private fun lineOf(location: String) = location.substringAfterLast(".kt:").substringBefore(':').toIntOrNull() ?: 0
}

/** Путь от корня проекта: `app/src/androidTest/...`. */
fun relative(path: String): String {
    val root = ProjectRoot.dir.absolutePath.trimEnd('/') + "/"
    return path.removePrefix("file://").removePrefix(root)
}
