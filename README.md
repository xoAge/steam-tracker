# steam-tracker

[![CI](https://github.com/xoAge/steam-tracker/actions/workflows/ci.yml/badge.svg)](https://github.com/xoAge/steam-tracker/actions/workflows/ci.yml)

Учебный сервис, который следит за онлайном и скидками игр в Steam, находит всплески онлайна
по z-score и присылает уведомления в Telegram.

# Технологии
- Java 21, Spring Boot 4.2
- PostgreSQL, Redis, Flyway
- Docker Compose, GitHub Actions

## Что умеет

| Возможность | Как сделано |
| --- | --- |
| Сбор онлайна и цен | планировщик, публичные эндпоинты Steam без ключа |
| Устойчивость к сбоям Steam | ретраи с экспоненциальной паузой и jitter, `Retry-After`, circuit breaker |
| Лимит запросов | скользящее окно на Redis (Lua), отдельный лимит на каждый хост Steam |
| Кеш ответов | cache-aside в Redis, регион входит в ключ цены |
| Временные ряды | PostgreSQL, повторная запись того же снимка игнорируется |
| Всплески онлайна | z-score по тому же часу суток за 7 суток |
| Скидки | алерт, когда скидка выросла и достигла порога |
| Уведомления | Telegram, cooldown в Redis |
| Несколько инстанций | блокировка цикла сбора в Redis |
| API | REST, Swagger UI, ошибки в формате `ProblemDetail` |

## Архитектура

```mermaid
flowchart LR
    subgraph Steam
        A1["api.steampowered.com<br/>онлайн"]
        A2["store.steampowered.com<br/>цены, скидки"]
    end

    subgraph App["steam-tracker"]
        S["Планировщик<br/>онлайн:5 мин,цены:30 мин"]
        C["CollectionService<br/>сбой игры не ломает цикл"]
        SRC["Источники данных<br/>кэш-breaker-ретраи-лимит"]
        OBS["Наблюдатели"]
        SP["PlayersSpikeAnalyzer<br/>z-score"]
        DI["PriceDiscountAnalyzer"]
        AD["AlertDispatcher<br/>cooldown"]
        API["REST API + Swagger"]
    end

    PG[("PostgreSQL<br/>снимки, всплески")]
    R[("Redis<br/>кеш,лимиты,блокировки")]
    TG["Telegram"]

    S --> C --> SRC
    SRC --> A1
    SRC --> A2
    SRC <--> R
    S <-->|"блокировка цикла"| R
    C --> PG
    C --> OBS
    OBS --> SP
    OBS --> DI
    SP --> PG
    SP --> AD
    DI --> AD
    AD <--> R
    AD --> TG
    API --> PG
```

### Цепочка запроса к Steam

Каждый источник данных собран из декораторов, остальной код видит только порт
`PlayersSource` или `PriceSource`:

```
кэш (Redis) → circuit breaker → ретраи → лимит (Redis) → клиент Steam
```

- Попадание в кэш не тратит лимит и не обращается к Steam.
- Лимитер стоит внутри ретраев, поэтому каждая повторная попытка тоже считается в лимите.
- Свой лимит запросов не считается сбоем Steam и не размыкает breaker.
- Ретраи только для временных сбоев: 429, 5xx, таймауты. Пауза учитывает `Retry-After`.

### Структура пакетов

| Пакет | Ответственность |
| --- | --- |
| `domain` | порты и доменные типы, без Spring и без Steam |
| `steam` | клиенты Steam, DTO, маппер |
| `cache`, `ratelimit`, `resilience` | декораторы источников |
| `collection` | планировщик и сбор снимков |
| `spike`, `discount` | детекторы и анализаторы |
| `notification` | форматирование, cooldown, отправка в Telegram |
| `persistence` | JDBC-реализации репозиториев |
| `catalog`, `history`, `api` | сервисы и REST API |
| `config` | сборка бинов и цепочек |

## Быстрый старт

Нужны JDK 21 и Docker.

### Из IDE или Maven
```bash
docker compose up -d
./mvnw spring-boot:run
```

Проверка: http://localhost:8080/actuator/health

Swagger UI: http://localhost:8080/swagger-ui.html

### Всё в Docker

```bash
docker compose --profile app up -d --build
```

Приложение стартует после того, как Postgres и Redis станут healthy. Токены Telegram берутся из файла `.env`
(образец в `.env.example`). Остановить: `docker compose --profile app down`.

### Порты

В `docker-compose.yml` Postgres и Redis опубликованы на нестандартных портах `5440` и `6380`,
чтобы не конфликтовать с локальными установками. Значения по умолчанию в `application.properties`
им соответствуют. Миграции Flyway применяются при старте. Миграция `V2` добавляет демонстрационные игры , 
чтобы сбор работал сразу.

### Переменные окружения

| Переменная | По умолчанию | Назначение |
| --- | --- | --- |
| `DB_URL` | `jdbc:postgresql://localhost:5440/steam_tracker` | подключение к PostgreSQL |
| `DB_USER`, `DB_PASSWORD` | `steam`, `steam` | учётные данные |
| `REDIS_HOST`, `REDIS_PORT` | `localhost`, `6380` | подключение к Redis |
| `TELEGRAM_ENABLED` | `false` | включить уведомления в Telegram |
| `TELEGRAM_BOT_TOKEN` | - | токен бота от @BotFather |
| `TELEGRAM_CHAT_ID` | - | id чата |

## Как пользоваться

1. Запустите сервис (см. выше) и откройте Swagger UI.
2. Добавьте игру: `POST /apps` с `appId` из адреса магазина
   (`store.steampowered.com/app/292030/` это `292030`).

   ```powershell
   Invoke-RestMethod -Method Post -Uri http://localhost:8080/apps -ContentType "application/json" -Body '{"appId":292030,"name":"The Witcher 3"}'
   ```

3. Сбор идёт сам: первый проход через 10 секунд после старта, дальше онлайн раз в 5 минут, цены раз в 30.
   Регион цен задаёт `steam.store.country-code` (по умолчанию `ru`).
4. Смотрите данные в Swagger UI или запросами:

   ```powershell
   Invoke-RestMethod "http://localhost:8080/apps/292030/players?limit=10"
   Invoke-RestMethod "http://localhost:8080/apps/292030/prices?limit=10"
   Invoke-RestMethod "http://localhost:8080/spikes"
   ```

5. Для уведомлений в Telegram создайте бота в @BotFather, напишите ему любое сообщение, возьмите `chat_id`
   из `https://api.telegram.org/bot<ТОКЕН>/getUpdates` и задайте `TELEGRAM_ENABLED=true`,
   `TELEGRAM_BOT_TOKEN`, `TELEGRAM_CHAT_ID` (для Docker положите их в `.env`).
6. Когда ждать алерты:
    - скидка: после второго снимка цены (около 30 минут), если скидка выросла и достигла 10%;
    - всплеск: после накопления истории того же часа суток, примерно через двое суток.
7. Прекратить отслеживание: `DELETE /apps/{appId}`. История сохраняется, повторный `POST` включает игру снова.

У бесплатных игр цены нет, для них снимки цен не пишутся. Одинаковый алерт приходит не чаще раза в 6 часов.

## Источники данных

- Онлайн: `ISteamUserStats/GetNumberOfCurrentPlayers`.
- Цены и скидки: `store.steampowered.com/api/appdetails` с `filters=price_overview`.

Эндпоинты не имеют официальной документации. Значения лимитов в проекте консервативные
и настраиваются: `steam.rate-limit.*`.

Особенности `appdetails`, которые учитывает маппер:

| Случай | Ответ Steam | Результат |
| --- | --- | --- |
| Платная игра | `data` это объект с `price_overview` | `Priced` |
| Бесплатная игра | `"data": []` | `NoPrice` |
| Неизвестный appId | `"success": false` | `UnknownApp` |

## Детектор всплесков

После каждого снимка онлайна текущее значение сравнивается с тем же часом суток (UTC)
за предыдущие 7 суток. Вечерний пик не считается всплеском.

```
z = (x − μ) / max(σ, 5% от μ, 1)
```

- Всплеск при `z ≥ 3`, и только вверх.
- Нижние границы отклонения защищают от деления на ноль и от ложных срабатываний у ровных рядов.
- Пока в истории меньше 24 точек, оценка не делается.
- Детектор это чистая функция без Spring и базы, она покрыта юнит-тестами.

Настройки: `steam.spike.*`. Найденные всплески сохраняются в таблицу `spike_event`.

## Алерты

События: всплеск онлайна и рост скидки (от `steam.discount.min-percent`, по умолчанию 10%).
Одинаковое событие отправляется не чаще раза в `steam.alerts.cooldown` (по умолчанию 6 часов).
Если отправка не удалась, cooldown снимается, и повтор будет при следующем снимке.
Первое наблюдение за игрой скидкой не считается: сравнивать пока не с чем.
Если Redis недоступен, алерты не отправляются.

## Хранилища

Таблицы PostgreSQL: `tracked_app`, `players_snapshot`, `price_snapshot`, `spike_event`.

| Ключ Redis | Что хранит |
| --- | --- |
| `steam:cache:players:{appId}` | кэш онлайна |
| `steam:cache:price:{cc}:{appId}` | кэш цены с учётом региона |
| `steam:rate:api`, `steam:rate:store` | ZSET с временем запросов, лимиты по хостам Steam |
| `steam:lock:collect:{метрика}` | блокировка цикла сбора |
| `steam:alert:{событие}` | cooldown алерта |

## API

Ошибки возвращаются в формате `ProblemDetail`.

| Метод | Путь | Что делает |
| --- | --- | --- |
| POST | `/apps` | начать отслеживать игру (`appId`, `name`) |
| GET | `/apps` | список игр, включая отключённые |
| GET | `/apps/{appId}` | одна игра |
| DELETE | `/apps/{appId}` | прекратить отслеживание, история сохраняется |
| GET | `/apps/{appId}/players?limit=100` | история онлайна, новые первыми |
| GET | `/apps/{appId}/prices?limit=100` | история цен и скидок |
| GET | `/spikes?appId=&limit=100` | последние всплески |

`limit` приводится к диапазону 1–1000. История неизвестной игры даёт 404.
API не защищён авторизацией: для публичного развёртывания её нужно добавить.

## Тесты

```bash
./mvnw verify
```

Нужен запущенный Docker: интеграционные тесты поднимают PostgreSQL и Redis через Testcontainers.
Логика детекторов, ретраев, breaker и клиентов Steam проверяется быстрыми тестами без Docker.
Клиенты Steam тестируются на `MockRestServiceServer` с реальными образцами ответов.
