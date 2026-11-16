package com.example.archtests

import com.lemonappdev.konsist.api.Konsist
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import java.io.File

/**
 * Каждое правило обязано поймать свой плохой пример — даже выключенное в ArchConfig.
 * Идёт на настройках образца ([ArchSettings.EXAMPLE]), под которые написаны примеры, — не на [ArchConfig].
 *
 * Плохие примеры — `arch-tests/violations/<правило>/`, в сборку приложения не входят.
 * Файлы `Bad*.kt` — нарушение: правило должно назвать каждый. Остальные — нормальный код рядом,
 * на них правило жаловаться не должно.
 */
class RulesCatchViolationsTest {

    private val root = ProjectRoot.dir
    private val rules = UiTestRules(ArchSettings.EXAMPLE)
    private val violations = "arch-tests/violations"

    @TestFactory
    fun everyRuleCatchesItsViolation(): List<DynamicTest> = rules.all.map { rule ->
        dynamicTest(rule.name) {
            val dir = File(root, "$violations/${rule.name}")
            val files = dir.walk().filter { it.extension == "kt" }.map { it.relativeTo(root).path }.toList()
            val bad = files.filter { File(it).name.startsWith("Bad") }
            assertTrue(bad.isNotEmpty(), "нет плохого примера: $violations/${rule.name}/Bad*.kt")

            val found = rule.violations(Konsist.scopeFromDirectory("$violations/${rule.name}"))
            val named = found.map { it.path }.toSet()
            bad.forEach { assertTrue(it in named, "правило ${rule.name} не назвало $it:\n${found.joinToString("\n")}") }
            val wrong = named - bad.toSet()
            assertTrue(wrong.isEmpty(), "правило ${rule.name} жалуется на нормальный код: $wrong\n${found.joinToString("\n")}")
        }
    }

    @Test
    fun noViolationFolderWithoutRule() {
        val folders = File(root, violations).listFiles { f -> f.isDirectory }.orEmpty().map { it.name }.toSet()
        val orphan = folders - rules.all.map { it.name }.toSet()
        assertTrue(orphan.isEmpty(), "папки плохих примеров без правила: $orphan")
    }

    @Test
    fun ruleWithNothingToCheckFails() {
        val empty = Konsist.scopeFromDirectory(violations).slice { false }
        rules.all.forEach { assertTrue(it.violations(empty).isNotEmpty(), "${it.name} молча проходит на пустом наборе") }
    }
}
