package com.example.archtests

import com.lemonappdev.konsist.api.Konsist
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

/** Список исключений: автозаполнение, пропуск записанных файлов, новые нарушения ловятся, мёртвые строки видны. */
class BaselineTest {

    private val dir = "arch-tests/violations/no-sleeps"
    private val rule = UiTestRules(ArchSettings.EXAMPLE).noSleeps
    private fun found() = rule.violations(Konsist.scopeFromDirectory(dir))

    @Test
    fun generatedBaselineMakesRuleGreen(@TempDir tmp: File) {
        Baseline.write(rule.name, found(), root = tmp)
        val entries = Baseline.entries(rule.name, root = tmp)
        assertTrue(entries.isNotEmpty())
        assertTrue(Baseline.filter(found(), entries).isEmpty())
    }

    @Test
    fun newViolationIsCaughtDespiteBaseline(@TempDir tmp: File) {
        val all = found()
        val firstFile = all.first().path
        Baseline.write(rule.name, all.filter { it.path == firstFile }, root = tmp)
        val left = Baseline.filter(all, Baseline.entries(rule.name, root = tmp))
        assertTrue(left.isNotEmpty(), "нарушения в файлах вне списка должны остаться")
        assertTrue(left.none { it.path == firstFile })
    }

    @Test
    fun emptyResultRemovesFile(@TempDir tmp: File) {
        Baseline.write(rule.name, found(), root = tmp)
        Baseline.write(rule.name, emptyList(), root = tmp)
        assertTrue(!Baseline.file(rule.name, tmp).exists())
    }

    @Test
    fun deadEntryIsReported() {
        assertEquals(listOf("$dir/RemovedLongAgoTest.kt"), Baseline.missing(listOf("$dir/RemovedLongAgoTest.kt")))
    }
}
