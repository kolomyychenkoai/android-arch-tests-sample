package com.example.archtests

import com.lemonappdev.konsist.api.container.KoScope
import com.lemonappdev.konsist.api.declaration.combined.KoClassAndObjectDeclaration
import com.lemonappdev.konsist.api.declaration.KoClassDeclaration
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import com.lemonappdev.konsist.api.declaration.KoFunctionDeclaration

/**
 * Правила для UI-тестов. Каждое правило — [Rule]: одно и то же проверяет настоящие тесты ([UiTestsArchTest]),
 * плохие примеры ([RulesCatchViolationsTest]) и заполняет список исключений (`updateBaseline`).
 *
 * Все имена пакетов и классов — из [ArchSettings] (свои — в [ArchConfig]). Здесь их менять не нужно.
 */
class UiTestRules(private val s: ArchSettings) {

    // ---------- выборки ----------

    private fun KoClassDeclaration.isTestClass() =
        functions(includeNested = false).any { it.hasAnnotationWithName("Test") }

    /**
     * Экран — класс или объект (экраны Kaspresso на View — `object`) с родителем из [s.screenParents].
     * Konsist отдаёт имя родителя вместе с параметром типа: `ComposeScreen<CatalogScreen>`.
     */
    private fun KoClassAndObjectDeclaration.isScreen() = parents().any { it.name.substringBefore('<') in s.screenParents }

    private fun KoScope.testClasses() = classes().filter { it.isTestClass() }

    private fun KoScope.testFunctions(): List<KoFunctionDeclaration> =
        functions().filter { it.hasAnnotationWithName("Test") }

    private fun KoScope.screenClasses() = classesAndObjects().filter { it.isScreen() }

    private fun KoScope.testFiles() = files.filter { it.hasPackage(s.testsPackage) }

    private fun KoScope.screenFiles() = files.filter { it.hasPackage(s.screensPackage) }

    /** Совпадения [regex] в коде файла без комментариев и строк. */
    private fun Reporter.reportMatches(file: KoFileDeclaration, regex: Regex, message: (MatchResult) -> String) {
        val code = KotlinCode.strip(file.text)
        regex.findAll(code).forEach { report(file.path, KotlinCode.lineAt(code, it.range.first), message(it)) }
    }

    // ---------- 1. Тест не трогает элементы напрямую ----------

    private val directUiImports = listOf(
        "androidx.test.espresso",
        "androidx.test.uiautomator",
        "androidx.compose.ui.test.onNode",
        "androidx.compose.ui.test.onAllNodes",
        "androidx.compose.ui.test.hasTestTag",
        "androidx.compose.ui.test.hasText",
        "io.github.kakaocup.compose.node.element.KNode",
        // Kakao/Kaspresso на View: элементы KButton, KEditText, KRecyclerView…
        "io.github.kakaocup.kakao.",
        "com.kaspersky.kaspresso.screens",
    )
    private val directUiCall = Regex("""\.(onNode\w*|onAllNodes\w*)\s*\(|\bonView\s*\(|\bonData\s*\(""")

    val testsUseScreensOnly = Rule(
        name = "tests-use-screens-only",
        summary = "В тестах нет onView, compose.onNode…, UiAutomator, элементов Kakao — только экраны.",
        subjects = { it.testFiles().size },
    ) { scope ->
        scope.testFiles().forEach { file ->
            file.imports.filter { imp -> directUiImports.any { imp.name.startsWith(it) } }.forEach {
                report(it, "тест берёт элементы сам (`${it.name}`) — добавьте элемент в экран (${s.screensPackage.trim('.')})")
            }
            reportMatches(file, directUiCall) { "тест ищет элемент сам (`${it.value.trim('(', ' ', '.')}`) — добавьте элемент в экран" }
        }
    }

    // ---------- 2. Без пауз ----------

    private val sleepCall = Regex("""\b(Thread|SystemClock)\.sleep\s*\(|\bTimeUnit\.\w+\.sleep\s*\(|(?<![\w.])delay\s*\(""")

    val noSleeps = Rule(
        name = "no-sleeps",
        summary = "Нигде в UI-тестах нет Thread.sleep, SystemClock.sleep, delay — ждём проверкой (Kaspresso повторяет её сам).",
        subjects = { it.files.size },
    ) { scope ->
        scope.files.forEach { file ->
            reportMatches(file, sleepCall) { "пауза `${it.value.trimEnd('(', ' ')}` — замените ожиданием элемента" }
        }
    }

    // ---------- 3. Экраны: имя и место ----------

    val screensAreNamedAndPlaced = Rule(
        name = "screens-are-named-and-placed",
        summary = "Экран (наследник ${s.screenParents.joinToString("/")}) лежит в пакете экранов и называется …Screen.",
        subjects = { it.screenClasses().size },
    ) { scope ->
        scope.screenClasses().filterNot { it.resideInPackage(s.screensPackage) && it.name.endsWith("Screen") }.forEach {
            report(it, "экран ${it.name} должен лежать в ${s.screensPackage.trim('.')} и называться …Screen")
        }
    }

    val screensPackageHoldsOnlyScreens = Rule(
        name = "screens-package-holds-only-screens",
        summary = "В пакете экранов нет ничего, кроме экранов.",
        subjects = { it.screenFiles().size },
    ) { scope ->
        scope.screenFiles().flatMap { it.classesAndObjects() }.filterNot { it.isScreen() }.forEach {
            report(it, "${it.name} в пакете экранов — не экран; помощникам место в support")
        }
    }

    // ---------- 4. Тесты: имя, место, родитель ----------

    val testsAreNamedAndPlaced = Rule(
        name = "tests-are-named-and-placed",
        summary = "Класс с @Test лежит в пакете тестов и называется …Test.",
        subjects = { it.testClasses().size },
    ) { scope ->
        scope.testClasses().filterNot { it.resideInPackage(s.testsPackage) && it.name.endsWith("Test") }.forEach {
            report(it, "класс тестов ${it.name} должен лежать в ${s.testsPackage.trim('.')} и называться …Test")
        }
    }

    val testsExtendBaseTest = Rule(
        name = "tests-extend-base-test",
        summary = "Класс тестов наследует ${s.baseTest} напрямую — не другой тест.",
        subjects = { it.testClasses().size },
    ) { scope ->
        scope.testClasses().filterNot { it.hasParentWithName(s.baseTest) }.forEach {
            report(it, "${it.name} должен наследовать ${s.baseTest} напрямую")
        }
    }

    // ---------- 5. Направление зависимостей ----------

    val screensDependOnlyOnTags = Rule(
        name = "screens-depend-only-on-tags",
        summary = "Экран берёт из нашего кода только ${s.screenAllowedAppImports.joinToString()}.",
        subjects = { it.screenFiles().size },
    ) { scope ->
        scope.screenFiles().forEach { file ->
            file.imports.filter { it.name.startsWith("${s.appRoot}.") && it.name !in s.screenAllowedAppImports }.forEach {
                report(it, "экран импортирует `${it.name}` — экрану можно только ${s.screenAllowedAppImports.joinToString()}")
            }
        }
    }

    val testsDoNotUseAppCode = Rule(
        name = "tests-do-not-use-app-code",
        summary = "Тест не импортирует код приложения: данные — через Fixtures, элементы — через экраны.",
        subjects = { it.testFiles().size },
    ) { scope ->
        scope.testFiles().forEach { file ->
            file.imports.filter { it.name.startsWith("${s.appRoot}.") && !it.name.startsWith("${s.uiTestRoot}.") }.forEach {
                report(it, "тест импортирует код приложения (`${it.name}`)")
            }
        }
    }

    // ---------- 6. Метки Allure ----------

    val testClassesHaveFeature = Rule(
        name = "test-classes-have-feature",
        summary = "У класса тестов есть ${s.featureAnnotations.joinToString(" или ") { "@$it" }}.",
        subjects = { it.testClasses().size },
    ) { scope ->
        scope.testClasses().filterNot { c -> s.featureAnnotations.any { c.hasAnnotationWithName(it) } }.forEach {
            report(it, "${it.name}: нет @${s.featureAnnotations.first()} — тест не попадёт в раздел отчёта")
        }
    }

    val testsHaveDisplayName = Rule(
        name = "tests-have-display-name",
        summary = "У каждого теста есть @${s.displayNameAnnotation}.",
        subjects = { it.testFunctions().size },
    ) { scope ->
        scope.testFunctions().filterNot { it.hasAnnotationWithName(s.displayNameAnnotation) }.forEach {
            report(it, "${it.name}: нет @${s.displayNameAnnotation} — в отчёте будет имя метода")
        }
    }

    // ---------- 7. Метки элементов — из одного места ----------

    private val literalTag = Regex("""hasTestTag\s*\(\s*"""")

    val screensUseTagsConstants = Rule(
        name = "screens-use-tags-constants",
        summary = "В экранах нет hasTestTag(\"строка\") — только константы из ${s.tags}.",
        subjects = { it.screenFiles().size },
    ) { scope ->
        scope.screenFiles().forEach { file ->
            reportMatches(file, literalTag) { "метка элемента строкой — возьмите константу из ${s.tags}" }
        }
    }

    // ---------- 8. Тест разбит на шаги ----------

    private val runBlock = Regex("""\brun\s*\{""")
    private val stepCall = Regex("""\bstep\s*\(""")

    val testsAreSplitIntoSteps = Rule(
        name = "tests-are-split-into-steps",
        summary = "Тело теста — run { step(\"…\") { … } }.",
        subjects = { it.testFunctions().size },
    ) { scope ->
        scope.testFunctions().forEach { fn ->
            val code = KotlinCode.strip(fn.text)
            if (!runBlock.containsMatchIn(code) || !stepCall.containsMatchIn(code)) {
                report(fn, "${fn.name}: тест без шагов — оберните тело в run { step(\"…\") { … } }")
            }
        }
    }

    // ---------- 9. Нет общего состояния между тестами ----------

    val noSharedMutableState = Rule(
        name = "no-shared-mutable-state",
        summary = "В файлах тестов нет var на уровне файла и в companion object.",
        subjects = { it.testFiles().size },
    ) { scope ->
        scope.testFiles().forEach { file ->
            file.properties(includeNested = false).filter { it.isVar }.forEach {
                report(it, "var ${it.name} на уровне файла — общее состояние между тестами")
            }
            file.companionObjects().flatMap { it.properties() }.filter { it.isVar }.forEach {
                report(it, "var ${it.name} в companion object — общее состояние между тестами")
            }
        }
    }

    // ---------- 10. Отключённый тест — с причиной ----------

    val ignoreHasReason = Rule(
        name = "ignore-has-reason",
        summary = "@Ignore только с причиной: @Ignore(\"TASK-123: …\").",
        subjects = { it.testFunctions().size },
    ) { scope ->
        (scope.testFunctions() + scope.testClasses()).forEach { decl ->
            decl.annotations.filter { it.name == "Ignore" }.forEach { ann ->
                val reason = ann.arguments.firstOrNull()?.text?.trim('"', ' ').orEmpty()
                if (reason.isEmpty()) report(decl, "${decl.name}: @Ignore без причины — напишите, почему и до какой задачи")
            }
        }
    }

    /** Все правила. По этому списку идут проверка, плохие примеры и список исключений. */
    private val every = listOf(
        testsUseScreensOnly, noSleeps, screensAreNamedAndPlaced, screensPackageHoldsOnlyScreens,
        testsAreNamedAndPlaced, testsExtendBaseTest, screensDependOnlyOnTags, testsDoNotUseAppCode,
        testClassesHaveFeature, testsHaveDisplayName, screensUseTagsConstants, testsAreSplitIntoSteps,
        noSharedMutableState, ignoreHasReason,
    )

    /** Все правила, включая выключенные. */
    val all: List<Rule> = every

    /** Правила без выключенных в [ArchSettings.disabledRules]. */
    val enabled: List<Rule> get() = every.filter { it.name !in s.disabledRules }
}
