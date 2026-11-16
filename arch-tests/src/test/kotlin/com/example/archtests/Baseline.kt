package com.example.archtests

import com.lemonappdev.konsist.api.container.KoScope
import java.io.File

/**
 * Список исключений — чтобы включить правило на старом коде, не чиня всё сразу.
 *
 * Файл `arch-tests/baseline/<правило>.txt`: по пути к файлу теста на строку (от корня проекта),
 * `#` — комментарий. Эти файлы правило пропускает. Новые файлы проверяются сразу,
 * а список со временем должен пустеть. Если файл из списка удалён или переименован, тест падает:
 * мёртвые строки в списке не копятся.
 */
object Baseline {
    private fun projectRoot(): File {
        var dir: File? = File("").absoluteFile
        while (dir != null && !File(dir, "settings.gradle.kts").exists()) dir = dir.parentFile
        return requireNotNull(dir) { "не нашёл корень проекта (settings.gradle.kts)" }
    }

    fun entries(rule: String, root: File = projectRoot()): List<String> {
        val file = File(root, "arch-tests/baseline/$rule.txt")
        if (!file.exists()) return emptyList()
        return file.readLines().map { it.substringBefore('#').trim() }.filter { it.isNotEmpty() }
    }

    /** Набор файлов без исключённых в `arch-tests/baseline/<rule>.txt`. */
    fun apply(scope: KoScope, rule: String, root: File = projectRoot()): KoScope =
        exclude(scope, entries(rule, root), root, source = "arch-tests/baseline/$rule.txt")

    /** Набор файлов без [excluded]. Падает, если в списке есть путь, которого нет в проекте. */
    fun exclude(scope: KoScope, excluded: List<String>, root: File = projectRoot(), source: String = "список исключений"): KoScope {
        val missing = excluded.filterNot { File(root, it).exists() }
        check(missing.isEmpty()) { "В $source есть пути, которых нет: $missing" }
        return scope.slice { file -> excluded.none { file.path.endsWith(it) } }
    }
}
