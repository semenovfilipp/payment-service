# Payment Service

Система приема платежей с поддержкой бронирований, различных платежных провайдеров и административного интерфейса.

## Технологии

### Backend
- **Kotlin** 2.1.0
- **Spring Boot** 3.4.1
- **MongoDB** - база данных
- **Spring Security** - аутентификация и авторизация
- **Spring Scheduling** - фоновые задачи
- **Swagger/OpenAPI** 3 - документация API
- **Mongock** - миграции БД

### Frontend
- **React** 18
- **TypeScript**
- **Vite** - сборка
- **Ant Design** - UI компоненты
- **Axios** - HTTP клиент
- **React Router** - роутинг
- **openapi-typescript-codegen** - генерация API клиента

## Функциональность

### Основные возможности

1. **Регистрация бронирования** - создание бронирования с получением токена для оплаты
2. **Оплата бронирования** - проведение платежа по токену с использованием карты
3. **Проверка статусов** - получение текущих статусов бронирований и платежей
4. **Отмена бронирования** - отмена неоплаченных бронирований
5. **Административный интерфейс** - просмотр всех бронирований и платежей (только для администраторов)
6. **Автоматическая проверка платежей** - фоновая задача каждые 5 минут проверяет статусы PENDING платежей

### Платежные провайдеры

Система поддерживает два замоканных провайдера:

- **RussianPaymentProvider** - для России (быстрая обработка)
- **InternationalPaymentProvider** - для других стран (с задержкой ~500ms)

### Статусы

**Бронирование:**
- `NEW` - новое бронирование
- `PAID` - оплачено
- `CANCELED` - отменено

**Платеж:**
- `PENDING` - ожидает подтверждения
- `SUCCESS` - успешно
- `FAILED` - отклонено

## Требования

- Java 17+
- Maven 3.6+
- MongoDB 5.0+ (опционально через Docker)
- Node.js 20+ и npm (опционально, только для разработки фронтенда)

## Установка и запуск

### 1. Клонирование репозитория

```bash
git clone <repository-url>
cd payment-service
```

### 2. Запуск MongoDB через Docker

```bash
docker-compose up -d
```

Это запустит MongoDB на `localhost:27017` с учетными данными:
- Username: `paymentuser`
- Password: `paymentpass`
- Database: `payment_service`

### 3. Сборка проекта

```bash
mvn clean package
```

### 4. Запуск приложения

#### Вариант 1: Полная сборка с фронтендом (продакшен)

```bash
# Сборка backend + frontend
mvn clean package

# Запуск
java -jar target/payment-service-1.0-SNAPSHOT.jar
```

После запуска:
- Backend API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- Frontend: http://localhost:8080 (встроен в jar)

#### Вариант 2: Разработка (backend + frontend отдельно)

**Backend:**
```bash
mvn spring-boot:run
```

**Frontend (в отдельном терминале):**
```bash
# Установить зависимости
cd frontend
npm install

# Скачать OpenAPI спеку и сгенерировать API клиент (backend должен быть запущен)
cd ..
./scripts/generate-frontend-api.sh

# Запустить dev сервер
cd frontend
npm run dev
```

После запуска:
- Backend API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- Frontend (dev): http://localhost:3000

## API Документация

После запуска приложения Swagger UI доступен по адресу:

```
http://localhost:8080/swagger-ui.html
```

OpenAPI спецификация:

```
http://localhost:8080/v3/api-docs
```

## Аутентификация

Приложение использует HTTP Basic Authentication. Доступные пользователи:

| Логин  | Пароль    | Роли       |
|--------|-----------|------------|
| admin  | admin123  | ADMIN, USER|
| user1  | password1 | USER       |
| user2  | password2 | USER       |

### Пример запроса с аутентификацией (curl)

```bash
curl -u user1:password1 http://localhost:8080/api/bookings
```

## Примеры использования API

### 1. Создание бронирования

```bash
curl -X POST http://localhost:8080/api/bookings \
  -u user1:password1 \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user1",
    "amount": 100.0,
    "currency": "USD",
    "description": "Hotel booking",
    "country": "RU"
  }'
```

Ответ:
```json
{
  "id": "65a1b2c3d4e5f6g7h8i9j0k1",
  "token": "a1b2c3d4-e5f6-7g8h-9i0j-1k2l3m4n5o6p",
  "userId": "user1",
  "amount": 100.0,
  "currency": "USD",
  "description": "Hotel booking",
  "status": "NEW",
  "createdAt": "2025-12-29T19:00:00"
}
```

### 2. Оплата бронирования

```bash
curl -X POST "http://localhost:8080/api/payments?country=RU" \
  -u user1:password1 \
  -H "Content-Type: application/json" \
  -d '{
    "token": "a1b2c3d4-e5f6-7g8h-9i0j-1k2l3m4n5o6p",
    "cardNumber": "1234567890123456",
    "cardHolder": "John Doe",
    "cvv": "123",
    "expiryDate": "12/25"
  }'
```

### 3. Проверка статуса бронирования

```bash
curl -X GET http://localhost:8080/api/bookings/status/{token} \
  -u user1:password1
```

### 4. Получение всех бронирований (Admin)

```bash
curl -X GET http://localhost:8080/api/admin/bookings \
  -u admin:admin123
```

## Тестирование платежей

Для тестирования различных сценариев используйте карты с определенными окончаниями:

- **Карты, заканчивающиеся на `0000`** - платеж всегда отклоняется (FAILED)
  - Пример: `1234567890120000`

- **Карты, заканчивающиеся на `9999`** - платеж переходит в статус PENDING
  - Пример: `1234567890129999`
  - Статус будет обновлен через 5 минут фоновой задачей

- **Все остальные карты** - успешная оплата (SUCCESS)
  - Пример: `1234567890123456`

## Конфигурация

Основные настройки находятся в `src/main/resources/application.yml`:

```yaml
spring:
  data:
    mongodb:
      host: localhost
      port: 27017
      database: payment_service
      username: paymentuser
      password: paymentpass

server:
  port: 8080

payment:
  scheduler:
    fixed-delay: 300000  # 5 минут
```

## Скрипты

### `scripts/download-openapi-spec.sh`
Скачивает OpenAPI спецификацию из запущенного приложения.

```bash
./scripts/download-openapi-spec.sh

# Или с параметрами
API_URL=http://localhost:8080 OUTPUT_FILE=./frontend/openapi.json ./scripts/download-openapi-spec.sh
```

### `scripts/generate-frontend-api.sh`
Скачивает спеку и генерирует TypeScript клиент для фронтенда.

```bash
./scripts/generate-frontend-api.sh
```

## Структура проекта

```
payment-service/
├── src/main/kotlin/com/qeepl/
│   ├── PaymentServiceApplication.kt    # Главный класс приложения
│   ├── config/                          # Конфигурация
│   │   ├── OpenAPIConfig.kt            # Настройка Swagger
│   │   ├── SecurityConfig.kt           # Настройка безопасности
│   │   └── MongockConfig.kt            # Настройка Mongock
│   ├── controller/                      # REST контроллеры
│   │   ├── AdminController.kt          # Административное API
│   │   ├── BookingController.kt        # API бронирований
│   │   └── PaymentController.kt        # API платежей
│   ├── dto/                            # Data Transfer Objects
│   ├── migration/                      # Mongock миграции
│   ├── model/                          # Модели данных (MongoDB документы)
│   │   ├── Booking.kt
│   │   ├── Payment.kt
│   │   └── *Status.kt
│   ├── repository/                     # MongoDB репозитории
│   └── service/                        # Бизнес-логика
│       ├── BookingService.kt
│       ├── PaymentService.kt
│       ├── PaymentStatusCheckScheduler.kt
│       └── provider/                   # Платежные провайдеры
│           ├── PaymentProvider.kt
│           ├── RussianPaymentProvider.kt
│           ├── InternationalPaymentProvider.kt
│           └── PaymentProviderFactory.kt
├── frontend/                            # React фронтенд
│   ├── src/
│   │   ├── api/                        # Сгенерированный API клиент
│   │   ├── pages/                      # Страницы приложения
│   │   │   ├── BookingPage.tsx         # Управление бронированиями
│   │   │   ├── PaymentPage.tsx         # Управление платежами
│   │   │   └── AdminPage.tsx           # Админ панель
│   │   ├── services/                   # API сервисы
│   │   │   └── apiClient.ts            # Axios клиент
│   │   ├── App.tsx                     # Главный компонент
│   │   ├── main.tsx                    # Entry point
│   │   └── config.ts                   # Конфигурация
│   ├── package.json
│   ├── vite.config.ts
│   └── README.md
├── scripts/                             # Утилитные скрипты
│   ├── download-openapi-spec.sh
│   └── generate-frontend-api.sh
├── pom.xml
└── README.md
```

## Frontend

Фронтенд построен на React + TypeScript с использованием Ant Design для UI компонентов.

### Страницы

1. **Бронирования (/)** - создание и просмотр бронирований
2. **Платежи (/payments)** - создание платежей и просмотр истории
3. **Админ панель (/admin)** - статистика и управление (требует роль ADMIN)

### Разработка фронтенда

См. [frontend/README.md](frontend/README.md) для подробностей.

### Генерация API клиента

API клиент для фронтенда генерируется автоматически из OpenAPI спецификации:

```bash
# Backend должен быть запущен
./scripts/generate-frontend-api.sh
```

Это создаст TypeScript типы и функции для всех API endpoints в `frontend/src/api/`

## Безопасность

- Номера карт маскируются перед сохранением (хранятся только последние 4 цифры)
- Все API требуют аутентификации
- Административные эндпоинты доступны только пользователям с ролью ADMIN
- Пользователи могут работать только со своими бронированиями

## Логирование

Приложение логирует все важные операции:
- Создание бронирований
- Обработка платежей
- Проверка статусов
- Ошибки и исключения

Уровень логирования для пакета `com.qeepl`: DEBUG

## Troubleshooting

### MongoDB connection failed

Убедитесь, что MongoDB запущена:
```bash
docker ps
```

Если контейнер не запущен:
```bash
docker-compose up -d
```

### Port 8080 is already in use

Измените порт в `application.yml` или остановите процесс, использующий порт 8080.

## Лицензия

MIT License
