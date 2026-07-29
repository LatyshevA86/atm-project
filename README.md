# Atm-project
## Otus "Java Developer. Professional" 2025-12 Graduation Project

Микросервисный прототип банкомата.

## Архитектура

```mermaid
flowchart LR
    Browser -->|Form Login / UI| AtmService
    AtmService -->|POST /api/auth/token| AuthService
    AtmService -->|Bearer JWT| RoutingService
    RoutingService -->|X-Internal-Token| BankService
    AtmService -->|outbox| Kafka
    Kafka -->|inbox| BankService
    AtmService --> AtmDB[(atm)]
    AuthService --> AuthDB[(auth)]
    BankService --> BankDB[(bank)]
```

Порядок операции снятия/внесения: **HTTP** (debit/credit, статус `PENDING_CONFIRMATION`) → **касса ATM** → **Kafka-событие** (подтверждение или ошибка) → финализация в bank (`COMPLETED` / `ERROR`).

## Модули

- `atm-core` — доменная логика банкомата
- `common` — общие DTO
- `common-security` — JWT, AuthenticatedUser
- `atm-service`, `auth-service`, `routing-service`, `bank-service` — Spring Boot микросервисы

| Сервис | Порт | Описание |
|--------|------|----------|
| **atm-service** | 8080 | Thymeleaf UI, касса банкомата |
| **auth-service** | 8081 | Авторизация (JWT, Form Login для UI) |
| **routing-service** | 8082 | JWT-аутентификация, маршрутизация в bank |
| **bank-service** | 8083 | Счета, списание/зачисление (защищён internal token) |

PostgreSQL (`atm_ms_db`, порт **5430**) с тремя схемами: `auth`, `bank`, `atm`.  
REST retries with idempotency key  
Kafka KRaft (apache/kafka, порт **9092**) с топиками подтверждения и ошибок транзакций.

Финализация операций (после успеха/сбоя кассы): **atm-service** пишет событие в `atm.outbox` и публикует в Kafka; **bank-service** принимает событие в `bank.inbox` (dedup) и обрабатывает по расписанию (`InboxProcessor`).

## Запуск

### 1. Инфраструктура (Postgres + Kafka)

```bash
docker compose up -d
```

### 2. Сервисы (в отдельных терминалах)

```bash
./gradlew :bank-service:bootRun
./gradlew :auth-service:bootRun
./gradlew :routing-service:bootRun
./gradlew :atm-service:bootRun
```

### 3. Использование

1. Откройте http://localhost:8080
2. Войдите: `user` / `password` (создаётся при старте auth-service)
3. Снимайте и вносите наличные через UI

Регистрация новых пользователей: http://localhost:8081/register

## Swagger / OpenAPI

Интерактивная документация REST API (springdoc-openapi). **atm-service** Swagger не предоставляет — только Thymeleaf UI.

| Сервис | Swagger UI | OpenAPI JSON |
|--------|------------|--------------|
| auth-service | http://localhost:8081/swagger-ui/index.html | http://localhost:8081/v3/api-docs |
| routing-service | http://localhost:8082/swagger-ui/index.html | http://localhost:8082/v3/api-docs |
| bank-service | http://localhost:8083/swagger-ui/index.html | http://localhost:8083/v3/api-docs |

### Как попробовать API через Swagger

1. Получите JWT в auth-service: `POST /api/auth/token` (через Swagger UI на :8081 или curl выше).
2. В routing-service (:8082) нажмите **Authorize** и введите `Bearer <accessToken>`.
3. Для bank-service (:8083) нажмите **Authorize** и укажите заголовок `X-Internal-Token` = `dev-internal-token` (значение по умолчанию).


### TODO
1. Pessimistic locks
2. Metrics
3. Перевести суммы на BigDecimal
