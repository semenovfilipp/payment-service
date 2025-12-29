# CORS Configuration Fix

## Проблема
Фронтенд на `http://localhost:3001` не мог отправлять запросы к API из-за ошибок CORS:
- Preflight OPTIONS запросы блокировались Spring Security
- Отсутствовала CORS конфигурация

## Решение

### 1. Добавлена CORS конфигурация в SecurityConfig.kt

```kotlin
@Bean
fun corsConfigurationSource(): CorsConfigurationSource {
    val configuration = CorsConfiguration()
    configuration.allowedOrigins = listOf("http://localhost:3000", "http://localhost:3001")
    configuration.allowedMethods = listOf("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
    configuration.allowedHeaders = listOf("*")
    configuration.allowCredentials = true
    configuration.exposedHeaders = listOf("Authorization")
    configuration.maxAge = 3600L

    val source = UrlBasedCorsConfigurationSource()
    source.registerCorsConfiguration("/**", configuration)
    return source
}
```

### 2. Включена CORS в цепочку фильтров Security

```kotlin
http
    .cors { it.configurationSource(corsConfigurationSource()) }
    .csrf { it.disable() }
```

### 3. Разрешены OPTIONS запросы без авторизации

```kotlin
.authorizeHttpRequests { auth ->
    auth
        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
        // остальные правила...
}
```

**Важно:** OPTIONS должен быть первым в списке requestMatchers!

## Результат

Теперь фронтенд может успешно:
- Отправлять preflight OPTIONS запросы
- Получать CORS заголовки в ответах
- Использовать credentials (Basic Auth)
- Работать с любыми HTTP методами

## Проверка

```bash
curl -X OPTIONS "http://localhost:8080/api/bookings" \
  -H "Origin: http://localhost:3001" \
  -H "Access-Control-Request-Method: POST" \
  -i
```

Должны быть заголовки:
- `Access-Control-Allow-Origin: http://localhost:3001`
- `Access-Control-Allow-Methods: GET,POST,PUT,DELETE,OPTIONS,PATCH`
- `Access-Control-Allow-Credentials: true`
