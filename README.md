# Архтесты для UI-тестов Android: образец

Маленькое приложение, UI-тесты на Kaspresso, написанные по правилам, и архтесты на
[Konsist](https://docs.konsist.lemonappdev.com/), которые эти правила проверяют. Образец, чтобы перенести
архтесты в рабочие репозитории с автотестами.

Архтест читает исходники UI-тестов и падает, если тест написан не по правилам: ищет элемент сам, а не через экран,
ставит паузу, лежит не в том пакете, без метки Allure и т. д. Эмулятор для этого не нужен — это обычные
JUnit-тесты на JVM, идут за секунды.

## Что внутри

| Папка | Что там |
|---|---|
| `app/src/main` | Приложение «Каталог»: Kotlin, Compose, Retrofit. То же, что в `Heitell/AndroidParallelTests`. |
| `app/src/androidTest/.../uitest/screens` | Экраны Kaspresso (`ComposeScreen`). Все элементы — только здесь. |
| `app/src/androidTest/.../uitest/tests` | 12 UI-тестов: каждый наследует `BaseTest`, разбит на `step`, с `@Feature` и `@DisplayName`. |
| `app/src/androidTest/.../uitest/support` | `BaseTest`, подменный сервер на устройстве (MockWebServer), тестовые данные. |
| `arch-tests/` | Архтесты: правила (`UiTestRules.kt`), их запуск на настоящих тестах и на плохих примерах, список исключений. |
| `arch-violations/` | Плохие примеры, по папке на правило. Не собираются, их только читает Konsist. |

## Правила

| Имя | Что требует |
|---|---|
| `tests-use-screens-only` | В тестах нет `onView`, `compose.onNode…`, UiAutomator, `hasTestTag` — только экраны. |
| `no-sleeps` | Нигде в UI-тестах нет `Thread.sleep`, `SystemClock.sleep`, `delay`. Ждём проверкой — Kaspresso повторяет её до таймаута. |
| `screens-are-named-and-placed` | Экран лежит в `uitest.screens` и называется `…Screen`. |
| `screens-package-holds-only-screens` | В `uitest.screens` нет ничего, кроме экранов. |
| `tests-are-named-and-placed` | Класс с `@Test` лежит в `uitest.tests` и называется `…Test`. |
| `tests-extend-base-test` | Класс тестов наследует `BaseTest` напрямую — не другой тест. |
| `screens-depend-only-on-tags` | Экран берёт из нашего кода только `Tags` (метки элементов приложения). |
| `tests-do-not-use-app-code` | Тест не импортирует код приложения: данные — через `Fixtures`, элементы — через экраны. |
| `test-classes-have-feature` | У класса тестов есть `@Feature` или `@Epic`. |
| `tests-have-display-name` | У каждого теста есть `@DisplayName`. |
| `screens-use-tags-constants` | В экранах нет `hasTestTag("строка")` — только константы из `Tags`. |
| `tests-are-split-into-steps` | Тело теста — `run { step("…") { … } }`. |
| `no-shared-mutable-state` | В файлах тестов нет `var` на уровне файла и в `companion object`. |
| `ignore-has-reason` | `@Ignore` только с причиной: `@Ignore("TASK-123: …")`. |

## Как устроено

- Каждое правило — функция от набора файлов в `UiTestRules.kt`. Одна и та же функция проверяет
  настоящие тесты (`UiTestsArchTest`) и плохие примеры (`RulesCatchViolationsTest`).
- `RulesCatchViolationsTest`: правило обязано упасть на `arch-violations/<правило>/Bad*.kt` и назвать каждый
  такой файл, и не жаловаться на остальные файлы в папке. Так видно, что правило ловит, а не просто зелёное.
- `strict = true` у каждого правила: если ему нечего проверять (переименовали пакет, сменили базовый класс),
  оно падает, а не проходит молча.
- Новое правило: функция в `UiTestRules`, строка в `UiTestRules.all`, папка `arch-violations/<имя>/` с `Bad*.kt`.
  Без папки тест упадёт.

## Запуск

```bash
./gradlew :arch-tests:test                 # архтесты, без эмулятора
./gradlew :app:connectedDebugAndroidTest   # сами UI-тесты, нужен эмулятор или телефон
```

Нужно: JDK 21, Android SDK (платформа 37), для UI-тестов — эмулятор с Android 35.
Путь к SDK — в `local.properties` (`sdk.dir=...`).

Отчёт Allure: раннер `AllureAndroidJUnitRunner` пишет `allure-results` в `files/` приложения на устройстве.
Забрать: `adb shell run-as com.example.catalog tar c files/allure-results | tar x`.

## Как перенести в рабочую репу

1. Скопировать модуль `arch-tests/` целиком и добавить `include(":arch-tests")` в `settings.gradle.kts`.
   Версии Konsist и JUnit 5 — из `gradle/libs.versions.toml`.
2. В `UiTestRules.kt` поменять константы сверху: корень пакета UI-тестов, корень приложения, класс с метками,
   имена пакетов `tests`/`screens`, базовый класс теста. Для экранов на `KScreen` (View, не Compose) — `SCREEN_PARENT = "KScreen"`
   и добавить в `directUiImports` нужное.
3. В `UiTestsArchTest` указать путь к исходникам UI-тестов (`scopeFromDirectory("app/src/androidTest")`).
   Если тесты в отдельном модуле — путь к нему.
4. Убрать правила, которые у вас не нужны, и добавить свои — с плохим примером на каждое.
5. Запустить. На старом коде правила почти наверняка упадут. Не чинить всё сразу: записать нарушающие файлы
   в `arch-tests/baseline/<правило>.txt` (см. `arch-tests/baseline/README.md`) — новые тесты будут проверяться
   сразу, а список чистить задачами.
6. Включить `./gradlew :arch-tests:test` в CI на каждый PR — пример в `.github/workflows/arch-tests.yml`.

## Версии

Kotlin 2.4.21, AGP 9.4.1, Compose BOM 2026.09.00, Kaspresso 1.6.1, Allure Kotlin 2.4.0, Konsist 0.18.1, JUnit 5.13.4.
