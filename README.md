# Дневник артериального давления

Web-приложение на Kotlin/Wasm и Compose Multiplatform с графиками Lets-Plot.

## Что умеет

- Выбор пациента из выпадающего списка.
- Ввод измерений в многострочном редакторе: `верхнее,нижнее,пульс,рука,замечание`
  (например, `120,80,65,Правая,Утро`).
- По кнопке «Построить графики» строятся три графика: систолическое давление,
  диастолическое давление и пульс.

## Структура проекта

- [/app/shared](./app/shared/src/commonMain/kotlin) — общий UI, парсер измерений и графики
  (Android, Desktop, Web).
- [/app/webApp](./app/webApp/src/wasmJsMain) — точка входа и ресурсы web-приложения (Wasm).
- [/core](./core/src) — код, общий для всех модулей.
- [/server](./server/src/main/kotlin) — Ktor-сервер (в текущей версии приложения не используется).

## Запуск

- Web (Wasm): `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun`
- Desktop: `./gradlew :app:desktopApp:run`
- Android: `./gradlew :app:androidApp:assembleDebug`
- Server: `./gradlew :server:run`

Production-сборка web: `./gradlew :app:webApp:wasmJsBrowserDistribution`
(результат в `app/webApp/build/dist/wasmJs/productionExecutable`).

## Тесты

- Общие тесты (включая парсер измерений): `./gradlew :app:shared:jvmTest`
- Wasm-тесты: `./gradlew :app:shared:wasmJsTest`

## Важно про версии

Compose Multiplatform зафиксирован на `1.11.1`, потому что `lets-plot-compose 3.2.2`
собран против Compose 1.11.1 / Skiko 0.144.6. С Compose 1.12.x (Skiko 0.150.2) приложение
падает в браузере с `IrLinkageError` на `Matrix33`. При обновлении Compose проверяйте
совместимость с Lets-Plot.

---

Подробнее: [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html),
[Compose Multiplatform](https://kotlinlang.org/compose-multiplatform/),
[Kotlin/Wasm](https://kotl.in/wasm/), [Lets-Plot](https://lets-plot.org/kotlin/).
