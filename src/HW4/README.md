# HW4 — «ВышМаркет»

Асинхронное межсервисное взаимодействие. Два микросервиса — **Orders** (заказы) и **Payments**
(счета/оплата) — общаются через **Kafka** по паттернам Transactional Outbox / Inbox.

## Архитектура

```
  ┌───────┐      ┌─────────────┐
  │ Юзер  │◀────▶│ API Gateway │  (8080, только роутинг)
  └───────┘      └─────────────┘
                   │         │
                   ▼         ▼
        ┌──────────────┐  ┌──────────────────┐
        │ Payments     │  │  Orders Service  │  (8082)  (8081)
        │ Service      │  │                  │
        └──────────────┘  └──────────────────┘
             ▲  │               ▲  │
             │  ▼               │  ▼
        ┌────────────────────────────────┐
        │            Kafka              │
        └────────────────────────────────┘
```

| Сервис     | Порт                              | БД                      | Назначение                                   |
|------------|-----------------------------------|-------------------------|----------------------------------------------|
| `gateway`  | 8080                              | —                       | роутинг синхронных HTTP-запросов             |
| `orders`   | 8081                              | `orders` (PostgreSQL)   | создание заказа, список/статус заказов       |
| `payments` | 8082                              | `payments` (PostgreSQL) | счёт, пополнение, баланс, списание по заказу |
| `kafka`    | 9092 (host) / 19092 (внутри сети) | —                       | брокер сообщений                             |

Каждый сервис владеет собственной базой данных. В каждом запросе передаётся `user_id`
(в теле запроса или в пути URL). У одного пользователя не более одного счёта.

## API-контракты

### Payments Service (`/api/accounts`)

| Метод  | Путь                            | Тело                 | Ответ              |
|--------|---------------------------------|----------------------|--------------------|
| `POST` | `/api/accounts`                 | `{"userId": "u1"}`   | `201` `AccountDto` |
| `POST` | `/api/accounts/{userId}/top-up` | `{"amount": 100.00}` | `200` `AccountDto` |
| `GET`  | `/api/accounts/{userId}`        | —                    | `200` `AccountDto` |

`AccountDto = { "userId": string, "balance": number }`

### Orders Service (`/api/orders`)

| Метод  | Путь                              | Тело/параметры                      | Ответ                         |
|--------|-----------------------------------|-------------------------------------|-------------------------------|
| `POST` | `/api/orders`                     | `{"userId","amount","description"}` | `201` `OrderDto` (status=NEW) |
| `GET`  | `/api/orders?userId=u1`           | query `userId`                      | `200` `OrderDto[]`            |
| `GET`  | `/api/orders/{orderId}?userId=u1` | query `userId`                      | `200` `OrderDto`              |

`OrderDto = { "id", "userId", "amount", "description", "status" }`,
`status ∈ { NEW, FINISHED, CANCELLED }`.

Все сценарии, кроме создания заказа, — синхронные.

## Асинхронное взаимодействие (Kafka)

Два топика (имена — константы в `ftv.market.common.messaging.Topics`):

| Топик                   | Производитель → Потребитель | Формат значения (JSON)                   |
|-------------------------|-----------------------------|------------------------------------------|
| `order.payment.request` | Orders → Payments           | `{"orderId","userId","amount"}`          |
| `order.payment.result`  | Payments → Orders           | `{"orderId","userId","result","reason"}` |

- `result ∈ { SUCCESS, FAIL }`.
- `reason` — причина неудачи (`NO_ACCOUNT`, `INSUFFICIENT_FUNDS`, `INVALID_AMOUNT`), `null` при успехе.
- **Ключ сообщения = `orderId`** — это ключ дедупликации/идемпотентности.

### Сценарий создания заказа и автооплаты

1. `POST /api/orders` → Order Service в **одной транзакции** создаёт заказ и запись в
   таблицу `outbox` (transactional outbox, часть 1). Ответ пользователю — сразу (заказ `NEW`).
2. Outbox-релей Order Service асинхронно вычитывает неотправленные записи и публикует их в
   `order.payment.request` (часть 2).
3. Payments Service читает задачу и сохраняет её в таблицу `inbox` (transactional inbox, часть 1).
4. Payments Service выполняет задачу (часть 2) и в той же транзакции пишет событие результата в
   свой `outbox`:
    - нет счёта → `FAIL (NO_ACCOUNT)`;
    - не хватает денег → `FAIL (INSUFFICIENT_FUNDS)`;
    - списалось → `SUCCESS`.
5. Outbox-релей Payments Service публикует событие в `order.payment.result` (часть 2).
6. Order Service читает результат и обновляет статус заказа (`FINISHED`/`CANCELLED`).
   Изменение идемпотентно, отдельный inbox не обязателен.

## Отказоустойчивость и гарантии

- **At-least-once** — гарантируется Kafka (повторная доставка при сбое/ребалансе) и
  повторной отправкой из outbox.
- **Effectively exactly-once списания** — идемпотентная обработка по ключу `orderId`:
  дубль сообщения обрабатывается повторно, но деньги за заказ списываются не более одного раза.
- **Transactional Outbox (Orders)** — запись заказа и задачи на оплату атомарны; отправка в
  Kafka отделена от бизнес-транзакции, поэтому сообщение не теряется и не появляется «лишний» раз.
  Outbox-релей захватывает строки по одной с lease (`locked_until`) и отправляет их вне транзакции БД;
  при сбое строка освобождается для повтора и не блокирует остальные сообщения.
- **Transactional Inbox + Outbox (Payments)** — получение задачи, её обработка и запись ответного
  события связаны с транзакциями БД; offset в Kafka чекпоинтится, но бизнес-эффект идемпотентен.
- **Корректность баланса при параллельных операциях** — атомарное условное списание
  (Compare-and-Swap, `UPDATE ... SET balance = balance - ? WHERE user_id = ? AND balance >= ?`),
  поэтому параллельные пополнения/списания не «ломают» учёт.

## Структура проекта

```
src/HW4
├── common/        общие DTO и контракты сообщений (ftv.market.common.*)
├── gateway/       API Gateway (роутинг)
├── orders/        Orders Service
├── payments/      Payments Service
├── docker-compose.yml
└── README.md
```

## Запуск

```bash
docker compose -f src/HW4/docker-compose.yml up --build
```

- Gateway: `http://localhost:8080`
- Kafka (для внешних клиентов/дебага): `localhost:9092`
- Swagger UI каждого сервиса: `http://localhost:<port>/swagger-ui/index.html`

Локальная сборка (без Docker): `./gradlew :src:HW4:orders:bootJar` и т.п. Для запуска вне
Docker нужны поднятые PostgreSQL и Kafka (см. `application.yml`, переменные `DB_URL`,
`KAFKA_BOOTSTRAP_SERVERS`).

## Статус реализации

- **Payments Service — реализован:** счета (создание/пополнение/баланс), Flyway-миграции,
  transactional inbox + outbox, Kafka consumer `order.payment.request`, outbox-релей в
  `order.payment.result`, идемпотентное списание с атомарным CAS по балансу.
- **Orders Service — реализован:** создание/список/статус заказов, Flyway-миграции,
  transactional outbox (заказ и задача на оплату в одной транзакции), outbox-релей в
  `order.payment.request`, Kafka consumer `order.payment.result` с идемпотентным обновлением
  статуса (`FINISHED`/`CANCELLED`).
- **Gateway — проксирование `/api/accounts/**` в Payments Service и `/api/orders/**` в Orders
  Service** с пробросом кодов ошибок.
