package com.qeepl.controller

import com.qeepl.dto.PaymentRequest
import com.qeepl.dto.PaymentResponseDto
import com.qeepl.service.PaymentService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*
@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payments", description = "API для работы с платежами")
class PaymentController(
    private val paymentService: PaymentService
) {

    @PostMapping
    @Operation(
        summary = "Провести оплату",
        description = "Обрабатывает платеж по токену бронирования с использованием данных карты",
        security = [SecurityRequirement(name = "basicAuth"), SecurityRequirement(name = "bearerAuth")]
    )
    fun processPayment(
        @Valid @RequestBody request: PaymentRequest,
        @Parameter(description = "Страна для выбора платежного провайдера (RU или другие)")
        @RequestParam(defaultValue = "US") country: String,
        authentication: Authentication
    ): ResponseEntity<PaymentResponseDto> {
        val response = paymentService.processPayment(request, country)
        return ResponseEntity(response, HttpStatus.CREATED)
    }
}
