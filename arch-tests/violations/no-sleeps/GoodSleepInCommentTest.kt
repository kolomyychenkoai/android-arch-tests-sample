package com.example.catalog.uitest.tests

import com.example.catalog.uitest.screens.CatalogScreen
import com.example.catalog.uitest.support.BaseTest
import io.github.kakaocup.compose.node.element.ComposeScreen.Companion.onComposeScreen
import io.qameta.allure.kotlin.Feature
import io.qameta.allure.kotlin.junit4.DisplayName
import org.junit.Test

/**
 * Пауза в комментарии и в строке — не нарушение: правило ищет по коду.
 * Раньше здесь был `Thread.sleep(2_000)`.
 */
@Feature("Каталог")
class GoodSleepInCommentTest : BaseTest() {

    @Test
    @DisplayName("Не используйте Thread.sleep(…) и delay(…)")
    fun example() = run {
        // SystemClock.sleep(500) — так не делаем
        step("Шаг без delay(1000)") {
            onComposeScreen<CatalogScreen>(compose) { item(1).assertIsDisplayed() }
        }
    }
}
