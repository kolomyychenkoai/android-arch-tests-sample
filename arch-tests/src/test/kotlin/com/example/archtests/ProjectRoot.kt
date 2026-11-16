package com.example.archtests

import java.io.File

/** Корень проекта: Gradle передаёт его в `arch.rootDir`; при запуске из IDE ищем `settings.gradle(.kts)` вверх. */
object ProjectRoot {
    val dir: File by lazy {
        System.getProperty("arch.rootDir")?.let { return@lazy File(it).absoluteFile }
        generateSequence(File("").absoluteFile) { it.parentFile }
            .firstOrNull { File(it, "settings.gradle.kts").exists() || File(it, "settings.gradle").exists() }
            ?: error("не нашёл корень проекта (settings.gradle.kts)")
    }
}
