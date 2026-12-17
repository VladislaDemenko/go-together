# Демонстрационные сценарии

Демонстрация выполнена через **Postman Collection Runner** с использованием коллекции `Go-together Lab 4` (`postman/go-together.postman_collection.json`). Все запросы идут через API Gateway: `{{baseUrl}} = http://localhost:8080`.

Запуск: правый клик по коллекции → **Run collection** → Iterations `1`, Delay `100 ms`.

---

## 01 Happy Path

### 1. Create creator profile

- **Метод и URL:** `PUT {{baseUrl}}/api/v1/profiles/me`
- **Заголовки:**
   - `X-User-Id: {{creatorId}}` (`11111111-1111-1111-1111-111111111111`)
   - `Idempotency-Key: {{$guid}}`
   - `Content-Type: application/json`
- **Тело запроса:**
  {"university":"MGTU","faculty":"IU"}
- **Что происходит:** Gateway маршрутизирует запрос в `profile-service`. Сервис создаёт или обновляет профиль студента с `id = X-User-Id` в `profile_db`.
- **Ожидаемый ответ:** `200 OK`, JSON профиля (`id`, `fullName`, `university`, `faculty`, `rating`, `isVerified`).
- **Проверка Postman:** `PASS Status 200`.

### 2. Create trip

- **Метод и URL:** `POST {{baseUrl}}/api/v1/trips`
- **Заголовки:**
   - `X-User-Id: {{creatorId}}`
   - `Idempotency-Key: {{$guid}}`
   - `Content-Type: application/json`
- **Тело запроса:**
  {"fromLocation":"A","toLocation":"B","departureAt":"2026-12-20T08:30:00Z","totalSeats":3,"comment":"test"}
- **Что происходит:** `trip-service` сохраняет поездку в `trip_db` со статусом `ACTIVE` и `availableSeats = totalSeats (3)`, затем кладёт объект в Redis по ключу `trip:{id}`.
- **Ожидаемый ответ:** `201 Created`, JSON поездки с `id`, `availableSeats = 3`, `status = ACTIVE`.
- **Проверка Postman:** `PASS Status 201`; скрипт сохраняет `json.id` в переменную `{{tripId}}`.

### 3. Create passenger profile

- **Метод и URL:** `PUT {{baseUrl}}/api/v1/profiles/me`
- **Заголовки:**
   - `X-User-Id: {{passenger1Id}}` (`22222222-2222-2222-2222-222222222222`)
   - `Idempotency-Key: {{$guid}}`
   - `Content-Type: application/json`
- **Тело запроса:**
  {"university":"MGTU","faculty":"IU"}
- **Что происходит:** в `profile-service` создаётся/обновляется профиль пассажира с `id = passenger1Id`. Это нужно, чтобы `request-service` на следующем шаге мог проверить профиль по внутреннему API.
- **Ожидаемый ответ:** `200 OK`, JSON профиля.
- **Проверка Postman:** `PASS Status 200`.

### 4. Create request

- **Метод и URL:** `POST {{baseUrl}}/api/v1/requests`
- **Заголовки:**
   - `X-User-Id: {{passenger1Id}}`
   - `Idempotency-Key: {{$guid}}`
   - `Content-Type: application/json`
- **Тело запроса:**
  {"tripId":"{{tripId}}","comment":"Хочу поехать"}
- **Что происходит (сага):**
   1. `request-service` синхронно вызывает `GET http://profile-service:8081/internal/v1/profiles/{{passenger1Id}}` — проверка существования профиля.
   2. `request-service` синхронно вызывает `POST http://trip-service:8082/internal/v1/trips/{{tripId}}/reserve` — резервирование места (`availableSeats` уменьшается с 3 до 2).
   3. `request-service` сохраняет заявку в `request_db` со статусом `PENDING`.
   4. `request-service` публикует событие `JoinRequestCreated` в RabbitMQ (exchange `request.events`, routing key `request.created`).
- **Ожидаемый ответ:** `201 Created`, JSON заявки с `status = PENDING`.
- **Проверка Postman:** `PASS Status 201`, `PASS Status PENDING`; скрипт сохраняет `json.id` в `{{requestId}}`.

### 5. Approve request

- **Метод и URL:** `PATCH {{baseUrl}}/api/v1/requests/{{requestId}}/status`
- **Заголовки:**
   - `X-User-Id: {{creatorId}}`
   - `Idempotency-Key: {{$guid}}`
   - `Content-Type: application/json`
- **Тело запроса:**
  {"status":"APPROVED"}
- **Что происходит:** `request-service` обновляет статус заявки на `APPROVED` и публикует событие `JoinRequestApproved` в RabbitMQ (routing key `request.approved`). `notification-service` потребляет событие и пишет запись в `NotificationLog`.
- **Ожидаемый ответ:** `200 OK`, JSON заявки с `status = APPROVED`.
- **Проверка Postman:** `PASS Status 200`, `PASS Status APPROVED`.

---

## 02 Failure Path

### 1. Create trip with 1 seat

- **Метод и URL:** `POST {{baseUrl}}/api/v1/trips`
- **Заголовки:**
   - `X-User-Id: {{creatorId}}`
   - `Idempotency-Key: {{$guid}}`
   - `Content-Type: application/json`
- **Тело запроса:**
  {"fromLocation":"A","toLocation":"B","departureAt":"2026-12-21T08:30:00Z","totalSeats":1}
- **Что происходит:** создаётся поездка ровно с одним местом (`availableSeats = 1`), чтобы следующий шаг мог занять его, а третий — получить отказ.
- **Ожидаемый ответ:** `201 Created`, `availableSeats = 1`.
- **Проверка Postman:** `PASS Status 201`; скрипт сохраняет `json.id` в `{{trip2Id}}`.

### 2. First request

- **Метод и URL:** `POST {{baseUrl}}/api/v1/requests`
- **Заголовки:**
   - `X-User-Id: {{passenger1Id}}`
   - `Idempotency-Key: {{$guid}}`
   - `Content-Type: application/json`
- **Тело запроса:**
  {"tripId":"{{trip2Id}}","comment":"Первый"}
- **Что происходит:** `request-service` резервирует единственное место в `trip-service` (`availableSeats` становится `0`), сохраняет заявку `PENDING`, публикует `JoinRequestCreated`.
- **Ожидаемый ответ:** `201 Created`, `status = PENDING`.
- **Проверка Postman:** `PASS Status 201`; скрипт сохраняет `json.id` в `{{request1Id}}`.

### 3. Second request (expected 409)

- **Метод и URL:** `POST {{baseUrl}}/api/v1/requests`
- **Заголовки:**
   - `X-User-Id: {{passenger2Id}}` (`33333333-3333-3333-3333-333333333333`)
   - `Idempotency-Key: {{$guid}}`
   - `Content-Type: application/json`
- **Тело запроса:**
  {"tripId":"{{trip2Id}}","comment":"Второй"}
- **Что происходит (сбой + компенсация):**
   1. `request-service` вызывает `POST /internal/v1/trips/{{trip2Id}}/reserve`.
   2. `trip-service` возвращает `409 Conflict` (`No seats available`).
   3. `request-service` ловит `HttpClientErrorException.Conflict`, **не сохраняет** заявку, публикует `JoinRequestRejected` с `reason = "TRIP_UNAVAILABLE"` и возвращает клиенту `409 ProblemDetail`.
- **Ожидаемый ответ:** `409 Conflict`, тело `ProblemDetail`:
  {"type":"https://go-together/errors/request-conflict","title":"Request Conflict","status":409,"detail":"Trip unavailable: no seats or cancelled"}
- **Проверка Postman:** `PASS Status 409`, `PASS Title Request Conflict`.

### 4. Reject first request (compensation)

- **Метод и URL:** `PATCH {{baseUrl}}/api/v1/requests/{{request1Id}}/status`
- **Заголовки:**
   - `X-User-Id: {{creatorId}}`
   - `Idempotency-Key: {{$guid}}`
   - `Content-Type: application/json`
- **Тело запроса:**
  {"status":"REJECTED"}
- **Что происходит (компенсирующее действие):**
   1. `request-service` обновляет статус заявки на `REJECTED`.
   2. Синхронно вызывает `POST http://trip-service:8082/internal/v1/trips/{{trip2Id}}/release` — место возвращается (`availableSeats` снова `1`).
   3. Публикует `JoinRequestRejected` с `reason = "CREATOR_REJECTED"`.
   4. `notification-service` потребляет событие и пишет в `NotificationLog`.
- **Ожидаемый ответ:** `200 OK`, `status = REJECTED`.
- **Проверка Postman:** `PASS Status 200`, `PASS Status REJECTED`.

---

## Что реально, что замокано

- **Реально:** PostgreSQL (4 БД), Redis, RabbitMQ, `gateway-service`, `profile-service`, `trip-service`, `request-service`, `notification-service`, синхронные REST-вызовы (`request → profile`, `request → trip` reserve/release), асинхронные события (`JoinRequestCreated`, `JoinRequestApproved`, `JoinRequestRejected`).
- **Замокано:** отправка Email/Telegram в `notification-service` — вместо реальной доставки пишется `NotificationLog` в БД и строка в лог контейнера.