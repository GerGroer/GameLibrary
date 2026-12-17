# Steam Library

Семестровая работа по дисциплине «Программирование на Java».

**Steam Library** — клиент-серверное приложение для ведения личной игровой библиотеки в стилистике Steam
(тёмная тема, карточки игр, фильтры по статусам, оценка звёздами). Данные библиотеки хранятся на сервере в H2,
игры подтягиваются из Steam Web API и каталога RAWG.

## Участники команды

| Участник | GitHub | Зона ответственности |
|---|---|---|
| Максим Нарольский | [GerGroer](https://github.com/GerGroer) | База данных, JDBC-репозитории, документация |
| Дмитрий Юркин | [y0urst1k](https://github.com/y0urst1k) | Сервер: протокол, сервисы, Steam/RAWG, логирование |
| Платон Сотниченко | [YoAngello](https://github.com/YoAngello) | Клиент JavaFX |

## Выбранный вариант

Собственная тема: **«Библиотека игр (Steam Library)»**. Требования к собственным темам выполнены:

- **JavaFX** — клиент (`client`);
- **сетевые соединения** — TCP-сокеты, обмен сообщениями в формате JSON (`common/protocol`, `ConnectionHandler`, `GameServiceProxy`);
- **база данных** — H2 + JDBC (`database`);
- **логирование** — SLF4J + Logback: действия пользователей в консоль, исключительные ситуации в файл `app-errors.log`.

## Функциональность

- Вход по SteamID64; пользователь создаётся автоматически.
- Импорт библиотеки из Steam; данные игр (описание, жанры, обложка) обогащаются через RAWG.
- Профиль со сводкой, библиотека карточками и списком, поиск по названию, фильтр по статусу, сортировка.
- Статусы: «Играю», «Пройдено», «В планах», «Брошено» — изменяются в интерфейсе и сохраняются на сервере.
- Личная оценка игры звёздами (шкала 1–5).
- Демо-режим клиента без сервера.

## ER-диаграмма

```mermaid
erDiagram
    USERS ||--o{ USER_LIBRARY : owns
    GAMES ||--o{ USER_LIBRARY : appears_in
    GAMES ||--o{ GAME_GENRES : has
    GENRES ||--o{ GAME_GENRES : classifies

    USERS {
        INT id PK
        VARCHAR username UK
        VARCHAR steam_id UK
        TIMESTAMP created_at
    }

    GAMES {
        INT id PK
        INT rawg_id UK
        INT steam_app_id UK
        VARCHAR title
        CLOB description
        VARCHAR cover_url
        DOUBLE metacritic_rating
    }

    USER_LIBRARY {
        INT id PK
        INT user_id FK
        INT game_id FK
        VARCHAR status
        INT playtime_minutes
        INT personal_rating
        CLOB notes
        TIMESTAMP added_at
    }

    GENRES {
        INT id PK
        VARCHAR name UK
    }

    GAME_GENRES {
        INT game_id PK, FK
        INT genre_id PK, FK
    }
```

Подробное описание таблиц: [DATABASE.md](DATABASE.md).

## Структура проекта

Maven multi-module, корневой пакет `org.example.steamlib`:

| Модуль | Назначение |
|---|---|
| `common` | DTO, типы запросов (`RequestTypes`), шкала оценок, контракт `GameService` |
| `database` | Модели, интерфейсы репозиториев, JDBC-реализации для H2, `schema.sql`, инициализация БД |
| `server` | TCP-сервер, бизнес-логика, клиенты Steam и RAWG, логирование |
| `client` | JavaFX-клиент (экраны, карточки, `GameServiceProxy`) |

Слои сервера: `net` → `service` → репозитории (`database`) → H2.

## Технологии

Java 25, Maven 3.9+, JavaFX 25, ControlsFX, Gson 2.11, H2 2.3.232, SLF4J + Logback.

## Запуск

Нужны **JDK 25** и **Maven 3.9+**.

1. Сборка из корня проекта:

```bash
mvn clean install
```

2. Настройки сервера: скопируйте `server/application.properties.example` в `server/application.properties`
   и заполните `rawg.api-key` и `steam.api-key` (файл не коммитится).

3. Запуск сервера (из папки `server`, чтобы нашёлся `application.properties`):

```bash
cd server
java -jar target/server-1.0.0.jar
```

   База создаётся автоматически в `server/data/steamlib.mv.db`, ошибки пишутся в `server/app-errors.log`.

4. Запуск клиента:

```bash
mvn -f client/pom.xml javafx:run
```

   На экране входа укажите адрес сервера (по умолчанию `localhost:5555`) и свой SteamID64.
   Кнопка «Демо-режим» открывает интерфейс без сервера.

Скрипт БД можно выполнить вручную командой `org.h2.tools.RunScript` — см. [DATABASE.md](DATABASE.md).

## Ограничения текущей версии

- Заметки к играм отображаются, но не редактируются: в протоколе нет запроса на их сохранение.
- Оценку можно поставить или изменить, снять — нельзя.
- Поиск ищет по уже импортированным в базу играм, прямой поиск по каталогу RAWG не подключён.
- Импорт больших библиотек Steam выполняется последовательно и может занять несколько минут.
- Проект не прошёл проверку сборки в среде без JDK 25 и Maven: перед сдачей выполните `mvn clean install` и пройдите сценарий «вход → импорт → смена статуса → оценка».
