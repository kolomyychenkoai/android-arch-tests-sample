package com.example.catalog.uitest.tests

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.catalog.uitest.screens.CatalogScreen
import com.example.catalog.uitest.screens.DetailsScreen
import com.example.catalog.uitest.support.BaseTest
import com.example.catalog.uitest.support.Fixtures
import com.example.catalog.uitest.support.Responses
import io.github.kakaocup.compose.node.element.ComposeScreen.Companion.onComposeScreen
import io.qameta.allure.kotlin.Feature
import io.qameta.allure.kotlin.junit4.DisplayName
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@Feature("Карточка товара")
class DetailsTest : BaseTest() {

    @Before
    fun serveCatalog() {
        routes.on("items") { _, _ -> Responses.items(Fixtures.items(3)) }
        (1..3).forEach { id ->
            routes.on("items/$id") { _, _ -> Responses.details(Fixtures.details(id, inStock = id != 3)) }
        }
    }

    private fun openItem(id: Int) {
        app.launch()
        onComposeScreen<CatalogScreen>(compose) {
            item(id).performClick()
        }
    }

    @Test
    @DisplayName("Карточка показывает название, цену и описание")
    fun detailsShowItem() = run {
        step("Открываем товар 2") { openItem(2) }
        step("Название, цена и описание товара 2") {
            onComposeScreen<DetailsScreen>(compose) {
                title.assertTextEquals("Item 2")
                price.assertTextEquals("\$21.00")
                description.assertTextEquals("Description of Item 2")
            }
        }
    }

    @Test
    @DisplayName("Нет в наличии — так и написано")
    fun outOfStockIsShown() = run {
        step("Открываем товар 3, его нет в наличии") { openItem(3) }
        step("Написано «Out of stock»") {
            onComposeScreen<DetailsScreen>(compose) {
                stock.assertTextEquals("Out of stock")
            }
        }
    }

    @Test
    @DisplayName("«Назад» возвращает к списку")
    fun backReturnsToList() = run {
        step("Открываем товар 1") {
            openItem(1)
            onComposeScreen<DetailsScreen>(compose) { title.assertIsDisplayed() }
        }
        step("Жмём «Назад» — снова список") {
            onComposeScreen<DetailsScreen>(compose) { back.performClick() }
            onComposeScreen<CatalogScreen>(compose) { item(1).assertIsDisplayed() }
        }
    }
}
