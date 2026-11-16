package com.example.catalog.uitest.screens

import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import com.example.catalog.ui.Tags
import io.github.kakaocup.compose.node.element.ComposeScreen
import io.github.kakaocup.compose.node.element.KNode

class BadLiteralTagScreen(provider: SemanticsNodeInteractionsProvider) :
    ComposeScreen<BadLiteralTagScreen>(semanticsProvider = provider) {

    val list: KNode = child { hasTestTag("item_list") }
}
