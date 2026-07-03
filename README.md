# Bank Cards REST API

Backend-сервис для управления банковскими картами. Реализованы JWT-аутентификация, роли `ADMIN` и `USER`, CRUD для карт, управление пользователями, просмотр своих карт с фильтрацией/пагинацией, запрос блокировки, баланс и переводы между своими активными картами.

## Технологии

- Java 17, Spring Boot 3
- Spring Web, Spring Security, Spring Data JPA
- PostgreSQL, Liquibase
- JWT, BCrypt
- Swagger UI / OpenAPI
- Docker Compose

## Быстрый запуск

```bash
docker compose up --build
```

Приложение будет доступно на `http://localhost:8080`.

Swagger UI: `http://localhost:8080/swagger-ui.html`

OpenAPI-файл: `docs/openapi.yaml`

## Локальный запуск без Docker

1. Запустите PostgreSQL и создайте базу `bankcards`.
2. Задайте переменные окружения при необходимости:

```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/bankcards
SPRING_DATASOURCE_USERNAME=bankcards
SPRING_DATASOURCE_PASSWORD=bankcards
APP_JWT_SECRET=change-me-change-me-change-me-change-me-change-me-change-me
APP_CARD_ENCRYPTION_SECRET=change-me-card-encryption-secret-32b
```

3. Запустите приложение:

```bash
mvn spring-boot:run
```

Liquibase применит миграции автоматически.

## Стартовые пользователи

При первом запуске создаются пользователи:

| Логин | Пароль | Роль |
| --- | --- | --- |
| `admin` | `admin123` | `ADMIN` |
| `user` | `user123` | `USER` |

## JWT

Получить токен:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"username\":\"admin\",\"password\":\"admin123\"}"
```

Передавайте токен в заголовке:

```text
Authorization: Bearer <token>
```

## Основные эндпоинты

- `POST /api/auth/login` - вход
- `GET /api/admin/users` - список пользователей
- `POST /api/admin/users` - создание пользователя
- `PUT /api/admin/users/{id}` - обновление роли/статуса пользователя
- `DELETE /api/admin/users/{id}` - удаление пользователя
- `GET /api/admin/cards` - все карты, фильтры `status`, `search`, `page`, `size`
- `POST /api/admin/cards` - создание карты
- `PATCH /api/admin/cards/{id}/status` - блокировка/активация/перевод в `EXPIRED`
- `DELETE /api/admin/cards/{id}` - удаление карты
- `GET /api/cards/my` - свои карты, фильтры `status`, `search`, `page`, `size`
- `PATCH /api/cards/{id}/block-request` - запрос блокировки своей карты
- `GET /api/cards/{id}/balance` - баланс своей карты
- `POST /api/cards/transfers` - перевод между своими картами

## Безопасность карт

Полный номер карты нормализуется и хранится в базе в AES-GCM зашифрованном виде. В ответах API возвращается только маска вида `**** **** **** 1234`; для поиска хранится отдельное поле `last4`.

## Тесты

```bash
mvn test
```
