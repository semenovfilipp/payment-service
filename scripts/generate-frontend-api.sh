#!/bin/bash

# Комбинированный скрипт: скачивание спеки + генерация TypeScript клиента

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"
FRONTEND_DIR="$PROJECT_ROOT/frontend"

API_URL="${API_URL:-http://localhost:8080}"
OUTPUT_FILE="$FRONTEND_DIR/openapi.json"

echo "=== Генерация API клиента для фронтенда ==="
echo

# Шаг 1: Скачивание OpenAPI спецификации
echo "[1/3] Скачивание OpenAPI спецификации с $API_URL/v3/api-docs..."

mkdir -p "$FRONTEND_DIR"

if ! curl -f -s -o "$OUTPUT_FILE" "$API_URL/v3/api-docs"; then
    echo "Ошибка: не удалось скачать спецификацию. Убедитесь, что приложение запущено на $API_URL"
    exit 1
fi

echo "✓ Спецификация успешно сохранена в $OUTPUT_FILE"
echo

# Шаг 2: Проверка наличия node_modules
echo "[2/3] Проверка зависимостей..."

if [ ! -d "$FRONTEND_DIR/node_modules" ]; then
    echo "node_modules не найден. Устанавливаем зависимости..."
    cd "$FRONTEND_DIR"
    npm install
    echo "✓ Зависимости установлены"
else
    echo "✓ Зависимости уже установлены"
fi
echo

# Шаг 3: Генерация TypeScript клиента
echo "[3/3] Генерация TypeScript клиента..."

cd "$FRONTEND_DIR"
npm run generate-api

echo
echo "✓ API клиент успешно сгенерирован в $FRONTEND_DIR/src/api/"
echo
echo "=== Готово! ==="
echo "Теперь можно запустить фронтенд: cd frontend && npm run dev"
