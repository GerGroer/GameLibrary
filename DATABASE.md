# Схема базы данных Steam Library

СУБД: **H2**. SQL-источник схемы: `database/src/main/resources/schema.sql`.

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

## Таблицы

### `users` — пользователи

| Поле | Тип | Ограничения | Назначение |
|---|---|---|---|
| `id` | INT | PK, identity | Внутренний идентификатор |
| `username` | VARCHAR(100) | NOT NULL, UNIQUE | Имя пользователя |
| `steam_id` | VARCHAR(32) | UNIQUE | Идентификатор Steam |
| `created_at` | TIMESTAMP | NOT NULL, default CURRENT_TIMESTAMP | Дата создания |

### `games` — каталог игр

| Поле | Тип | Ограничения | Назначение |
|---|---|---|---|
| `id` | INT | PK, identity | Внутренний идентификатор |
| `rawg_id` | INT | UNIQUE | Идентификатор игры в RAWG |
| `steam_app_id` | INT | UNIQUE | Идентификатор приложения Steam |
| `title` | VARCHAR(255) | NOT NULL | Название |
| `description` | CLOB | — | Описание |
| `cover_url` | VARCHAR(1000) | — | URL обложки |
| `metacritic_rating` | DOUBLE | 0–100 или NULL | Оценка Metacritic |

### `user_library` — игры в пользовательских библиотеках

| Поле | Тип | Ограничения | Назначение |
|---|---|---|---|
| `id` | INT | PK, identity | Идентификатор записи |
| `user_id` | INT | FK → users.id, NOT NULL | Владелец библиотеки |
| `game_id` | INT | FK → games.id, NOT NULL | Игра |
| `status` | VARCHAR(20) | NOT NULL, default BACKLOG | Статус прохождения |
| `playtime_minutes` | INT | NOT NULL, >= 0 | Время игры в минутах |
| `personal_rating` | INT | 1–5 или NULL | Личная оценка |
| `notes` | CLOB | — | Заметки |
| `added_at` | TIMESTAMP | NOT NULL, default CURRENT_TIMESTAMP | Дата добавления |

Ограничение `UNIQUE (user_id, game_id)` не позволяет добавить одну игру в библиотеку одного пользователя дважды.

Допустимые статусы: `BACKLOG`, `PLAYING`, `COMPLETED`, `DROPPED`.

### `genres` — жанры

| Поле | Тип | Ограничения | Назначение |
|---|---|---|---|
| `id` | INT | PK, identity | Идентификатор жанра |
| `name` | VARCHAR(100) | NOT NULL, UNIQUE | Название жанра |

### `game_genres` — связь игр и жанров

| Поле | Тип | Ограничения | Назначение |
|---|---|---|---|
| `game_id` | INT | PK, FK → games.id | Игра |
| `genre_id` | INT | PK, FK → genres.id | Жанр |

Составной первичный ключ `(game_id, genre_id)` исключает повтор одного жанра у одной игры.

## Связи

- `users` 1:N `user_library`: у пользователя много записей библиотеки.
- `games` 1:N `user_library`: одна игра может находиться в библиотеках многих пользователей.
- `games` M:N `genres`: связь реализована через `game_genres`.

## Правила удаления

- Удаление пользователя каскадно удаляет его записи из `user_library`.
- Удаление игры каскадно удаляет её связи с жанрами.
- Удаление жанра каскадно удаляет связи в `game_genres`.
- Удалить игру, на которую ссылается `user_library`, нельзя без предварительного удаления соответствующих записей.

## Как схема используется в коде

- SQL-источник: `database/src/main/resources/schema.sql`. Скрипт идемпотентен (`CREATE TABLE IF NOT EXISTS`).
- При старте сервера `DatabaseInitializer` выполняет его через `org.h2.tools.RunScript`.
- JDBC-репозитории: `database/.../repository/jdbc/` (`JdbcUserRepository`, `JdbcGameRepository`,
  `JdbcLibraryRepository`, `JdbcGenreRepository`). Модели и интерфейсы репозиториев находятся только в модуле `database`,
  сервер использует их, а не собственные копии.
- Жанры в модели `Game` — `List<String>`. `JdbcGameRepository` сохраняет игру и её жанры в одной транзакции
  (`genres` + `game_genres`).
- Шкала личной оценки едина во всём проекте: **1–5** (`RatingScale` в `common`, `CHECK` в `schema.sql`, звёзды в клиенте).

Ручной запуск скрипта:

```bash
java -cp "<путь до h2-2.3.232.jar>" org.h2.tools.RunScript \
  -url "jdbc:h2:./data/steamlib" -user sa -password "" \
  -script database/src/main/resources/schema.sql
```
