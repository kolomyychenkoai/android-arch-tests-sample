package com.example.catalog.uitest.screens

import com.example.catalog.R
import com.kaspersky.kaspresso.screens.KScreen
import io.github.kakaocup.kakao.text.KButton

/** Экран на View (Kaspresso KScreen). */
object GoodKScreen : KScreen<GoodKScreen>() {
    override val layoutId: Int = R.layout.activity_login
    override val viewClass: Class<*>? = null

    val loginButton = KButton { withId(R.id.login) }
}
