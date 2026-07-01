# OTP Protection Service

Backend-сервис для защиты операций с помощью одноразовых кодов подтверждения (OTP). Поддерживает отправку кодов по Email, SMS, Telegram и в файл.

## Технологии

- **Java 17**, **Spring Boot 3**, **Spring Security 6**
- **PostgreSQL 17** — хранение данных
- **Liquibase** — миграции схемы БД
- **JDBC (JdbcTemplate)** — взаимодействие с БД
- **JWT** — аутентификация и авторизация
- **Mailhog** — эмулятор SMTP
- **SMPPsim** (`eagafonov/smppsim`) — эмулятор SMS-шлюза
- **Telegram Bot API** — отправка через бота
- **Docker / Docker Compose** — запуск окружения

## Архитектура

```
controller/   — HTTP-обработчики (Spring MVC)
service/      — бизнес-логика
dao/          — запросы к БД через JdbcTemplate
entity/       — JPA-сущности
notification/ — каналы доставки OTP
security/     — JWT-фильтр, Spring Security
scheduler/    — планировщик истечения кодов
```

### Таблицы БД

| Таблица      | Описание                                              |
|--------------|-------------------------------------------------------|
| `users`      | Логин, хэш пароля, роль, email, телефон, telegram id  |
| `otp_config` | Длина кода и TTL (всегда одна запись)                 |
| `otp_codes`  | OTP-коды со статусами ACTIVE / EXPIRED / USED         |

## Быстрый старт

### Требования

- Docker и Docker Compose

### Настройка

Скопируй `.env.example` в `.env` и заполни:

```env
DB_USERNAME=postgres
DB_PASSWORD=postgres
JWT_SECRET=bXktc3VwZXItc2VjcmV0LWtleS10aGF0LWlzLWF0LWxlYXN0LTI1Ni1iaXRzLWxvbmchIQ==
JWT_EXPIRATION_MS=3600000
TELEGRAM_BOT_TOKEN=your_bot_token_here
```

### Запуск

```bash
docker-compose up --build
```

После старта доступны:

| Сервис        | Адрес                     |
|---------------|---------------------------|
| Приложение    | http://localhost:8080     |
| Mailhog UI    | http://localhost:8025     |
| SMPPsim UI    | http://localhost:8884     |
| PostgreSQL    | localhost:5432            |

Схема БД применяется автоматически через Liquibase при первом запуске.

---

## API

### Аутентификация

#### Регистрация

```
POST /api/auth/register
```

```json
{
  "login": "user1",
  "password": "secret",
  "role": "USER",
  "email": "user1@example.com",
  "phone": "79001234567",
  "telegramChatId": "123456789"
}
```

> Роль `ADMIN` может быть только одна. Попытка зарегистрировать второго администратора вернёт `409 Conflict`.

#### Вход

```
POST /api/auth/login
```

```json
{
  "login": "user1",
  "password": "secret"
}
```

Ответ:

```json
{
  "token": "eyJhbGci..."
}
```

Токен передаётся в заголовке всех последующих запросов:

```
Authorization: Bearer <token>
```

---

### API администратора

Доступно только для роли `ADMIN`.

#### Получить список пользователей

```
GET /api/admin/users
```

Возвращает всех пользователей с ролью `USER`.

#### Удалить пользователя

```
DELETE /api/admin/users/{id}
```

Удаляет пользователя и все его OTP-коды.

#### Изменить конфигурацию OTP

```
PUT /api/admin/otp-config
```

```json
{
  "codeLength": 6,
  "ttlSeconds": 300
}
```

---

### API пользователя

Доступно только для роли `USER`.

#### Сгенерировать и отправить OTP-код

```
POST /api/otp/generate
```

```json
{
  "operationId": "payment-001",
  "channel": "EMAIL",
  "destination": "user1@example.com"
}
```

Поле `channel`: `EMAIL`, `SMS`, `TELEGRAM`, `FILE`.  
Поле `destination`: адрес email / номер телефона / Telegram chat_id. Для `FILE` не требуется.

#### Валидировать OTP-код

```
POST /api/otp/validate
```

```json
{
  "operationId": "payment-001",
  "code": "483920"
}
```

Ответ: `200 OTP is valid` или `400 OTP is invalid or expired`.

---

## Тестирование

### Email → Mailhog

Отправь запрос с `"channel": "EMAIL"`. Письмо появится в веб-интерфейсе: [http://localhost:8025](http://localhost:8025)

### SMS → SMPPsim

Отправь запрос с `"channel": "SMS"`. SMS появится в интерфейсе: [http://localhost:8884](http://localhost:8884)

### Telegram

1. Создай бота через [@BotFather](https://t.me/BotFather), получи токен.
2. Напиши боту любое сообщение.
3. Получи `chat_id`:
   ```
   GET https://api.telegram.org/bot<TOKEN>/getUpdates
   ```
4. Укажи токен в `.env`, `chat_id` — в поле `destination` запроса.

### File

Код сохраняется в `otp_codes.txt` в корне проекта. Посмотреть внутри контейнера:

```bash
docker exec otp_app cat otp_codes.txt
```

### Просмотр БД

```bash
docker exec otp_postgres psql -U postgres -d otp_db -c \
  "SELECT id, operation_id, status, expires_at FROM otp_codes;"
```

---

## Конфигурация

Все параметры задаются через `.env` или переменные окружения:

| Переменная          | Описание                        | Значение по умолчанию     |
|---------------------|---------------------------------|---------------------------|
| `DB_URL`            | JDBC URL базы данных            | `jdbc:postgresql://...`   |
| `DB_USERNAME`       | Пользователь БД                 | `postgres`                |
| `DB_PASSWORD`       | Пароль БД                       | `postgres`                |
| `JWT_SECRET`        | Base64-ключ для подписи токенов | —                         |
| `JWT_EXPIRATION_MS` | Время жизни токена (мс)         | `3600000` (1 час)         |
| `SMTP_HOST`         | SMTP-сервер                     | `localhost`               |
| `SMTP_PORT`         | SMTP-порт                       | `1025`                    |
| `SMPP_HOST`         | Хост SMPP-сервера               | `localhost`               |
| `SMPP_PORT`         | Порт SMPP-сервера               | `2775`                    |
| `TELEGRAM_BOT_TOKEN`| Токен Telegram-бота             | —                         |
