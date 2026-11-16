package com.example.catalog.uitest.tests

import com.example.catalog.R
import com.example.catalog.uitest.support.BaseTest
import io.github.kakaocup.kakao.text.KButton
import io.qameta.allure.kotlin.Feature
import io.qameta.allure.kotlin.junit4.DisplayName
import org.junit.Test

/** Экраны на View: тест сам создаёт KButton — элементу место в экране (KScreen). */
@Feature("Вход")
class BadKakaoViewTest : BaseTest() {

    @Test
    @DisplayName("Пример")
    fun example() = run {
        step("Шаг") {
            KButton { withId(R.id.login) }.click()
        }
    }
}
