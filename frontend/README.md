# Payment Service Frontend

React + TypeScript + Vite фронтенд для Payment Service.

## Разработка

### Установка зависимостей
```bash
cd frontend
npm install
```

### Генерация API клиента

Сначала запустите backend, затем скачайте OpenAPI спецификацию и сгенерируйте типы:

```bash
# Из корня проекта
./scripts/download-openapi-spec.sh

# Или установите переменные окружения
API_URL=http://localhost:8080 OUTPUT_FILE=./frontend/openapi.json ./scripts/download-openapi-spec.sh

# Затем сгенерируйте API клиент
cd frontend
npm run generate-api
```

### Запуск dev сервера

```bash
npm run dev
```

Приложение будет доступно на http://localhost:3000

### Сборка для продакшена

```bash
npm run build
```

Собранные файлы будут в `frontend/dist/`

## Структура проекта

```
frontend/
├── src/
│   ├── api/              # Сгенерированный API клиент (генерируется автоматически)
│   ├── pages/            # Страницы приложения
│   │   ├── BookingPage.tsx   # Управление бронированиями
│   │   ├── PaymentPage.tsx   # Управление платежами
│   │   └── AdminPage.tsx     # Админ панель
│   ├── services/         # API сервисы
│   │   └── apiClient.ts  # Axios клиент с авторизацией
│   ├── config.ts         # Конфигурация
│   ├── App.tsx           # Главный компонент
│   └── main.tsx          # Entry point
├── openapi.json          # OpenAPI спецификация (скачивается)
└── package.json
```

## Функционал

### Страница бронирований (/)
- Создание новых бронирований
- Просмотр списка бронирований

### Страница платежей (/payments)
- Создание платежей для бронирований
- Просмотр истории платежей
- Тестовые карты:
  - Карты на `0000` - всегда отклоняются (FAILED)
  - Карты на `9999` - ожидание (PENDING)
  - Остальные - успешная оплата (SUCCESS)

### Админ панель (/admin)
- Статистика по бронированиям и платежам
- Просмотр всех бронирований
- Просмотр всех платежей
- Требуется авторизация: admin/admin123

## Авторизация

По умолчанию используется Basic Auth с учетными данными:
- Username: `admin`
- Password: `admin123`

Измените в `src/config.ts` если нужны другие данные.
