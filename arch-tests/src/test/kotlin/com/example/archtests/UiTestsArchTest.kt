package com.example.archtests

import com.lemonappdev.konsist.api.Konsist
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.TestFactory

/** Все правила из [UiTestRules] на настоящих UI-тестах проекта. */
class UiTestsArchTest {

    private val uiTests = Konsist.scopeFromDirectory("app/src/androidTest")

    @TestFactory
    fun rules(): List<DynamicTest> = UiTestRules.all.map { (name, rule) ->
        dynamicTest(name) { rule(Baseline.apply(uiTests, name)) }
    }
}
