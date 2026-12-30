# Day 25: Merry Christmas

Интерактивная рождественская открытка на **Kotlin + Jetpack Compose** с ночным небом, мерцающими звёздами, золотой пыльцой, еловыми ветками с гирляндами и фейерверками по нажатию.

## Возможности

- Ночное небо с радиальным градиентом, мерцающими звёздами и дрейфующей золотой пыльцой.
- Автоматические салюты в верхней части и по краям экрана (центральный текст остаётся читаемым).
- Запуск фейерверков по тапу в любую точку экрана с лёгким тактильным откликом.
- Импульс золотого свечения заголовка «MERRY CHRISTMAS» при каждом нажатии.
- Еловые ветки по четырём углам экрана с покачивающимися ёлочными игрушками и мерцающими огоньками гирлянды.
- Плавная анимация появления элементов при открытии приложения.
- Полноэкранный режим **edge-to-edge** и адаптивная вёрстка для телефонов и планшетов.
- Загружаемые шрифты **Playfair Display** и **Raleway** через Google Fonts.

## Стек и требования

- **Пакет:** `com.nadinee.merrychristmas`
- **IDE:** Android Studio Narwhal 3 Feature Drop (`2025.1.3`)
- **AGP:** `8.13.0`
- **Gradle:** `8.13`
- **Kotlin:** `2.2.0` (K2 mode)
- **JDK:** `21`
- **SDK:** `minSdk = 26`, `targetSdk = 36`, `compileSdk = 36`
- **UI:** Jetpack Compose (BOM `2025.08.00`), Material 3, Compose Canvas

## Структура проекта

```text
app/
├── build.gradle.kts
├── proguard-rules.pro
└── src/main/
    ├── AndroidManifest.xml
    ├── java/com/nadinee/merrychristmas/
    │   ├── MainActivity.kt                  # Точка входа, edge-to-edge
    │   └── ui/
    │       ├── components/
    │       │   ├── FirPerimeter.kt          # Еловые ветки, гирлянды и игрушки
    │       │   └── FireworksCanvas.kt       # Небо, звёзды, пыльца и салюты
    │       ├── screens/
    │       │   └── MerryChristmasScreen.kt  # Основной экран открытки
    │       └── theme/
    │           ├── Color.kt                 # Цветовая палитра
    │           ├── Theme.kt                 # Тёмная тема Material 3
    │           └── Type.kt                  # Типографика (Playfair Display, Raleway)
    └── res/
        ├── drawable/                        # Фон и передний план иконки
        ├── mipmap-anydpi-v26/               # Адаптивная иконка приложения
        └── values/                          # strings.xml, themes.xml, font_certs.xml
gradle/
├── libs.versions.toml
└── wrapper/gradle-wrapper.properties
build.gradle.kts
gradle.properties
settings.gradle.kts
```

## Запуск

1. Откройте проект в **Android Studio Narwhal 3 Feature Drop (2025.1.3)** или новее.
2. Дождитесь выполнения **Gradle Sync**.
3. Выберите устройство или эмулятор (`API 26+`) и нажмите **Run**.

### Если переносите файлы в другой проект

Убедитесь, что:

1. В `app/build.gradle.kts` внутри `dependencies { ... }` (после `implementation(platform(libs.androidx.compose.bom))`) подключены зависимости:

   ```kotlin
   implementation("androidx.compose.ui:ui-text-google-fonts")
   implementation("androidx.compose.material:material-icons-extended")
   ```

2. Файл `res/values/font_certs.xml` скопирован в `app/src/main/res/values/` — он нужен для загрузки шрифтов через Google Fonts.

## Палитра

| Роль | Цвет |
| --- | --- |
| Ночное небо (центр) | `#132033` |
| Ночное небо (основной) | `#061426` |
| Ночное небо (края) | `#020E21` |
| Яркое золото | `#FFE088` |
| Тёплое золото | `#D4AF37` |
| Звёздный свет (текст) | `#FFEFCC` |
| Хвоя (тёмная / средняя) | `#093728` / `#244F3D` |
| Карминный акцент | `#BA172B` |
