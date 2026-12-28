# Әдет трекері

Күнделікті әдеттерге арналған қызғылт қолданба. Интернет болмаса да жұмыс істейді: экран деректі тек Room-нан алады.

- Өлшенетін мақсат (мл, минут, км, қадам, бет), «+» басқанда карточка толады. Әр күнге қысқа жазба.
- Серия, 7 / 30 / 100 күндік жетістіктер, әдет күнтізбесі, жылдық карта, апта / ай / жыл есебі.
- Фокус таймері және кодпен жасалған табиғат дыбыстары.
- Әр әдетке бөлек еске салу, хабарламаның өзінен белгілеу.
- Басты экранға төрт виджет: бүгінгі әдеттер, күн шеңбері, апта кестесі, ай күнтізбесі.
- ZenQuotes күн цитатасы: таңдаулыға сақтау және бөлісу.

## Іске қосу

1. Android Studio: **File → Open → HabitTracker**.
2. Gradle Sync аяқталғанын күтіңіз (алғашқы рет интернет керек).
3. Телефонды не эмуляторды (Android 8.0+) таңдап, **Run** басыңыз.

Тесттер: `gradlew.bat testDebugUnitTest` (83 тест). DAO мен миграция тесттері Robolectric арқылы
нағыз Room-да өтеді, сондықтан алғашқы іске қосуда интернет керек.
APK: `gradlew.bat assembleDebug`, файл `app/build/outputs/apk/debug/` ішінде.

## Құрылымы

- `data/local`: Room кестелері, DAO, миграция. Кесте схемалары `app/schemas/` ішінде.
- `data/remote`: ZenQuotes API.
- `data/repository`: экран мен деректер арасындағы қабат.
- `data/settings`: есім, тақырып, еске салу уақыты, фокус таңдауы (DataStore).
- `domain`: серия, жетістік, есеп, жаңа күнге өту. Android-қа тәуелді емес.
- `focus`: таймер логикасы, дыбыс генераторы, алдыңғы жоспар сервисі.
- `work`: еске салу, хабарламалар және цитатаны жаңарту (WorkManager).
- `widget`: басты экран виджеттері (Glance).
- `ui`: 12 экран, ортақ компоненттер, стиль.

## Рөлдер (ұсыныс, команда бекітеді)

| Адам | Модуль | Файлдар |
| --- | --- | --- |
| 1-адам, Database | Room | `data/local/`, `HabitRepository`, `FocusRepository`, `HabitDaoTest`, `MigrationTest`, `HabitRepositoryTest` |
| 2-адам, UI/UX | Интерфейс | `ui/`, `widget/`, `MainActivity`, `res/` |
| 3-адам, Backend/API | ZenQuotes, фокус сервисі | `data/remote/`, `QuoteRepository`, `QuoteSyncWorker`, `ui/quote/ShareQuote`, `focus/`, `QuoteRepositoryTest` |
| 4-адам, Logic & Testing | Серия, статистика, еске салу | `domain/`, `work/` (еске салу мен хабарлама), `data/settings/`, ViewModel және domain тесттері |

## Стек

Kotlin, Jetpack Compose, Coroutines/Flow, Room, Retrofit, WorkManager, DataStore, Glance, JUnit, Robolectric, LeakCanary.

Қаріптер: Onest және Literata (SIL Open Font License, мәтіні `licenses/` ішінде).

## Әр студенттің өзгерістері

Әр студент өз модулінде нені өзгерткенін және тексергенін осы жерге жазады:

- 1-адам:
- 2-адам:
- 3-адам:
- 4-адам:
