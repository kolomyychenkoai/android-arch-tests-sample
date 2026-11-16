package com.example.catalog.uitest.screens

import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import com.example.catalog.ui.Tags
import io.github.kakaocup.compose.node.element.ComposeScreen
import io.github.kakaocup.compose.node.element.KNode

/** Карточка товара. */
class DetailsScreen(provider: SemanticsNodeInteractionsProvider) :
    ComposeScreen<DetailsScreen>(semanticsProvider = provider) {

    val root: KNode = child { hasTestTag(Tags.DETAILS) }
    val back: KNode = child { hasTestTag(Tags.BACK) }
    val title: KNode = child { hasTestTag(Tags.DETAILS_TITLE) }
    val price: KNode = child { hasTestTag(Tags.DETAILS_PRICE) }
    val description: KNode = child { hasTestTag(Tags.DETAILS_DESCRIPTION) }
    val stock: KNode = child { hasTestTag(Tags.DETAILS_STOCK) }
    val errorMessage: KNode = child { hasTestTag(Tags.ERROR_MESSAGE) }
}
