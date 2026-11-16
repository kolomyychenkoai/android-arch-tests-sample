package com.example.catalog.uitest.screens

import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import com.example.catalog.ui.Tags
import io.github.kakaocup.compose.node.element.ComposeScreen
import io.github.kakaocup.compose.node.element.KNode

/**
 * Экран списка. Все элементы — здесь, тесты обращаются только к ним.
 * Метки берутся из [Tags] приложения, строк с метками в экране нет.
 */
class CatalogScreen(provider: SemanticsNodeInteractionsProvider) :
    ComposeScreen<CatalogScreen>(semanticsProvider = provider) {

    val searchField: KNode = child { hasTestTag(Tags.SEARCH_FIELD) }
    val searchButton: KNode = child { hasTestTag(Tags.SEARCH_BUTTON) }
    val clearButton: KNode = child { hasTestTag(Tags.CLEAR_BUTTON) }
    val list: KNode = child { hasTestTag(Tags.LIST) }
    val empty: KNode = child { hasTestTag(Tags.EMPTY) }
    val error: KNode = child { hasTestTag(Tags.ERROR) }
    val errorMessage: KNode = child { hasTestTag(Tags.ERROR_MESSAGE) }
    val retry: KNode = child { hasTestTag(Tags.RETRY) }

    fun item(id: Int): KNode = child { hasTestTag(Tags.item(id)) }

    /** Цена внутри нажимаемой строки: Compose сливает её в узел строки, поэтому ищем в полном дереве. */
    fun itemPrice(id: Int): KNode = child {
        hasTestTag(Tags.itemPrice(id))
        useUnmergedTree = true
    }
}
