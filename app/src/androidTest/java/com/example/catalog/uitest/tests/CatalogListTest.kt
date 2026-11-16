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
@Feature("Каталог")
class CatalogListTest : BaseTest() {

    @Test
    @DisplayName("Список показывает товары с сервера")
    fun listShowsItems() = run {
        step("Сервер отдаёт три товара, открываем приложение") {
            routes.on("items") { _, _ -> Responses.items(Fixtures.items(3)) }
            app.launch()
        }
        step("Все три товара на экране") {
            onComposeScreen<CatalogScreen>(compose) {
                item(1).assertIsDisplayed()
                item(2).assertIsDisplayed()
                item(3).assertIsDisplayed()
            }
        }
    }

    @Test
    @DisplayName("Цена показана в долларах с двумя знаками")
    fun priceIsFormatted() = run {
        step("Сервер отдаёт один товар, открываем приложение") {
            routes.on("items") { _, _ -> Responses.items(listOf(Fixtures.item(1, price = 9.5))) }
            app.launch()
        }
        step("Цена — \$9.50") {
            onComposeScreen<CatalogScreen>(compose) {
                itemPrice(1).assertTextEquals("\$9.50")
            }
        }
    }

    @Test
    @DisplayName("Пустой ответ — экран «ничего не найдено»")
    fun emptyResponseShowsEmptyState() = run {
        step("Сервер отдаёт пустой список, открываем приложение") {
            routes.on("items") { _, _ -> Responses.items(emptyList()) }
            app.launch()
        }
        step("Виден экран пустого списка") {
            onComposeScreen<CatalogScreen>(compose) {
                empty.assertIsDisplayed()
            }
        }
    }
}
