# AL TV Launcher — Архитектура проекта (Этап 1)

**Статус:** Подготовка проекта (Этап 1)  
**Язык:** Kotlin + нативные Android Views (без Flutter, без Jetpack Compose)  
**Лицензия:** Собственная (код писать с нуля, GPL-3.0 не используется)  
**Целевое устройство:** X96Q (Allwinner H313, 2 ГБ RAM, 16 ГБ ROM, Android 10/11)  
**Поддерживаемые разрешения:** 720p, 1080p, 4K  
**Профили:** TV (крупные элементы, пульт) и TV Box (компактный, оптимизация под 2 ГБ RAM)

---

## 1. ЦЕЛИ И ОГРАНИЧЕНИЯ

| Цель | Решение |
|------|---------|
| Производительность на 2 ГБ RAM | Нативные Views, минимум библиотек, кэш иконок ≤ 20 МБ, отключаемые анимации, нет тяжелого размытия |
|_COMMERICAL Verbreitung | Код писать с нуля, не копировать фрагменты из LTvLauncher/L2TvLauncher (GPL-3.0) |
| Нет рекламы/телеметрии | Никаких SDK аналитики, рекламы, сетевых запросов кроме локальной сети |
| Управление пультом | D-pad, OK, Back, Home, Menu, длинное нажатие, переназначение кнопок |
| Программное затемнение | Overlay + FLAG_DIM_BEHIND, системная яркость ТВ не имитируется |
| Трансляция | Собственный HTTP + DLNA DMR приёмник, AirPlay аудио, интеграция со сторонними приёмниками |
| Бэкап/восстановление | Локальное, в первую версию |

---

## 2. СТРУКТУРА ПАПОК (модульный монолит, один APK)

```
al-tv-launcher/
├── ARCHITECTURE.md
├── build.gradle                          # проект-level Gradle
├── settings.gradle
├── gradle.properties
├── app/
│   ├── build.gradle                      # app-level Gradle
│   ├── proguard-rules.pro
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── res/
│           │   ├── values/
│           │   │   ├── strings.xml
│           │   │   ├── colors.xml
│           │   │   ├── themes.xml
│           │   │   ├── styles.xml
│           │   │   ├── dimens.xml
│           │   │   └── ids.xml
│           │   ├── values-night/
│           │   │   ├── colors.xml
│           │   │   └── themes.xml
│           │   ├── values-sw720dp/       # 720p
│           │   ├── values-sw1080dp/      # 1080p
│           │   ├── values-sw2160dp/      # 4K
│           │   ├── drawable/
│           │   ├── layout/
│           │   │   ├── activity_main.xml
│           │   │   ├── fragment_home.xml
│           │   │   ├── item_app_card.xml
│           │   │   ├── item_section_header.xml
│           │   │   ├── dialog_brightness_hud.xml
│           │   │   └── ...
│           │   ├── menu/
│           │   ├── mipmap-* (иконки лаунчера)
│           │   └── xml/
│           │       ├── backup_rules.xml
│           │       └── data_extraction_rules.xml
│           └── java/com/altvlauncher/
│               ├── AlTvApplication.kt
│               ├── MainActivity.kt
│               ├── di/
│               │   └── AppContainer.kt
│               ├── ui/
│               │   ├── home/
│               │   │   ├── HomeFragment.kt
│               │   │   ├── HomeViewModel.kt
│               │   │   ├── adapter/
│               │   │   │   ├── AppCardAdapter.kt
│               │   │   │   └── SectionAdapter.kt
│               │   │   └── widget/
│               │   │       ├── FocusedAppCard.kt
│           │           └── SectionHeader.kt
│               │   ├── settings/
│               │   │   ├── SettingsActivity.kt
│               │   │   ├── SettingsFragment.kt
│               │   │   ├── BackupRestoreFragment.kt
│               │   │   └── BrightnessSettingsFragment.kt
│               │   └── brightness/
│               │       └── BrightnessHudDialog.kt
│               ├── domain/
│               │   ├── model/
│               │   │   ├── AppInfo.kt
│               │   │   ├── AppCategory.kt
│               │   │   ├── LauncherSection.kt
│               │   │   └── DisplayProfile.kt
│               │   └── repository/
│               │       ├── AppRepository.kt
│               │       └── SettingsRepository.kt
│               ├── data/
│               │   ├── prefs/
│               │   │   ├── AppPreferences.kt
│               │   │   └── SettingsPrefs.kt
│               │   ├── database/
│               │   │   ├── AppDatabase.kt
│               │   │   ├── dao/
│               │   │   │   ├── AppDao.kt
│               │   │   └── CategoryDao.kt
│               │   │   └── entity/
│               │   │       ├── AppEntity.kt
│               │   │       └── CategoryEntity.kt
│               │   └── repository/
│               │       ├── AppRepositoryImpl.kt
│               │       └── SettingsRepositoryImpl.kt
│               ├── manager/
│               │   ├── AppManager.kt
│               │   ├── BrightnessManager.kt
│               │   ├── WallpaperManager.kt
│               │   ├── RemoteManager.kt
│               │   ├── MediaReceiverManager.kt
│               │   └── DeviceCompatManager.kt
│               ├── service/
│               │   ├── BackupService.kt
│               │   ├── BrightnessOverlayService.kt
│               │   ├── MediaReceiverService.kt
│               │   └── BootReceiver.kt
│               ├── receiver/
│               │   ├── BootReceiver.kt
│               │   └── PackageChangeReceiver.kt
│               ├── profile/
│               │   ├── TvProfile.kt
│               │   └── TvBoxProfile.kt
│               └── util/
│                   ├── FocusUtils.kt
│                   ├── DisplayUtils.kt
│                   └── Constants.kt
```

---

## 3. МОДУЛИ И ОТВЕТСТВЕННОСТИ

| Модуль | Файлы | Ответственность |
|--------|-------|-----------------|
| **Launcher UI** | `ui/home/`, `ui/settings/` | Главный экран, карточки приложений, категории, настройки, фокус, навигация |
| **App Manager** | `manager/AppManager.kt`, `data/repository/AppRepository*` | Обнаружение приложений через PackageManager, запуск, скрытие, категории, автообновление |
| **Remote Controller** | `manager/RemoteManager.kt`, `ui/home/widget/FocusedAppCard.kt` | Обработка KeyEvent, длинное нажатие, переназначение, сервис доступности (Home) |
| **Brightness Controller** | `manager/BrightnessManager.kt`, `service/BrightnessOverlayService.kt` | Программное затемнение (экран + overlay), HUD, таймер, сохранение значения |
| **Media Receiver** | `manager/MediaReceiverManager.kt`, `service/MediaReceiverService.kt` | Локальный HTTP-сервер, DLNA/UPnP DMR, приём загрузки файлов, ExoPlayer |
| **AirPlay Receiver** | (заглушка в MVP, полная реализация v1.1) | Аудиоприёмник через Glassworks raop (MIT) |
| **Settings / Storage** | `data/prefs/SettingsPrefs.kt`, `service/BackupService.kt` | SharedPreferences, бэкап/восстановление настроек |
| **Wallpaper Manager** | `manager/WallpaperManager.kt` | Обои, день/ночь, градиенты |
| **Device Compatibility** | `manager/DeviceCompatManager.kt`, `profile/TvProfile.kt`, `profile/TvBoxProfile.kt` | Определение разрешения, плотности, Android-версии, ABI, RAM; выбор профиля |
| **DI / Container** | `di/AppContainer.kt` | Простой контейнер зависимостей без тяжелых фреймворков |

---

## 4. ЗАВИСИМОСТИ (с лицензиями)

| Библиотека | Версия | Лицензия | Назначение | Статус |
|------------|--------|----------|------------|--------|
| AndroidX Core | latest | Apache 2.0 | Базовый функционал | ✅ |
| AndroidX AppCompat | latest | Apache 2.0 | Поддержка тем | ✅ |
| AndroidX Fragment | latest | Apache 2.0 | Фрагменты | ✅ |
| AndroidX RecyclerView | latest | Apache 2.0 | Списки/сетки карточек | ✅ |
| AndroidX Leanback | latest | Apache 2.0 | TV-ориентированные компоненты (опционально) | ✅ |
| AndroidX Media3 / ExoPlayer | latest | Apache 2.0 | Воспроизведение видео/аудио | ✅ |
| Room | latest | Apache 2.0 | Локальная БД (категории, порядок) | ✅ |
| SharedPreferences (androidx) | latest | Apache 2.0 | Настройки | ✅ |
| Glassworks `raop` | latest | MIT | AirPlay 1 аудиоприёмник (v1.1) | 🔍 Проверка |
| Glassworks `avtransport` | latest | MIT | DLNA/UPnP DMR приёмник | 🔍 Проверка |
| UPnPCast (yinnho/UPnPCast) | latest | MIT | DLNA/UPnP casting | 🔍 Проверка |
| NanoHTTPD | latest | MIT | Встроенный HTTP-сервер для медиаприёмника | 🔍 Проверка |
| Koin (опционально, лёгкий DI) | latest | Apache 2.0 | Контейнер зависимостей (альтернатива AppContainer) | ⚠ Рассмотреть |

**Не использовать:** Firebase, Google Play Services, рекламные SDK, аналитика, тяжелые фреймворки (Compose, Flutter, React Native).

---

## 5. РАЗРЕШЕНИЯ ANDROID

| Разрешение | Тип | Назначение |
|------------|-----|------------|
| `INTERNET` | Normal | Локальный HTTP-сервер, DLNA обнаружение (только локальная сеть) |
| `ACCESS_WIFI_STATE` | Normal | Информация о сети Wi-Fi |
| `ACCESS_NETWORK_STATE` | Normal | Статус сетевого подключения |
| `SYSTEM_ALERT_WINDOW` | Special | Overlay-окно для программного затемнения |
| `WRITE_SETTINGS` | Special | Попытка записи системной яркости (документировано: не работает на Android TV) |
| `RECEIVE_BOOT_COMPLETED` | Normal | Автозапуск после включения |
| `REQUEST_DELETE_PACKAGES` | Normal | Удаление приложений из лаунчера |
| `FOREGROUND_SERVICE` | Normal | Медиаприёмник в фоне |
| `WAKE_LOCK` | Normal | Экран включен во время воспроизведения |
| `READ_MEDIA_IMAGES` / `READ_MEDIA_VIDEO` / `READ_MEDIA_AUDIO` | Normal | Доступ к локальным медиафайлам |
| `POST_NOTIFICATIONS` | Runtime (Android 13+) | Уведомления о статусе трансляции |
| `CHANGE_WIFI_MULTICAST_STATE` | Normal | DLNA/SSDP обнаружение (мльтикаст) |

**Не запрашивать:** CONTACTS, CAMERA, MICROPHONE, LOCATION, SMS, CALL_PHONE — не нужны для лаунчера.

---

## 6. АРХИТЕКТУРНЫЙ ПАТТЕРН

**Clean Architecture Lite** (без избыточных слоев для экономии RAM):

```
UI Layer (Fragments + ViewModels)  ←  Domain Layer (UseCases, Repository interfaces)  ←  Data Layer (Room, SharedPreferences, Managers)
```

- **ViewModel** — состояние экрана, выживает при смене ориентации
- **Repository** — абстракция над данными (приложения, настройки)
- **Manager** — системная логика (яркость, медиа, устройство, пульт)
- **AppContainer** — простой manual DI-контейнер (싱글тоны)

**TV vs TV Box профили:**
- `TvProfile` — крупные карточки, большие иконки, увеличенные отступы, анимации по умолчанию включены
- `TvBoxProfile` — компактные карточки, меньшие иконки, уменьшенные отступы, анимации отключены по умолчанию, кэш иконок уменьшен
- Выбор профиля автоматически по объему RAM (< 2 ГБ → TV Box) и вручную в настройках

---

## 7. МЕХАНИЗМ ПРОГРАММНОГО ТЕМНЕНИЯ

1. **Окно лаунчера:** `WindowManager.LayoutParams.screenBrightness` (0.0–1.0) — влияет только на окно лаунчера, без разрешений.
2. **Overlay поверх других приложений:** `TYPE_APPLICATION_OVERLAY` + `FLAG_DIM_BEHIND`, `dimAmount` 0.0–1.0 — требует `SYSTEM_ALERT_WINDOW` (пользователь включает в настройках).
3. **HUD индикатор:** маленький диалог с уровнем затемнения, автоскрытие через настраиваемый таймер.
4. **Сохранение:** последнее значение в `SharedPreferences`.
5. **Кнопки:** маппинг на Громкость +/- и отдельные кнопки яркости (через `RemoteManager`).
6. **Ограничение:** не работает над защищённым видео (DRM/Widevine L1) и многими IPTV-плеерами — честно документируется.
7. **Аппаратная яркость ТВ:** не реализуется, не имитируется. Пользователю выводится честное сообщение, если физическая яркость недоступна.

---

## 8. МЕДИАПРИЁМНИК (MVP)

- **HTTP-сервер:** встроенный на NanoHTTPD, локальный Wi-Fi, поддержка `Range` для seek в видео.
- **DLNA/UPnP DMR:** SSDP обнаружение, AVTransport/RenderingControl/ConnectionManager SOAP, объявляет себя как `MediaRenderer:1`.
- **Загрузка:** endpoint `POST /upload` для фото/видео/аудио, сохранение во внутреннее хранилище приложения.
- **Воспроизведение:** Media3/ExoPlayer для видео/аудио, ImageView для фото.
- **Ограничение:** только локальная сеть, без интернета, без транскодинга.

---

## 9. ПЛАН ТЕСТИРОВАНИЯ

| Уровень | Что тестировать | Инструмент |
|---------|-----------------|------------|
| Unit | ViewModels, Repositories, Managers (бизнес-логика) | JUnit 5 + MockK |
| UI | Навигация пультом, фокус, запуск приложений, затемнение | Espresso + UI Automator |
| Интеграция | HTTP медиаприёмник, DLNA обнаружение, загрузка файлов | Инструментальные тесты на эмуляторе/устройстве |
| Устройство (X96Q) | RAM < 60 МБ в простое, холодный старт < 0.5 с, 720p/1080p/4K, оба ABI | `adb shell dumpsys meminfo`, `adb logcat`, замер секундомером |
| Brightness | Затемнение окна + overlay, HUD, сохранение после перезагрузки | Реальное устройство, визуальная проверка |
| Media Receiver | Загрузка фото/видео с телефона, воспроизведение на ТВ | Реальный телефон + X96Q в одной Wi-Fi |
| AirPlay (v1.1) | iPhone видит AL TV, аудио идёт на ТВ | Реальный iPhone, та же Wi-Fi |

**Критерии прогресса:** каждая функция проверяется на реальном устройстве/эмуляторе перед переходом к следующей. Критические ошибки блокируют следующий этап.

---

## 10. БЭКАП И ВОССТАНОВЛЕНИЕ

- Настройки сохраняются в `SharedPreferences` (зашифрованные при необходимости).
- Бэкап: экспорт настроек в JSON-файл во внутреннее хранилище или на USB.
- Восстановление: импорт JSON, перезапись настроек, перезапуск лаунчера.
- Автоматическое сохранение при изменении любых настроек.
- Порядок приложений, категории, favourite хранятся в Room БД и включаются в бэкап.

---

*Подготовлено для Этапа 1. Реализация начнётся после согласования этой архитектуры.*