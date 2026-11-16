package com.example.catalog.uitest.tests

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.catalog.uitest.screens.CatalogScreen
import com.example.catalog.uitest.support.BaseTest
import com.example.catalog.uitest.support.Fixtures
import com.example.catalog.uitest.support.Responses
import io.github.kakaocup.compose.node.element.ComposeScreen.Companion.onComposeScreen
import io.qameta.allure.kotlin.Feature
import io.qameta.allure.kotlin.junit4.DisplayName
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@Feature("Ошибки")
class ErrorHandlingTest : BaseTest() {

    @Test
    @DisplayName("Ошибка сервера — текст ошибки и кнопка «Повторить»")
    fun serverErrorShowsMessage() = run {
        step("Сервер отвечает 500, открываем приложение") {
            routes.on("items") { _, _ -> Responses.error(500) }
            app.launch()
        }
        step("Текст ошибки — Server error (500)") {
            onComposeScreen<CatalogScreen>(compose) {
                errorMessage.assertTextEquals("Server error (500)")
                retry.assertIsDisplayed()
            }
        }
    }

    @Test
    @DisplayName("«Повторить» после ошибки загружает список")
    fun retryLoadsList() = run {
        step("Первый ответ — 500, второй — список") {
            routes.on("items") { _, call ->
                if (call == 0) Responses.error(500) else Responses.items(Fixtures.items(2))
            }
            app.launch()
        }
        step("Жмём «Повторить» — список на экране") {
            onComposeScreen<CatalogScreen>(compose) {
                retry.performClick()
                item(1).assertIsDisplayed()
            }
        }
    }

    @Test
    @DisplayName("Обрыв связи — «No connection»")
    fun disconnectShowsNoConnection() = run {
        step("Сервер рвёт соединение, открываем приложение") {
            routes.on("items") { _, _ -> Responses.disconnect() }
            app.launch()
        }
        step("Текст ошибки — No connection") {
            onComposeScreen<CatalogScreen>(compose) {
                errorMessage.assertTextEquals("No connection")
            }
        }
    }
}
