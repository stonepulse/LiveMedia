<div align="center">
  <img src="docs/assets/icon_app.png" width="128" height="128" alt="Иконка LiveMedia Next" />

  <h1>LiveMedia Next</h1>

  <p>
    <strong>Нативный медиаконтроллер для Live Updates в статус-баре и шторке Android 16–18 в стиле Material 3 Expressive</strong>
  </p>

  <p>
    <a href="README.md">🇺🇸 <strong>Read in English</strong></a>
    &nbsp;•&nbsp;
    <a href="https://github.com/stonepulse/LiveMedia/releases/latest">📦 <strong>Скачать APK (Releases)</strong></a>
    &nbsp;•&nbsp;
    <a href="#-изменения-и-преимущества-относительно-исходного-livemedia-v28">Сравнение с оригиналом</a>
    &nbsp;•&nbsp;
    <a href="#-замеры-памяти-и-производительности">Замеры памяти</a>
    &nbsp;•&nbsp;
    <a href="#-сборка-и-установка">Сборка и установка</a>
  </p>

  <p>
    <img src="https://img.shields.io/badge/Android-16%20–%2018%20(API%2036–37)-3B76F6?style=flat-square&logo=android&logoColor=white" alt="Android 16-18" />
    <img src="https://img.shields.io/badge/Дизайн-Material%203%20Expressive-68A9FF?style=flat-square" alt="Material 3 Expressive" />
    <img src="https://img.shields.io/badge/Kotlin-2.3.20%20%7C%20Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin Compose" />
    <a href="https://github.com/stonepulse/LiveMedia/releases/latest"><img src="https://img.shields.io/badge/Release%20APK-2.3%20МБ%20(R8)-1E8E3E?style=flat-square" alt="Release APK 2.3 МБ" /></a>
    <img src="https://img.shields.io/badge/Форк-RossSihovsk%2FLiveMedia-555?style=flat-square&logo=github" alt="Форк RossSihovsk/LiveMedia" />
  </p>
</div>

---

> **Глубоко модернизированный форк [RossSihovsk/LiveMedia](https://github.com/RossSihovsk/LiveMedia) (`v2.8`)**, разработанный и протестированный вживую на **Google Pixel 11 Pro XL (Android 18 Beta 1, API 37)**. Полностью задействует нативные механизмы Live Updates в Android 17/18, исправляет кнопки управления для плееров на Jetpack Media3 (включая Qobuz), переводит островок на системный хронометр без пробуждений, добавляет полноценную светлую/тёмную тему Material You и полностью переработанный интерфейс **Material 3 Expressive** на **русском и английском языках**.

---

## ✨ Визуальный обзор

### Раскрытое уведомление Live Activity (ProgressStyle и Android 17+ MetricStyle)

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/assets/live_activity_dark.png" width="240" alt="Раскрытая карточка Live Activity в тёмной теме на Pixel 11 Pro XL" />
      <br />
      <sub><b>ProgressStyle — Тёмная тема</b><br />Раскрытая карточка Live Update</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/live_activity_light.png" width="240" alt="Раскрытая карточка Live Activity в светлой теме на Pixel 11 Pro XL" />
      <br />
      <sub><b>ProgressStyle — Светлая тема</b><br />Раскрытая карточка Live Update</sub>
    </td>
    <td align="center" width="34%">
      <img src="docs/assets/live_activity_metric_dark.png" width="240" alt="Android 17+ MetricStyle с живым таймером в семантическом цвете обложки" />
      <br />
      <sub><b>Android 17+ MetricStyle</b><br />Живой таймер с цветом из обложки</sub>
    </td>
  </tr>
</table>

<p align="center">
  <sub>Снято на <b>Google Pixel 11 Pro XL (Android 18 Beta 1)</b>: динамическая иконка исходного плеера (<code>smallIcon</code>), HSV-акцент из обложки (Dynamic Color), вертикальный ползунок-пилюля в <code>ProgressStyle</code>, живой таймер <code>MetricStyle</code> с семантическим цветом обложки (<code>SEMANTIC_STYLE_*</code>) и кнопки API 37 <code>STYLE_ICON_ONLY</code> с акцентной пилюлей Play/Pause.</sub>
</p>

### Интерфейс на русском языке (v3.3): Google Sans Flex и калиброванная кириллица

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/assets/settings_ru_dark.png" width="240" alt="Настройки LiveMedia Next v3.3 на русском языке в тёмной теме со шрифтом Google Sans Flex" />
      <br />
      <sub><b>Тёмная тема + Live-превью</b><br />Интерактивный предпросмотр островка и карточки</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/settings_ru_light.png" width="240" alt="Настройки LiveMedia Next v3.3 на русском языке в светлой теме со шрифтом Google Sans Flex" />
      <br />
      <sub><b>Светлая тема + Live-превью</b><br />Светлая палитра Material You и переключение стилей</sub>
    </td>
    <td align="center" width="34%">
      <img src="docs/assets/settings_ru_more_dark.png" width="240" alt="Умная видимость, выбор плееров и темы в LiveMedia Next v3.3 на русском языке" />
      <br />
      <sub><b>Умная видимость, плееры и тема</b><br />Контекстные правила и выбор темы в тёмном режиме</sub>
    </td>
  </tr>
</table>

<p align="center">
  <sub>Обновлённый интерфейс <b>v3.3 Material 3 Expressive</b> на русском языке: шрифт <b>Google Sans Flex и калиброванная жирная кириллица (ось <code>GRAD</code>)</b> в светлой и тёмной темах для точного оптического баланса с латиницей.</sub>
</p>

### Настройки Material 3 Expressive (English UI, Dark & Light)

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/assets/settings_dark.png" width="240" alt="Настройки LiveMedia Next v3.3 (EN) в тёмной теме с Live-превью" />
      <br />
      <sub><b>Dark Mode + Live Preview</b><br />Интерактивный предпросмотр островка и карточки</sub>
    </td>
    <td align="center" width="33%">
      <img src="docs/assets/settings_light.png" width="240" alt="Настройки LiveMedia Next v3.3 (EN) в светлой теме с Live-превью" />
      <br />
      <sub><b>Light Mode + Live Preview</b><br />Светлая палитра Material You и переключение стилей</sub>
    </td>
    <td align="center" width="34%">
      <img src="docs/assets/settings_more_light.png" width="240" alt="Умная видимость, плееры и выбор темы в LiveMedia Next v3.3 (EN)" />
      <br />
      <sub><b>Smart Visibility, Players &amp; Theme</b><br />Выбор Системная / Светлая / Тёмная и правила</sub>
    </td>
  </tr>
</table>

### Выбор медиаплееров и адаптивная иконка в стиле Google Pixel (4 режима)

<table>
  <tr>
    <td align="center" width="30%">
      <img src="docs/assets/app_selection_dark.png" width="220" alt="Выбор медиаплееров в тёмной теме" />
      <br />
      <sub><b>Выбор плееров (Dark)</b><br />Автоопределение плееров и фильтры</sub>
    </td>
    <td align="center" width="30%">
      <img src="docs/assets/app_selection_light.png" width="220" alt="Выбор медиаплееров в светлой теме" />
      <br />
      <sub><b>Выбор плееров (Light)</b><br />Ленивый кэш иконок на IO и поиск</sub>
    </td>
    <td align="center" width="40%">
      <img src="docs/assets/icon_showcase.png" width="320" alt="Адаптивная иконка LiveMedia Next в стиле Google Pixel в 4 режимах" />
      <br />
      <sub><b>Адаптивная иконка Google Pixel</b><br />Light, Dark, Minimal Light и Minimal Dark</sub>
    </td>
  </tr>
</table>

---

## 🚀 Изменения и преимущества относительно исходного `LiveMedia v2.8`

Вместо фоновых таймеров, захардкоженной тёмной темы и legacy-команд управления, форк опирается на встроенные системные API Android 17/18 и современные практики оптимизации.

| Возможность | Исходный `LiveMedia v2.8` | **LiveMedia Next (этот форк)** |
| :--- | :--- | :--- |
| **Целевой SDK Android 17/18** | `compileSdk 36` | **`compileSdk 37` / `targetSdk 37`** (проверено на Android 18 Beta 1) |
| **Островок в статус-баре** | Посекундные пробуждения (`delay(1000)`) с перерисовкой `shortCriticalText` | **Нативный `Chronometer` SystemUI (0 пробуждений/с)** + рекомендуемый режим **«Название (3.5 с) → Таймер»** + опциональный **пословный тикер «Исполнитель + Трек»** (с умной дедупликацией) |
| **Стили карточки в шторке** | Один фиксированный `ProgressStyle` | **3 нативных стиля**: M3 Expressive **`ProgressStyle`** (с вертикальным ползунком-пилюлей), Android 17/18 **`MetricStyle`** (живые таймеры «Прошло / Осталось / Длина») и **`Компакт`** |
| **Кнопки управления** | Обычные текстовые кнопки; legacy `transportControls` игнорируются плеерами на Media3 (Qobuz и др.) | **API 37 `STYLE_ICON_ONLY` + `EMPHASIS_PRIMARY/SECONDARY` + `SEMANTIC_ACTION_*`** + **проксирование доверенных `PendingIntent` исходного плеера** (полный фикс Qobuz / Media3) + защищённый фолбэк `AudioManager` |
| **Иконка плеера и цвет** | Базовая иконка и простое извлечение цвета | **Динамическая `smallIcon` активного плеера** + **`EXTRA_PREFER_SMALL_ICON`** + **HSV-акцент из обложки** (без `setColorized`, не ломает `FLAG_PROMOTED_ONGOING`) |
| **Выбор устройства вывода** | Только скрытый broadcast SystemUI | **Нативный `MediaRouter2.showSystemOutputSwitcher(token)`** с фолбэком на broadcast |
| **Стабильность при переключении** | Мигание островка при быстром скипе; лишние `notify()` на 3-секундных heartbeat | **Анти-дребезг 550 мс** на паузе + подавление рутинных heartbeat (`MusicState.isRoutineHeartbeatOf`) |
| **Светлая и тёмная тема** | Захардкоженные `Color(0xFF121212)` / `Color.White`, нет `values-night` | **Material 3 Expressive** со шрифтом **Google Sans Flex** (EN + калиброванный по `GRAD` кириллический Bold), **Системная / Светлая / Тёмная** + **Material You Dynamic Color** + **Edge-to-Edge** |
| **UX настроек** | Плоский неструктурированный список тумблеров | **Интерактивное Live-превью** островка и карточки + **ранжированные секции** + **логика зависимостей** (скрытие и блокировка неактуальных опций) |
| **Выбор медиаплееров** | Сканирование и декодирование иконок всех приложений при старте в UI-потоке | **Ленивая загрузка + `LruCache(48)` на `Dispatchers.IO`** + автоопределение плееров (`MediaBrowserService` + `CATEGORY_AUDIO`/`VIDEO`) + фильтры **Плееры / Все / Активные** |
| **Размер и зависимости** | Лишние `Glide`, `material-icons-extended`, `localbroadcastmanager`, устаревший `androidx.media` | **Чистый стек Compose + Core-KTX**, R8 + `shrinkResources` → **2.3 МБ Release APK** |
| **Локализация** | Частичные переводы без русского | **Полные идиоматичные русский и английский языки (`ru` / `en`)** без захардкоженных строк |

---

## ⚡ Замеры памяти и производительности

Реальные замеры на **Google Pixel 11 Pro XL (Android 18 Beta 1)** через `adb shell dumpsys meminfo com.ross.livemedia.next`:

| Показатель памяти | До оптимизации | После оптимизации | Эффект |
| :--- | ---: | ---: | ---: |
| **Битмапы в памяти (`malloced`)** | 266 шт (`33.0 МБ`) | 9 шт (`0.27 МБ`) | **−99.2%** |
| **Native Heap** | `78.2 МБ` | `8.8 МБ` | **−88.7%** |
| **Dalvik / Java Heap** | `10.2 МБ` | `4.3 МБ` | **−57.8%** |
| **Отображение `.apk` (`mmap`)** | `188.8 МБ` | `30.3 МБ` | **−83.9%** |
| **Process Memory Budget** | `212.1 МБ` | `64.7 МБ` | **−69.5%** |
| **Загруженные Assets** | `412` | `46` | **−88.8%** |

### Ключевые внутренние улучшения и исправления багов
- **Отсутствие I/O на главном потоке в службе уведомлений:** извлечение данных исходного уведомления (`AlbumArtCache.cacheSourceNotificationInfo`) вынесено на `Dispatchers.IO`; загрузка обложек по HTTP ограничена **4 МБ**, временные сетевые ошибки не кэшируются навсегда, промежуточные `Bitmap` освобождаются через `recycle()`.
- **Нулевая нагрузка Accessibility в простое:** `QSStateListener` динамически сбрасывает `eventTypes = 0`, когда экран заблокирован или скрытие при открытии шторки отключено; переведён на `WindowManager.currentWindowMetrics.bounds` и поддерживает **Dual Shade в Android 17/18**.
- **Точная проверка прав и отсутствие мигания:** `PermissionViewModel` читает права синхронно при старте (исчезло 1-кадровое мигание онбординга), проверяет службы через точное сравнение `ComponentName.unflattenFromString`, а при постоянном отказе `POST_NOTIFICATIONS` сразу открывает системные настройки уведомлений приложения.
- **Корректный сброс состояния:** отключение активного плеера в фильтре сразу вызывает `noActiveMedia()` (очищает кэш и останавливает QS-мониторинг), а блокировка экрана сбрасывает застрявший флаг открытой шторки.

---

## 🏗️ Архитектура

```mermaid
flowchart LR
    A["Медиаплеер (Qobuz / Spotify / YT Music / Media3)"] -->|"MediaSession + MediaStyle"| B["MediaNotificationListenerService"]
    B -->|"Dispatchers.IO"| C["AlbumArtCache<br/>(Доверенные PendingIntent, SmallIcon, HSV-акцент)"]
    B --> D["MediaStateManager<br/>(Дебаунс 550 мс, фильтр heartbeat)"]
    D --> E["NotificationViewModel<br/>(Единый SettingsSnapshot)"]
    C --> E
    F["QSStateListener<br/>(Динамические eventTypes + Dual Shade)"] --> E
    E -->|"FLAG_PROMOTED_ONGOING"| G["Android 17/18 SystemUI<br/>(Островок статус-бара + ProgressStyle / MetricStyle)"]
```

---

## 📱 Технические заметки

- **Волнистый прогресс-бар (Squiggly):** в Android 16–18 статус-барный островок (`FLAG_PROMOTED_ONGOING`) поддерживает только нативные шаблоны уведомлений (`ProgressStyle`, `MetricStyle`, базовый стиль). Любой кастомный `RemoteViews` моментально лишает уведомление промоушена в островок, а анимированная волна `SquigglyProgress` реализована в SystemUI исключительно внутри закрытого шаблона `MediaStyle`. Чтобы визуально максимально приблизить карточку к Material 3 Expressive, в **LiveMedia Next** используется `ProgressStyle.setStyledByProgress(true)` с динамическим цветом из обложки и кастомным **вертикальным ползунком-пилюлей** (`ic_progress_thumb.xml`).
- **Окрашивание островка в статус-баре (Android 16–18):** SystemUI в Android 16–18 принудительно задаёт нейтральный полупрозрачный фон самого островка (`setColorized(true)` отключает `FLAG_PROMOTED_ONGOING`, а публичного API для заливки фона чипа не существует). Поэтому **LiveMedia Next** использует `setColor()` и `SEMANTIC_STYLE_*` из Android 17+ для окрашивания значка приложения в карточке, трека `ProgressStyle` и основного живого таймера `MetricStyle` в цвет обложки альбома.

---

## 🛠️ Сборка и установка

### Вариант 1: Скачать подписанный Release APK (рекомендуется)
Скачайте актуальную сборку напрямую со страницы **[GitHub Releases](https://github.com/stonepulse/LiveMedia/releases/latest)**:
- **Package ID:** `com.ross.livemedia` *(если ранее был установлен оригинальный `LiveMedia`, предварительно удалите его из-за другой подписи)*
- **Параметры APK:** `2.3 МБ`, минификация R8 и очистка ресурсов, выравнивание страниц **16 КБ**, подпись **APK Signature Scheme v3 (RSA-4096)**

### Вариант 2: Сборка из исходников

#### Требования
- **Android 16+** (`minSdk = 36`), оптимизировано для **Android 17 / 18 (API 37)** на Google Pixel
- **JDK 17** и **Android SDK Platform 37.0**

#### Команды сборки
Debug-сборка использует суффикс пакета `.next` (`com.ross.livemedia.next`, имя **LiveMedia Next**), поэтому её можно устанавливать и тестировать параллельно с оригинальным `LiveMedia`:

```bash
# Клонировать форк
git clone https://github.com/stonepulse/LiveMedia.git
cd LiveMedia

# Собрать debug APK (ставится рядом с оригиналом)
./gradlew :app:assembleDebug

# Собрать минифицированный release APK (R8, 2.3 МБ)
./gradlew :app:assembleRelease
```

### Необходимые разрешения
1. **Доступ к уведомлениям** — чтение активных `MediaSession`, иконок плееров и доверенных `PendingIntent` кнопок Media3.
2. **Публикация уведомлений** — показ карточки Live Update.
3. **Живые обновления (`ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS`)** — разрешение системе выводить уведомление в островок статус-бара.
4. **Специальные возможности *(опционально)*** — автоматическое скрытие карточки при открытии шторки / быстрых настроек.

---

## 🙏 Благодарности

Основано на оригинальном проекте **[LiveMedia](https://github.com/RossSihovsk/LiveMedia)** от [RossSihovsk](https://github.com/RossSihovsk). Все заслуги за базовую концепцию и архитектуру принадлежат автору исходного приложения.
