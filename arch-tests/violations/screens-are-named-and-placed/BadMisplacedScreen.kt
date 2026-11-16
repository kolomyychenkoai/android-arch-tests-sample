package com.example.catalog.uitest.tests

import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import com.example.catalog.ui.Tags
import io.github.kakaocup.compose.node.element.ComposeScreen
import io.github.kakaocup.compose.node.element.KNode

class BadMisplacedScreen(provider: SemanticsNodeInteractionsProvider) :
    ComposeScreen<BadMisplacedScreen>(semanticsProvider = provider) {

    val list: KNode = child { hasTestTag(Tags.LIST) }
}
