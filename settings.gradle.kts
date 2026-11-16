pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "android-arch-tests-sample"
include(":app")
// Архтесты: обычный модуль JVM, читает исходники UI-тестов, эмулятор не нужен.
include(":arch-tests")
