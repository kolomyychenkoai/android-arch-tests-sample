plugins {
    alias(libs.plugins.kotlin.jvm)
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    testImplementation(libs.konsist)
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.test {
    useJUnitPlatform()
    // Архтесты читают файлы, а не классы: пересобирать их нужно при любой правке исходников тестов.
    inputs.dir(rootProject.file("app/src/androidTest"))
    inputs.dir(rootProject.file("arch-violations"))
    outputs.upToDateWhen { false }
}
