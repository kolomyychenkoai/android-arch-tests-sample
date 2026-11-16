package com.example.archtests

/**
 * Настройки архтестов этой репы. При переносе правится только этот файл, код правил не трогается.
 * Что значит каждое поле — в [ArchSettings].
 */
object ArchConfig {
    val settings = ArchSettings(
        uiTestsDir = "app/src/androidTest",
        appRoot = "com.example.catalog",
        uiTestRoot = "com.example.catalog.uitest",
        testsPackage = "..uitest.tests..",
        screensPackage = "..uitest.screens..",
        baseTest = "BaseTest",
        screenParents = setOf("ComposeScreen", "KScreen", "Screen"),
        tags = "com.example.catalog.ui.Tags",
        screenAllowedAppImports = setOf("com.example.catalog.ui.Tags", "com.example.catalog.R"),
        featureAnnotations = setOf("Feature", "Epic"),
        displayNameAnnotation = "DisplayName",
        disabledRules = emptySet(),
        failOnJava = false,
    )
}
