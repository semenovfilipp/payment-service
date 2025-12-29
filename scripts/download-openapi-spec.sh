#!/bin/bash

# Скрипт для скачивания OpenAPI спецификации из запущенного приложения

API_URL="${API_URL:-http://localhost:8080}"
OUTPUT_FILE="${OUTPUT_FILE:-./frontend/openapi.json}"

echo "Скачивание OpenAPI спецификации с $API_URL/v3/api-docs..."

# Создаем директорию для спеки, если её нет
mkdir -p "$(dirname "$OUTPUT_FILE")"

# Скачиваем спецификацию
curl -f -s -o "$OUTPUT_FILE" "$API_URL/v3/api-docs" || {
    echo "Ошибка: не удалось скачать спецификацию. Убедитесь, что приложение запущено на $API_URL"
    exit 1
}

echo "Спецификация успешно сохранена в $OUTPUT_FILE"

# Проверяем, что файл содержит валидный JSON
if command -v jq &> /dev/null; then
    if jq empty "$OUTPUT_FILE" 2>/dev/null; then
        echo "Спецификация валидна"
    else
        echo "Предупреждение: спецификация может содержать ошибки JSON"
    fi
fi
