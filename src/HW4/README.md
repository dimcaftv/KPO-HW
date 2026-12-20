# Отчет

## Сервисы

- `gateway`: перенаправялет запросы к `orders`, `payments`
- `orders`: обработка заказов
- `payments`: хранение баланса, обработка транзакций
- `kafka`: топики `order.payment.request`, `order.payment.result`
- `orders-db`: таблицы `orders`, `outbox`
- `payments-db`: таблицы `accounts`, `inbox`, `outbox`

## Схема API

| Метод  | Путь                                    | Тело                                |
|--------|-----------------------------------------|-------------------------------------|
| `POST` | `/api/accounts`                         | `{"userId"}`                        |
| `POST` | `/api/accounts/{userId}/top-up`         | `{"amount"}`                        |
| `GET`  | `/api/accounts/{userId}`                | -                                   |
| `POST` | `/api/orders`                           | `{"userId","amount","description"}` |
| `GET`  | `/api/orders?userId={userId}`           | -                                   |
| `GET`  | `/api/orders/{orderId}?userId={userId}` | -                                   |

Доступна через Swagger: http://localhost:8080/swagger-ui/index.html

## Сценарий создания заказа

1. `POST /api/orders` → Orders Service в одной транзакции создаёт заказ и запись в таблицу `outbox`
2. Релей Orders Service асинхронно вычитывает неотправленные записи и отправляет их в kafka
3. Payments Service читает задачу и сохраняет её в таблицу `inbox`
4. Payments Service выполняет задачу и пишет результат в свой `outbox`
5. Релей Payments Service отправляет результат обратно через kafka
6. Orders Service читает результат и обновляет статус заказа

## Отказоустойчивость

- **At-least-once** — гарантируется Kafka
- **Effectively exactly-once** — идемпотентная обработка по ключу `orderId`
- **Transactional Outbox (Orders)** — запись заказа и задачи на оплату атомарны
- **Transactional Inbox\Outbox (Payments)** — получение задачи, её обработка и запись ответного события через транзакции
- **Корректность баланса** — атомарное условное списание (
  `UPDATE ... SET balance = balance - ? WHERE user_id = ? AND balance >= ?`)

## Запуск

Unit-тесты: `..\..\gradlew.bat :src:HW4:common:test :src:HW4:orders:test :src:HW4:payments:test :src:HW4:gateway:test`
Docker compose: `docker compose up --build`

## Роль ИИ

- Написание тестов
- Настройка docker
- Конфигурация Spring приложения и подключение kafka
- Настройка миграций бд
- Доработка SQL запросов
- Проведение дополнительного тестирования и обработка ошибок 