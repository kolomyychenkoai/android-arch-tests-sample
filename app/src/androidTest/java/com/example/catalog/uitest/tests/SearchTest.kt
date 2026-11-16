package com.example.catalog.uitest.tests

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.catalog.uitest.screens.CatalogScreen
import com.example.catalog.uitest.support.BaseTest
import com.example.catalog.uitest.support.Fixtures
import com.example.catalog.uitest.support.Responses
import io.github.kakaocup.compose.node.element.ComposeScreen.Companion.onComposeScreen
import io.qameta.allure.kotlin.Feature
import io.qameta.allure.kotlin.junit4.DisplayName
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@Feature("Поиск")
class SearchTest : BaseTest() {

    private fun serveSearch() {
        routes.on("items") { request, _ ->
            when (request.url.queryParameter("q")) {
                null -> Responses.items(Fixtures.items(5))
                "phone" -> Responses.items(listOf(Fixtures.item(7, title = "Phone 7")))
                else -> Responses.items(emptyList())
            }
        }
    }

    @Test
    @DisplayName("Поиск показывает только найденное")
    fun searchShowsMatches() = run {
        step("Открываем каталог") {
            serveSearch()
            app.launch()
        }
        step("Ищем «phone»") {
            onComposeScreen<CatalogScreen>(compose) {
                item(1).assertIsDisplayed()
                searchField.performTextInput("phone")
                searchButton.performClick()
            }
        }
        step("В списке один товар — Phone 7") {
            onComposeScreen<CatalogScreen>(compose) {
                item(7).assertIsDisplayed()
                item(1).assertDoesNotExist()
            }
        }
        step("Запрос ушёл с параметром q=phone") {
            assertEquals("phone", routes.requests.last().url.queryParameter("q"))
        }
    }

    @Test
    @DisplayName("Поиск без совпадений — экран «ничего не найдено»")
    fun searchWithoutMatchesShowsEmpty() = run {
        step("Открываем каталог") {
            serveSearch()
            app.launch()
        }
        step("Ищем то, чего нет") {
            onComposeScreen<CatalogScreen>(compose) {
                item(1).assertIsDisplayed()
                searchField.performTextInput("nothing")
                searchButton.performClick()
                empty.assertIsDisplayed()
            }
        }
    }

    @Test
    @DisplayName("«Очистить» возвращает весь список")
    fun clearRestoresFullList() = run {
        step("Открываем каталог и ищем «phone»") {
            serveSearch()
            app.launch()
            onComposeScreen<CatalogScreen>(compose) {
                item(1).assertIsDisplayed()
                searchField.performTextInput("phone")
                searchButton.performClick()
                item(7).assertIsDisplayed()
            }
        }
        step("Жмём «Очистить» — снова пять товаров") {
            onComposeScreen<CatalogScreen>(compose) {
                clearButton.performClick()
                item(1).assertIsDisplayed()
                item(5).assertIsDisplayed()
            }
        }
    }
}
