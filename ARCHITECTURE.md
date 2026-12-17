# GameLibrary — Архитектура и документация модулей

Клиент-серверное настольное приложение для учёта, оценки и каталогизации видеоигр с поддержкой импорта библиотеки из **Steam** и обогащения метаданных через **RAWG API**. Проект реализован как многомодульная сборка Maven (`common`, `database`, `server`, `client`) на базе **Java 21+** и **JavaFX**.

## Принцип работы
1. **Клиент (`client`)** отображает интерфейс на JavaFX и передаёт действия пользователя в `GameServiceProxy`.
2. **Прокси (`GameServiceProxy`)** формирует сетевой пакет `RequestDto` и отправляет его по TCP на сервер (`localhost:5555`).
3. **Сервер (`server`)** принимает запрос в `ConnectionHandler`, выполняет бизнес-логику, при необходимости обращается к **Steam Web API** / **RAWG API** и сохраняет данные через слой **`database`** в локальную СУБД **H2**.

## Структура модулей

### 1. common — Общий контракт и протокол
* `org.example.steamlib.common.dto`: `RequestDto`, `ResponseDto`, `GameDto`, `UserDto`, `LibraryEntryDto`, `LibraryStatus`, `SteamIdPayload`, `SearchPayload`, `LibraryOpPayload`, `RatePayload`, `UserIdPayload`.
* `org.example.steamlib.common.protocol`: `RequestTypes`, `RatingScale`.
* `org.example.steamlib.common.service`: `GameService`.

### 2. database — Слой хранения данных (JDBC / H2)
* `org.example.steamlib.database.db`: `Database`, `DatabaseInitializer` (инициализация из `schema.sql`).
* `org.example.steamlib.database.model`: `User`, `Game`, `LibraryEntry`.
* `org.example.steamlib.database.repository` & `repository.jdbc`: `JdbcUserRepository`, `JdbcGameRepository`, `JdbcGenreRepository`, `JdbcLibraryRepository`, `JdbcUtil`, `DatabaseStorageException`.

### 3. server — Серверная логика и внешние API
* `org.example.steamlib.server` & `server.config`: `Main`, `AppConfig`, `ServiceFactory`.
* `org.example.steamlib.server.net`: `ServerApp`, `ConnectionHandler`, `ConnectionHandlerFactory`.
* `org.example.steamlib.server.api` & `api.impl`: `HttpSteamApi`, `HttpRawgCatalog`.
* `org.example.steamlib.server.service`, `matching`, `mapper`: `GameServiceImpl`, `LibraryServiceImpl`, `StrictTitleMatcher`, `GameMapper`, `ApiConnectionException`, `GameNotFoundException`.

### 4. client — Графический интерфейс (JavaFX)
* `org.example.steamlib.client` & `client.net`: `App`, `GameServiceProxy`.
* `org.example.steamlib.client.ui.view`: `LoginView`, `MainView`, `LibraryView`, `ProfileView`.
* `org.example.steamlib.client.ui.component`, `model`, `util`: `GameGridCard`, `FullGameDialog`, `QuickGamePopOver`, `ActivityRowCard`, `LogoutConfirmDialog`, `GameItem`, `UiFactory`.
