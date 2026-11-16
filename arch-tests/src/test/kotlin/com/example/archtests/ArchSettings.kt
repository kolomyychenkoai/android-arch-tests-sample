package com.example.archtests

/**
 * Настройки правил. Свои значения — в [ArchConfig] (единственный файл, который правится при переносе).
 *
 * [EXAMPLE] — настройки образца, под них написаны плохие примеры в `arch-tests/violations/`.
 * Самопроверки правил идут на них, поэтому не ломаются, когда в [ArchConfig] свои пакеты.
 */
data class ArchSettings(
    /** Папка с исходниками UI-тестов, от корня проекта. */
    val uiTestsDir: String,
    /** Корень пакета приложения. Из тестов в него ходят только через [uiTestRoot]. */
    val appRoot: String,
    /** Пакет помощников UI-тестов (данные, сервер, базовый класс), который тестам можно импортировать. */
    val uiTestRoot: String,
    /** Пакет классов с тестами. `..` — любой префикс/суффикс, как в Konsist. */
    val testsPackage: String,
    /** Пакет экранов. */
    val screensPackage: String,
    /** Общий родитель всех классов тестов. */
    val baseTest: String,
    /** Родители экрана: Compose — `ComposeScreen`, View — `KScreen` (Kaspresso) или `Screen` (Kakao). */
    val screenParents: Set<String>,
    /** Класс с метками элементов (testTag) в приложении. */
    val tags: String,
    /** Что экрану можно импортировать из приложения (кроме этого — ничего). */
    val screenAllowedAppImports: Set<String>,
    /** Аннотации раздела Allure у класса тестов (достаточно одной). */
    val featureAnnotations: Set<String> = setOf("Feature", "Epic"),
    /** Аннотация имени теста в отчёте. */
    val displayNameAnnotation: String = "DisplayName",
    /** Выключенные правила — имена из таблицы в README. */
    val disabledRules: Set<String> = emptySet(),
    /** `true` — архтесты падают, пока в папке тестов есть `.java` (Konsist их не читает). */
    val failOnJava: Boolean = false,
) {
    companion object {
        val EXAMPLE = ArchSettings(
            uiTestsDir = "app/src/androidTest",
            appRoot = "com.example.catalog",
            uiTestRoot = "com.example.catalog.uitest",
            testsPackage = "..uitest.tests..",
            screensPackage = "..uitest.screens..",
            baseTest = "BaseTest",
            screenParents = setOf("ComposeScreen", "KScreen", "Screen"),
            tags = "com.example.catalog.ui.Tags",
            screenAllowedAppImports = setOf("com.example.catalog.ui.Tags", "com.example.catalog.R"),
        )
    }
}
