package com.example.catalog.uitest.tests

import com.example.catalog.uitest.screens.LoginScreen
import com.example.catalog.uitest.support.BaseTest
import io.qameta.allure.kotlin.Feature
import io.qameta.allure.kotlin.junit4.DisplayName
import org.junit.Test

/** Экраны на View: тест обращается к элементам через экран. */
@Feature("Вход")
class GoodViewScreenTest : BaseTest() {

    @Test
    @DisplayName("Пример")
    fun example() = run {
        step("Шаг") {
            LoginScreen { loginButton.click() }
        }
    }
}
