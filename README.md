# Christmas Nativity Scene (Android)

![Christmas Nativity Scene Banner](docs/screenshots/banner.png)

Интерактивное рождественское приложение на **Kotlin + Jetpack Compose**, воссоздающее сцену Рождества под звёздным небом с Вифлеемской звездой.

## Скриншоты

|                                               Illustrated                                               | Realistic | Иллюстрация фона (Realistic) |
|:-------------------------------------------------------------------------------------------------------:| :---: | :---: |
| <img src="docs/screenshots/screenshot-illustrated.png" alt="Illustrated mode screenshot" width="240" /> | <img src="docs/screenshots/screenshot-realistic.png" alt="Realistic mode screenshot" width="240" /> | <img src="docs/screenshots/realistic-artwork.jpg" alt="Realistic Nativity scene artwork" width="240" /> |

## Параметры проекта

- **Package / applicationId:** `com.nadinee.christmasnativityscene`
- **IDE:** Android Studio Narwhal 3 Feature Drop (2025.1.3)
- **AGP / Gradle:** `8.13.0` / `8.13`
- **Kotlin:** `2.1.20` (K2 Compose Compiler)
- **Compose BOM:** `2025.08.00` (Material 3, `material-icons-extended`)
- **SDK:** `minSdk = 24`, `compileSdk = 36`, `targetSdk = 36`
- **Java target:** `11`
- **Офлайн-режим:** разрешение `INTERNET` не требуется — фон **Realistic** и звук встроены локально.

## Возможности

- Переключение между **Illustrated** (`IllustratedNativityCanvas` на Compose `Canvas`) и **Realistic** (`RealisticNativityView` с локальным `drawable-nodpi/nativity_realistic_scene.jpg`).
- Интерактивная Вифлеемская звезда с пульсирующим свечением, разлётом золотых искр (`SkyParticlesCanvas`) и плавным появлением поздравления.
- Колокольный перезвон на `AudioTrack` (`CelestialChimePlayer`) с сохранением настроек режима и звука в `SharedPreferences`.
- Адаптивная векторная иконка приложения (`ic_launcher_background.xml`, `ic_launcher_foreground.xml`, `mipmap-anydpi-v26/`) и иконки для плотностей `mdpi`–`xxxhdpi`.
- Поддержка edge-to-edge, TalkBack (`contentDescription` / `stateDescription`) и системного режима уменьшенной анимации.

## Запуск

1. Откройте эту папку (`android/`) в Android Studio (**File → Open**).
2. Выполните **Sync Project with Gradle Files**.
3. Нажмите **Run** на эмуляторе или устройстве с Android 7.0 (API 24) и выше.

## Структура

```text
app/src/main/
├── AndroidManifest.xml
├── java/com/nadinee/christmasnativityscene/
│   ├── MainActivity.kt
│   ├── audio/CelestialChimePlayer.kt
│   └── ui/
│       ├── NativityScreen.kt
│       ├── components/
│       │   ├── IllustratedNativityCanvas.kt
│       │   ├── RealisticNativityView.kt
│       │   └── SkyParticlesCanvas.kt
│       └── theme/
│           ├── Color.kt
│           ├── Theme.kt
│           └── Type.kt
└── res/
    ├── drawable/
    │   ├── ic_launcher_background.xml
    │   └── ic_launcher_foreground.xml
    ├── drawable-nodpi/
    │   ├── ic_launcher_art.jpg
    │   └── nativity_realistic_scene.jpg
    ├── mipmap-anydpi-v26/
    │   ├── ic_launcher.xml
    │   └── ic_launcher_round.xml
    ├── mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/
    └── values/
        ├── colors.xml
        ├── strings.xml
        └── themes.xml
```

> Если вы переносите файлы в собственный шаблон Android Studio с `JavaVersion.VERSION_11`, добавьте в `app/build.gradle.kts` зависимость `implementation("androidx.compose.material:material-icons-extended")` (зависимость `coil-compose` больше не нужна).
