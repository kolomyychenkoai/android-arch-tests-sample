package com.example.catalog.uitest.support

import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import com.example.catalog.MainActivity
import com.kaspersky.components.composesupport.config.withComposeSupport
import com.kaspersky.kaspresso.kaspresso.Kaspresso
import com.kaspersky.kaspresso.testcases.api.testcase.TestCase
import org.junit.Rule
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain

/**
 * Общий родитель всех UI-тестов. Архтест требует, чтобы каждый тест наследовал его:
 * здесь одна точка, где включаются Kaspresso, подменный сервер и запуск экрана.
 *
 * Порядок правил: заглушка поднимается первой, экран закрывается раньше неё.
 */
abstract class BaseTest : TestCase(kaspressoBuilder = Kaspresso.Builder.withComposeSupport()) {
    protected val server = MockServerRule()
    protected val app = AppLauncher()
    protected val compose = createEmptyComposeRule()

    @get:Rule
    val chain: RuleChain = RuleChain.outerRule(server).around(compose).around(app)

    protected val routes get() = server.routes
}

/** Запускает экран после того, как тест настроил ответы заглушки, и закрывает его в конце. */
class AppLauncher : ExternalResource() {
    private var scenario: ActivityScenario<MainActivity>? = null

    fun launch() {
        scenario = ActivityScenario.launch(MainActivity::class.java)
    }

    override fun after() {
        scenario?.close()
        scenario = null
    }
}
