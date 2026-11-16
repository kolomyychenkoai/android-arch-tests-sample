package com.example.catalog.uitest.support

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking

/** Помощник с паузой — тоже нарушение: правило смотрит все файлы UI-тестов, не только классы тестов. */
fun waitABit() = runBlocking { delay(1_000) }
