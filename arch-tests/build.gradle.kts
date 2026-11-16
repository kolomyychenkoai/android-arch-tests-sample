// Модуль архтестов. Копируется в другую репу как есть: версии записаны прямо здесь,
// каталог версий проекта не нужен. Все настройки правил — в src/test/kotlin/.../ArchConfig.kt.
plugins {
    // Версию не указываем: плагин Kotlin обычно уже подключён в корне проекта (Android-модули).
    // Если Gradle пишет «Plugin [id: 'org.jetbrains.kotlin.jvm'] was not found» — добавьте `version "2.x.x"`.
    id("org.jetbrains.kotlin.jvm")
}

dependencies {
    testImplementation("com.lemonappdev:konsist:0.18.1")
    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    systemProperty("arch.rootDir", rootProject.projectDir.absolutePath)
    testLogging { showStandardStreams = true }
    // Архтесты читают исходники, а не собранные классы: Gradle не видит, что они изменились. Гоняем всегда.
    outputs.upToDateWhen { false }
}

// ./gradlew :arch-tests:updateBaseline — записать все нынешние нарушения в arch-tests/baseline/.
tasks.register<Test>("updateBaseline") {
    description = "Записывает нынешние нарушения архтестов в списки исключений"
    group = "verification"
    testClassesDirs = sourceSets["test"].output.classesDirs
    classpath = sourceSets["test"].runtimeClasspath
    systemProperty("arch.updateBaseline", "true")
    filter { includeTestsMatching("*UiTestsArchTest") }
}
