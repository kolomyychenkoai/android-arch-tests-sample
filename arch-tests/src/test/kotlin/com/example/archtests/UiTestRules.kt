package com.example.archtests

import com.lemonappdev.konsist.api.container.KoScope
import com.lemonappdev.konsist.api.declaration.KoClassDeclaration
import com.lemonappdev.konsist.api.declaration.KoFunctionDeclaration
import com.lemonappdev.konsist.api.verify.assertFalse
import com.lemonappdev.konsist.api.verify.assertTrue

/**
 * Правила для UI-тестов. Каждое правило — функция от набора файлов ([KoScope]):
 * одна и та же функция проверяет настоящие тесты ([UiTestsArchTest]) и плохие примеры
 * ([RulesCatchViolationsTest]). Так видно, что правило не только «зелёное», но и ловит нарушение.
 *
 * Текст ищем через `Regex.containsMatchIn`: `hasTextMatching` у Konsist требует совпадения всего текста.
 *
 * `strict = true`: если правилу нечего проверять (например, переименовали пакет), оно падает,
 * а не проходит молча.
 *
 * Чтобы перенести в рабочую репу — поменять константы ниже под свои пакеты и базовый класс.
 */
object UiTestRules {
    /** Корень пакета UI-тестов. */
    const val UITEST_ROOT = "com.example.catalog.uitest"

    /** Корень пакета приложения: из тестов в него ходят только через support. */
    const val APP_ROOT = "com.example.catalog"

    /** Единственный класс приложения, который можно брать в экраны, — метки элементов. */
    const val TAGS = "com.example.catalog.ui.Tags"

    const val TESTS_PACKAGE = "..uitest.tests.."
    const val SCREENS_PACKAGE = "..uitest.screens.."
    const val BASE_TEST = "BaseTest"
    const val SCREEN_PARENT = "ComposeScreen"

    // ---------- выборки ----------

    private fun KoClassDeclaration.isTestClass() =
        functions(includeNested = false).any { it.hasAnnotationWithName("Test") }

    private fun KoScope.testClasses() = classes().filter { it.isTestClass() }

    private fun KoScope.testFunctions(): List<KoFunctionDeclaration> =
        functions().filter { it.hasAnnotationWithName("Test") }

    /** Konsist отдаёт имя родителя вместе с параметром типа: `ComposeScreen<CatalogScreen>`. */
    private fun KoClassDeclaration.isScreen() = parents().any { it.name.substringBefore('<') == SCREEN_PARENT }

    private fun KoScope.screenClasses() = classes().filter { it.isScreen() }

    private fun KoScope.testFiles() = files.filter { it.hasPackage(TESTS_PACKAGE) }

    private fun KoScope.screenFiles() = files.filter { it.hasPackage(SCREENS_PACKAGE) }

    // ---------- 1. Тест не трогает элементы напрямую ----------

    private val directUiImports = listOf(
        "androidx.test.espresso",
        "androidx.test.uiautomator",
        "androidx.compose.ui.test.onNode",
        "androidx.compose.ui.test.onAllNodes",
        "androidx.compose.ui.test.hasTestTag",
        "androidx.compose.ui.test.hasText",
        "io.github.kakaocup.compose.node.element.KNode",
    )
    private val directUiCall = Regex("""\.(onNode\w*|onAllNodes\w*)\s*\(|\bonView\s*\(""")

    /** В классах тестов нет поиска элементов: ни Espresso, ни `compose.onNode…`, ни UiAutomator. Только экраны. */
    fun testsUseScreensOnly(scope: KoScope) = scope.testFiles().assertFalse(
        strict = true,
        additionalMessage = "Тест ищет элемент сам. Добавьте элемент в экран (uitest/screens) и обращайтесь через него.",
    ) { file ->
        file.hasImport { imp -> directUiImports.any { imp.name.startsWith(it) } } || directUiCall.containsMatchIn(file.text)
    }

    // ---------- 2. Без пауз ----------

    private val sleepCall = Regex("""\b(Thread|SystemClock)\.sleep\s*\(|\bTimeUnit\.\w+\.sleep\s*\(|(?<![\w.])delay\s*\(""")

    /** Нигде в UI-тестах нет `Thread.sleep`, `SystemClock.sleep`, `delay`. Ждать — проверкой экрана (Kaspresso повторяет её сам). */
    fun noSleeps(scope: KoScope) = scope.files.assertFalse(
        strict = true,
        additionalMessage = "Пауза в тесте. Замените ожиданием элемента: Kaspresso повторяет проверку до таймаута.",
    ) { sleepCall.containsMatchIn(it.text) }

    // ---------- 3. Экраны: имя и место ----------

    /** Каждый экран (наследник ComposeScreen) лежит в пакете screens и называется …Screen. */
    fun screensAreNamedAndPlaced(scope: KoScope) = scope.screenClasses().assertTrue(
        strict = true,
        additionalMessage = "Экран должен лежать в uitest.screens и называться …Screen.",
    ) { it.resideInPackage(SCREENS_PACKAGE) && it.name.endsWith("Screen") }

    /** В пакете screens нет ничего, кроме экранов. */
    fun screensPackageHoldsOnlyScreens(scope: KoScope) = scope.screenFiles().flatMap { it.classes() }.assertTrue(
        strict = true,
        additionalMessage = "В uitest.screens лежит не экран. Помощники — в uitest.support.",
    ) { it.isScreen() }

    // ---------- 4. Тесты: имя, место, родитель ----------

    /** Класс с @Test лежит в пакете tests и называется …Test. */
    fun testsAreNamedAndPlaced(scope: KoScope) = scope.testClasses().assertTrue(
        strict = true,
        additionalMessage = "Класс с тестами должен лежать в uitest.tests и называться …Test.",
    ) { it.resideInPackage(TESTS_PACKAGE) && it.name.endsWith("Test") }

    /** Каждый класс тестов наследует BaseTest напрямую: одна точка настройки, тесты не наследуют друг друга. */
    fun testsExtendBaseTest(scope: KoScope) = scope.testClasses().assertTrue(
        strict = true,
        additionalMessage = "Класс тестов должен наследовать $BASE_TEST напрямую.",
    ) { it.hasParentWithName(BASE_TEST) }

    // ---------- 5. Направление зависимостей ----------

    /** Экраны не знают о тестах и помощниках; из приложения берут только метки [TAGS]. */
    fun screensDependOnlyOnTags(scope: KoScope) = scope.screenFiles().assertFalse(
        strict = true,
        additionalMessage = "Экран импортирует лишнее. Из нашего кода экрану можно только $TAGS.",
    ) { file -> file.hasImport { it.name.startsWith("$APP_ROOT.") && it.name != TAGS } }

    /** Тесты не берут код приложения напрямую — только через uitest.support (данные, сервер) и экраны. */
    fun testsDoNotUseAppCode(scope: KoScope) = scope.testFiles().assertFalse(
        strict = true,
        additionalMessage = "Тест импортирует код приложения. Данные — через Fixtures, элементы — через экраны.",
    ) { file -> file.hasImport { it.name.startsWith("$APP_ROOT.") && !it.name.startsWith("$UITEST_ROOT.") } }

    // ---------- 6. Метки Allure ----------

    /** У каждого класса тестов есть @Feature или @Epic. */
    fun testClassesHaveFeature(scope: KoScope) = scope.testClasses().assertTrue(
        strict = true,
        additionalMessage = "Нет @Feature (или @Epic) у класса тестов — в отчёте Allure тест не попадёт в раздел.",
    ) { it.hasAnnotationWithName("Feature", "Epic") }

    /** У каждого теста есть @DisplayName — понятное имя в отчёте. */
    fun testsHaveDisplayName(scope: KoScope) = scope.testFunctions().assertTrue(
        strict = true,
        additionalMessage = "Нет @DisplayName у теста — в отчёте будет имя метода.",
    ) { it.hasAnnotationWithName("DisplayName") }

    // ---------- 7. Метки элементов — из одного места ----------

    private val literalTag = Regex("""hasTestTag\s*\(\s*"""")

    /** В экранах метки берутся из [TAGS], а не строкой: строку не заметят, когда метку переименуют в приложении. */
    fun screensUseTagsConstants(scope: KoScope) = scope.screenFiles().assertFalse(
        strict = true,
        additionalMessage = "Метка элемента строкой. Возьмите константу из $TAGS.",
    ) { literalTag.containsMatchIn(it.text) }

    // ---------- 8. Тест разбит на шаги ----------

    /** Тело теста — `run { step(…) }` Kaspresso: шаги видны в логе и в отчёте. */
    fun testsAreSplitIntoSteps(scope: KoScope) = scope.testFunctions().assertTrue(
        strict = true,
        additionalMessage = "Тест без шагов. Оберните тело в run { step(\"…\") { … } }.",
    ) { Regex("""\brun\s*\{""").containsMatchIn(it.text) && it.hasTextContaining("step(") }

    // ---------- 9. Нет общего состояния между тестами ----------

    private val topLevelVar = Regex("""(?m)^(?:private |internal )?(?:lateinit )?var\s""")

    /** В файлах тестов нет `var` на уровне файла и в companion object: тесты не должны зависеть от порядка. */
    fun noSharedMutableState(scope: KoScope) = scope.testFiles().assertFalse(
        strict = true,
        additionalMessage = "Общее изменяемое состояние в файле тестов: тесты начнут зависеть от порядка запуска.",
    ) { file ->
        topLevelVar.containsMatchIn(file.text) ||
            file.companionObjects().any { obj -> obj.properties().any { it.isVar } }
    }

    // ---------- 10. Отключённый тест — с причиной ----------

    /** `@Ignore` только с причиной: `@Ignore("TASK-123: …")`. */
    fun ignoreHasReason(scope: KoScope) = (scope.testFunctions() + scope.testClasses()).assertFalse(
        strict = true,
        additionalMessage = "@Ignore без причины. Напишите, почему и до какой задачи: @Ignore(\"TASK-123: …\").",
    ) { decl -> decl.annotations.any { it.name == "Ignore" && !it.hasArguments() } }

    /** Все правила: имя → проверка. По этому списку идут оба набора тестов. */
    val all: Map<String, (KoScope) -> Unit> = linkedMapOf(
        "tests-use-screens-only" to ::testsUseScreensOnly,
        "no-sleeps" to ::noSleeps,
        "screens-are-named-and-placed" to ::screensAreNamedAndPlaced,
        "screens-package-holds-only-screens" to ::screensPackageHoldsOnlyScreens,
        "tests-are-named-and-placed" to ::testsAreNamedAndPlaced,
        "tests-extend-base-test" to ::testsExtendBaseTest,
        "screens-depend-only-on-tags" to ::screensDependOnlyOnTags,
        "tests-do-not-use-app-code" to ::testsDoNotUseAppCode,
        "test-classes-have-feature" to ::testClassesHaveFeature,
        "tests-have-display-name" to ::testsHaveDisplayName,
        "screens-use-tags-constants" to ::screensUseTagsConstants,
        "tests-are-split-into-steps" to ::testsAreSplitIntoSteps,
        "no-shared-mutable-state" to ::noSharedMutableState,
        "ignore-has-reason" to ::ignoreHasReason,
    )
}
