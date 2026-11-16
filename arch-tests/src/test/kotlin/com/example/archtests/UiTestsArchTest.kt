package com.example.archtests

import com.lemonappdev.konsist.api.Konsist
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import org.junit.jupiter.api.TestInstance
import java.io.File

/**
 * Включённые правила на настоящих UI-тестах — с настройками из [ArchConfig].
 *
 * С `-Darch.updateBaseline=true` (`./gradlew :arch-tests:updateBaseline`) не падает, а записывает
 * все нынешние нарушения в списки исключений.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class UiTestsArchTest {

    private val config = ArchConfig.settings
    private val uiTests by lazy { Konsist.scopeFromDirectory(config.uiTestsDir) }
    private val summary = sortedMapOf<String, String>()

    @TestFactory
    fun rules(): List<DynamicTest> = UiTestRules(config).enabled.map { rule ->
        dynamicTest(rule.name) {
            val found = rule.violations(uiTests)
            if (found.any { it.path == "-" }) {
                summary[rule.name] = "НЕЧЕГО ПРОВЕРЯТЬ — поправьте пакеты в ArchConfig или выключите правило в disabledRules"
            }
            if (Baseline.updating) {
                Baseline.write(rule.name, found)
                if (rule.name !in summary) summary[rule.name] = "${found.map { it.path }.distinct().size} файлов записано в список"
                return@dynamicTest
            }
            val baseline = Baseline.entries(rule.name)
            val missing = Baseline.missing(baseline)
            assertTrue(missing.isEmpty(), "в ${Baseline.file(rule.name).relativeTo(ProjectRoot.dir)} есть пути, которых нет: $missing")
            val left = Baseline.filter(found, baseline)
            val fixed = baseline - found.map { it.path }.toSet()
            if (rule.name !in summary) {
                summary[rule.name] = "${baseline.size} файлов в списке исключений" +
                    if (fixed.isEmpty()) "" else "; уже исправлены, удалите строки: ${fixed.joinToString()}"
            }
            assertTrue(left.isEmpty(), "${rule.summary}\n${left.joinToString("\n")}")
        }
    }

    /** Konsist не читает Java: такие файлы перечисляются в сводке, а при failOnJava — роняют архтесты. */
    @Test
    fun javaFilesAreReported() {
        val java = File(ProjectRoot.dir, config.uiTestsDir).walk().filter { it.extension == "java" }
            .map { it.relativeTo(ProjectRoot.dir).path }.sorted().toList()
        if (java.isNotEmpty()) summary["java"] = "${java.size} файлов Java правилами не проверяются: ${java.joinToString()}"
        if (config.failOnJava) assertTrue(java.isEmpty(), "файлы Java правилами не проверяются:\n${java.joinToString("\n")}")
    }

    /** Сводка: по правилу — сколько файлов в исключениях. В вывод теста и в arch-tests/build/arch-summary.md. */
    @AfterAll
    fun writeSummary() {
        val disabled = config.disabledRules.sorted().map { it to "выключено в ArchConfig" }
        val lines = (summary.toList() + disabled).joinToString("\n") { (rule, text) -> "- $rule: $text" }
        val report = "# Архтесты: сводка\n\n$lines\n"
        println(report)
        File(ProjectRoot.dir, "arch-tests/build").mkdirs()
        File(ProjectRoot.dir, "arch-tests/build/arch-summary.md").writeText(report)
    }
}
