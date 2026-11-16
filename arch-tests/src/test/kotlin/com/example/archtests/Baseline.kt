package com.example.archtests

import java.io.File

/**
 * Список исключений — чтобы включить правило на старом коде, не чиня всё сразу.
 *
 * `arch-tests/baseline/<правило>.txt`: путь к файлу от корня проекта на строку, `#` — комментарий.
 * Нарушения в этих файлах правило пропускает, новые файлы проверяются сразу.
 *
 * Заполнять руками не нужно: `./gradlew :arch-tests:updateBaseline` записывает все нынешние нарушения.
 * Путь, которого больше нет в проекте, роняет архтест — мёртвые строки не копятся.
 */
object Baseline {
    const val UPDATE_PROPERTY = "arch.updateBaseline"

    val updating: Boolean get() = System.getProperty(UPDATE_PROPERTY) == "true"

    fun file(rule: String, root: File = ProjectRoot.dir) = File(root, "arch-tests/baseline/$rule.txt")

    fun entries(rule: String, root: File = ProjectRoot.dir): List<String> {
        val file = file(rule, root)
        if (!file.exists()) return emptyList()
        return file.readLines().map { it.substringBefore('#').trim() }.filter { it.isNotEmpty() }
    }

    /** Пути из списка, которых нет в проекте. */
    fun missing(entries: List<String>, root: File = ProjectRoot.dir) = entries.filterNot { File(root, it).exists() }

    /** Нарушения без тех, что в файлах из списка. */
    fun filter(violations: List<Violation>, entries: List<String>) = violations.filter { it.path !in entries }

    /** Записывает файлы с нарушениями в список правила. Пустой список — файл удаляется. */
    fun write(rule: String, violations: List<Violation>, root: File = ProjectRoot.dir) {
        val file = file(rule, root)
        val paths = violations.map { it.path }.filter { it != "-" }.distinct().sorted()
        if (paths.isEmpty()) {
            file.delete()
            return
        }
        file.parentFile.mkdirs()
        file.writeText(
            "# Создано ./gradlew :arch-tests:updateBaseline. Цель — пустой список: чините файл и удаляйте строку.\n" +
                paths.joinToString("\n", postfix = "\n"),
        )
    }
}
