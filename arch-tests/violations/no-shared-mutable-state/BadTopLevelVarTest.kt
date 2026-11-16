package com.example.catalog.uitest.tests

import com.example.catalog.uitest.screens.CatalogScreen
import com.example.catalog.uitest.support.BaseTest
import io.github.kakaocup.compose.node.element.ComposeScreen.Companion.onComposeScreen
import io.qameta.allure.kotlin.Feature
import io.qameta.allure.kotlin.junit4.DisplayName
import org.junit.Test

var lastOpened: Int? = null

@Feature("Каталог")
class BadTopLevelVarTest : BaseTest() {

    @Test
    @DisplayName("Пример")
    fun example() = run {
        step("Шаг") {
            onComposeScreen<CatalogScreen>(compose) { item(1).assertIsDisplayed() }
        }
    }
}
