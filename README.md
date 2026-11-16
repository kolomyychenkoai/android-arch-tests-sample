# Архтесты для UI-тестов Android: образец

Маленькое приложение, UI-тесты на Kaspresso, написанные по правилам, и архтесты на
[Konsist](https://docs.konsist.lemonappdev.com/), которые эти правила проверяют. Образец, чтобы перенести
архтесты в рабочие репозитории с автотестами.

Архтест читает исходники UI-тестов и падает, если тест написан не по правилам: ищет элемент сам, а не через экран,
ставит паузу, лежит не в том пакете, без метки Allure и т. д. Эмулятор для этого не нужен — это обычные
JUnit-тесты на JVM, идут за секунды.

## Перенос в рабочую репу — четыре шага

1. Скопировать папку `arch-tests/` в корень репы (в ней правила, их самопроверки и плохие примеры) и добавить
   в `settings.gradle.kts` строку `include(":arch-tests")`.
2. Поправить один файл — `arch-tests/src/test/kotlin/com/example/archtests/ArchConfig.kt`: папка с тестами,
   пакеты тестов/экранов/помощников, базовый класс, класс с метками. Ненужные правила — в `disabledRules`.
3. `./gradlew :arch-tests:updateBaseline` — нынешние нарушения уходят в списки исключений, новые будут ловиться.
4. В CI на каждый PR: `./gradlew :arch-tests:test`.

Проба на `Heitell/AndroidParallelTests` (123 теста, написаны иначе, экранов нет, один файл на Java): ровно эти четыре
шага, в `ArchConfig` — три пакета и четыре выключенных правила про экраны, код правил не тронут. Вся проверка
заняла 4 секунды. Новый тест с `Thread.sleep` без `@Feature` и шагов после этого упал по четырём правилам с файлом и строкой.

Если Gradle пишет `Plugin [id: 'org.jetbrains.kotlin.jvm'] was not found` — в корне репы нет плагина Kotlin:
добавьте в `arch-tests/build.gradle.kts` версию, `id("org.jetbrains.kotlin.jvm") version "2.x.x"`.

После каждого запуска — сводка в выводе и в `arch-tests/build/arch-summary.md`: по правилу — сколько файлов
в исключениях, какие строки уже можно удалить, какое правило выключено, каким правилам нечего проверять
(значит, в `ArchConfig` не тот пакет) и сколько файлов на Java остались без проверки.

## Что внутри

| Папка | Что там |
|---|---|
| `app/src/main` | Приложение «Каталог»: Kotlin, Compose, Retrofit. То же, что в `Heitell/AndroidParallelTests`. |
| `app/src/androidTest/.../uitest/screens` | Экраны Kaspresso (`ComposeScreen`). Все элементы — только здесь. |
| `app/src/androidTest/.../uitest/tests` | 12 UI-тестов: каждый наследует `BaseTest`, разбит на `step`, с `@Feature` и `@DisplayName`. |
| `app/src/androidTest/.../uitest/support` | `BaseTest`, подменный сервер на устройстве (MockWebServer), тестовые данные. |
| `arch-tests/src/test/kotlin/.../ArchConfig.kt` | Настройки этой репы — единственный файл, который правится при переносе. |
| `arch-tests/src/test/kotlin/.../UiTestRules.kt` | Правила. Каждое возвращает список нарушений «файл:строка: [правило] что не так». |
| `arch-tests/violations/` | Плохие примеры, по папке на правило. Не собираются, их только читает Konsist. |
| `arch-tests/baseline/` | Списки исключений для старого кода. |

## Правила

| Имя | Что требует |
|---|---|
| `tests-use-screens-only` | В тестах нет `onView`, `compose.onNode…`, UiAutomator, `hasTestTag`, элементов Kakao (`KButton`…) — только экраны. |
| `no-sleeps` | Нигде в UI-тестах нет `Thread.sleep`, `SystemClock.sleep`, `delay`. Ждём проверкой — Kaspresso повторяет её до таймаута. |
| `screens-are-named-and-placed` | Экран (наследник `ComposeScreen`, `KScreen` или `Screen`, класс или `object`) лежит в `uitest.screens` и называется `…Screen`. |
| `screens-package-holds-only-screens` | В `uitest.screens` нет ничего, кроме экранов. |
| `tests-are-named-and-placed` | Класс с `@Test` лежит в `uitest.tests` и называется `…Test`. |
| `tests-extend-base-test` | Класс тестов наследует `BaseTest` напрямую — не другой тест. |
| `screens-depend-only-on-tags` | Экран берёт из нашего кода только `Tags` (метки Compose) и `R` (идентификаторы View). |
| `tests-do-not-use-app-code` | Тест не импортирует код приложения: данные — через `Fixtures`, элементы — через экраны. |
| `test-classes-have-feature` | У класса тестов есть `@Feature` или `@Epic`. |
| `tests-have-display-name` | У каждого теста есть `@DisplayName`. |
| `screens-use-tags-constants` | В экранах нет `hasTestTag("строка")` — только константы из `Tags`. Для View такого правила нет: там идентификаторы и так константы `R.id`. |
| `tests-are-split-into-steps` | Тело теста — `run { step("…") { … } }`. |
| `no-shared-mutable-state` | В файлах тестов нет `var` на уровне файла и в `companion object`. |
| `ignore-has-reason` | `@Ignore` только с причиной: `@Ignore("TASK-123: …")`. |

## Как устроено

- Каждое правило в `UiTestRules.kt` возвращает список нарушений. Одно и то же правило проверяет настоящие тесты
  (`UiTestsArchTest`, настройки из `ArchConfig`), плохие примеры (`RulesCatchViolationsTest`, настройки образца
  `ArchSettings.EXAMPLE`) и заполняет списки исключений. Поэтому самопроверки не ломаются, когда в `ArchConfig` свои пакеты.
- `RulesCatchViolationsTest`: правило обязано назвать каждый `arch-tests/violations/<правило>/Bad*.kt` и не жаловаться
  на остальные файлы в папке. Так видно, что правило ловит, а не просто зелёное.
- Если правилу нечего проверять (переименовали пакет, сменили базовый класс), это нарушение, а не зелёный тест.
- Поиск по тексту (паузы, `onView`, `hasTestTag("…")`) идёт по коду без комментариев и строк: `// раньше был Thread.sleep(…)`
  не срабатывает.
- Konsist читает только Kotlin. Файлы `.java` в папке тестов перечисляются в сводке; `failOnJava = true` в `ArchConfig`
  роняет архтесты, пока они есть.
- Новое правило: `Rule` в `UiTestRules`, строка в списке `every`, папка `arch-tests/violations/<имя>/` с `Bad*.kt`.
  Без папки тест упадёт.

## Запуск

```bash
./gradlew :arch-tests:test                 # архтесты, без эмулятора
./gradlew :app:connectedDebugAndroidTest   # сами UI-тесты, нужен эмулятор или телефон
```

Нужно: JDK 21, Android SDK (платформа 37), для UI-тестов — эмулятор с Android 35.
Путь к SDK — в `local.properties` (`sdk.dir=...`).

Отчёт Allure: раннер `AllureAndroidJUnitRunner` пишет `allure-results` в `files/` приложения на устройстве.
Забрать: `adb shell run-as com.example.catalog tar c files/allure-results | tar x`. В отчёт попадают имя теста
(`@DisplayName`) и раздел (`@Feature`); шаги Kaspresso (`step`) — нет, для них нужен `kaspresso-allure-support`,
здесь он не подключён.

CI: файл `.github/workflows/arch-tests.yml` лежит в ветке `ci/arch-tests` (для отправки нужно право `workflow` у токена).

## Версии

Kotlin 2.4.21, AGP 9.4.1, Compose BOM 2026.09.00, Kaspresso 1.6.1, Allure Kotlin 2.4.0, Konsist 0.18.1, JUnit 5.13.4.
