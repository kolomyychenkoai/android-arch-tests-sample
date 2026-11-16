package com.example.archtests

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.core.exception.KoAssertionFailedException
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestFactory
import org.junit.jupiter.api.assertThrows
import java.io.File

/**
 * Каждое правило обязано поймать свой плохой пример.
 *
 * Плохие примеры лежат в `arch-violations/<правило>/`, в сборку приложения не входят.
 * Файлы `Bad*.kt` — нарушение: правило должно упасть и назвать каждый из них.
 * Остальные файлы в папке — нормальный код рядом (правило не должно на них жаловаться).
 */
class RulesCatchViolationsTest {

    private val root = generateSequence(File("").absoluteFile) { it.parentFile }
        .first { File(it, "settings.gradle.kts").exists() }

    @TestFactory
    fun everyRuleCatchesItsViolation(): List<DynamicTest> = UiTestRules.all.map { (name, rule) ->
        dynamicTest(name) {
            val dir = File(root, "arch-violations/$name")
            val bad = dir.listFiles { f -> f.name.startsWith("Bad") }.orEmpty().map { it.nameWithoutExtension }
            assertTrue(bad.isNotEmpty(), "нет плохого примера: arch-violations/$name/Bad*.kt")

            val error = assertThrows<KoAssertionFailedException> {
                rule(Konsist.scopeFromDirectory("arch-violations/$name"))
            }
            val message = error.message.orEmpty()
            bad.forEach { assertTrue(message.contains(it), "правило $name не назвало $it:\n$message") }
            val good = dir.listFiles { f -> !f.name.startsWith("Bad") }.orEmpty().map { it.nameWithoutExtension }
            good.forEach { assertTrue(!message.contains("/$it.kt"), "правило $name жалуется на нормальный $it:\n$message") }
        }
    }

    @Test
    fun noViolationFolderWithoutRule() {
        val folders = File(root, "arch-violations").listFiles { f -> f.isDirectory }.orEmpty().map { it.name }.toSet()
        val orphan = folders - UiTestRules.all.keys
        assertTrue(orphan.isEmpty(), "папки плохих примеров без правила: $orphan")
    }
}
