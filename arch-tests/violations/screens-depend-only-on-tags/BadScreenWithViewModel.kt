package com.example.catalog.uitest.screens

import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import com.example.catalog.ui.Tags
import io.github.kakaocup.compose.node.element.ComposeScreen
import io.github.kakaocup.compose.node.element.KNode
import com.example.catalog.ui.CatalogViewModel

class BadScreenWithViewModel(provider: SemanticsNodeInteractionsProvider) :
    ComposeScreen<BadScreenWithViewModel>(semanticsProvider = provider) {

    val list: KNode = child { hasTestTag(Tags.LIST) }
}
