package com.qeepl.config

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.info.Contact
import io.swagger.v3.oas.models.security.SecurityScheme
import io.swagger.v3.oas.models.Components
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class OpenAPIConfig {

//    TODO
//    Убери хардкод и не

    @Bean
    fun customOpenAPI(): OpenAPI {
        return OpenAPI()
            .info(
                Info()
                    .title("Payment Service API")
                    .version("1.0.0")
                    .description("""
                        Система приема платежей с поддержкой бронирований и различных платежных провайдеров.

                        ## Доступные пользователи:
                        - **admin / admin123** (роль: ADMIN, USER)
                        - **user1 / password1** (роль: USER)
                        - **user2 / password2** (роль: USER)

//TODO почему такие тесты?
                        ## Тестирование платежей:
                        - Карты, заканчивающиеся на **0000** - всегда отклоняются (FAILED)
                        - Карты, заканчивающиеся на **9999** - статус PENDING (потребуется проверка через 5 минут)
                        - Все остальные карты - успешная оплата (SUCCESS)
                    """.trimIndent())
                    .contact(
                        Contact()
                            .name("Support Team")
                            .email("support@qeepl.com")
                    )
            )
            .components(
                Components()
                    .addSecuritySchemes(
                        "basicAuth",
                        SecurityScheme()
                            .type(SecurityScheme.Type.HTTP)
                            .scheme("basic")
                            .description("HTTP Basic Authentication")
                    )
                    .addSecuritySchemes(
                        "bearerAuth",
                        SecurityScheme()
                            .type(SecurityScheme.Type.HTTP)
                            .scheme("bearer")
                            .bearerFormat("JWT")
                            .description("JWT Bearer Token Authentication")
                    )
            )
    }
}
