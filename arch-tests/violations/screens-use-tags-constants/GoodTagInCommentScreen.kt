package com.example.catalog.uitest.screens

import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import com.example.catalog.ui.Tags
import io.github.kakaocup.compose.node.element.ComposeScreen
import io.github.kakaocup.compose.node.element.KNode

/** Строка в комментарии — не нарушение: раньше было hasTestTag("item_list"). */
class GoodTagInCommentScreen(provider: SemanticsNodeInteractionsProvider) :
    ComposeScreen<GoodTagInCommentScreen>(semanticsProvider = provider) {

    val list: KNode = child { hasTestTag(Tags.LIST) }
}
