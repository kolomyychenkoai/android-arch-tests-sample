package com.example.archtests

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.core.exception.KoAssertionFailedException
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows

/** Список исключений делает то, что обещает: пропускает названные файлы и не терпит мёртвых строк. */
class BaselineTest {

    private val dir = "arch-violations/no-sleeps"
    private val scope get() = Konsist.scopeFromDirectory(dir)

    @Test
    fun withoutBaselineRuleFails() {
        assertThrows<KoAssertionFailedException> { UiTestRules.noSleeps(scope) }
    }

    @Test
    fun baselinedFilesAreSkipped() {
        val excluded = listOf("$dir/BadThreadSleepTest.kt", "$dir/BadSystemClockTest.kt", "$dir/BadDelayHelper.kt")
        assertDoesNotThrow { UiTestRules.noSleeps(Baseline.exclude(scope, excluded)) }
    }

    @Test
    fun partialBaselineStillCatchesTheRest() {
        val excluded = listOf("$dir/BadThreadSleepTest.kt")
        assertThrows<KoAssertionFailedException> { UiTestRules.noSleeps(Baseline.exclude(scope, excluded)) }
    }

    @Test
    fun deadEntryFails() {
        assertThrows<IllegalStateException> { Baseline.exclude(scope, listOf("$dir/RemovedLongAgoTest.kt")) }
    }
}
