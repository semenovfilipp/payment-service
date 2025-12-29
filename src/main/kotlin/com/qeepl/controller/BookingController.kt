package com.qeepl.controller

import com.qeepl.dto.BookingRequestDto
import com.qeepl.dto.BookingResponseDto
import com.qeepl.dto.BookingStatusResponse
import com.qeepl.service.BookingService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/bookings")
@Tag(name = "Bookings", description = "API для работы с бронированиями")
class BookingController(
    private val bookingService: BookingService
) {

    @PostMapping
    @Operation(
        summary = "Создать бронирование",
        description = "Создает новое бронирование и возвращает токен для оплаты",
        security = [SecurityRequirement(name = "basicAuth"), SecurityRequirement(name = "bearerAuth")]
    )
    fun createBooking(
        @Valid @RequestBody request: BookingRequestDto,
        authentication: Authentication
    ): ResponseEntity<BookingResponseDto> {
        val response = bookingService.createBooking(request)
        return ResponseEntity(response, HttpStatus.CREATED)
    }

    @GetMapping("/status/{token}")
    @Operation(
        summary = "Проверить статус бронирования",
        description = "Возвращает текущий статус бронирования и связанного платежа",
        security = [SecurityRequirement(name = "basicAuth"), SecurityRequirement(name = "bearerAuth")]
    )
    fun getBookingStatus(
        @PathVariable token: String,
        authentication: Authentication
    ): ResponseEntity<BookingStatusResponse> {
        val userId = getUserId(authentication)
        val response = bookingService.getBookingStatus(token, userId)
        return ResponseEntity.ok(response)
    }

    @DeleteMapping("/{token}")
    @Operation(
        summary = "Отменить бронирование",
        description = "Отменяет неоплаченное бронирование",
        security = [SecurityRequirement(name = "basicAuth"), SecurityRequirement(name = "bearerAuth")]
    )
    fun cancelBooking(
        @PathVariable token: String,
        authentication: Authentication
    ): ResponseEntity<BookingResponseDto> {
        val userId = getUserId(authentication)
        val response = bookingService.cancelBooking(token, userId)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/my")
    @Operation(
        summary = "Получить свои бронирования",
        description = "Возвращает все бронирования текущего пользователя",
        security = [SecurityRequirement(name = "basicAuth"), SecurityRequirement(name = "bearerAuth")]
    )
    fun getMyBookings(authentication: Authentication): ResponseEntity<List<BookingResponseDto>> {
        val userId = getUserId(authentication)
        val bookings = bookingService.getBookingsByUserId(userId)
        return ResponseEntity.ok(bookings)
    }

    private fun getUserId(authentication: Authentication): String {
        return authentication.name
    }
}
