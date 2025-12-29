package com.qeepl.controller

import com.qeepl.dto.BookingResponseDto
import com.qeepl.dto.PaymentResponseDto
import com.qeepl.dto.toDto
import com.qeepl.dto.toDtoOrNull
import com.qeepl.repository.BookingRepository
import com.qeepl.repository.PaymentRepository
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Admin", description = "Административный API (доступен только администраторам)")
class AdminController(
    private val bookingRepository: BookingRepository,
    private val paymentRepository: PaymentRepository
) {

    @GetMapping("/bookings")
    @Operation(
        summary = "Получить все бронирования",
        description = "Возвращает список всех бронирований в системе",
        security = [SecurityRequirement(name = "basicAuth"), SecurityRequirement(name = "bearerAuth")]
    )
    fun getAllBookings(): List<BookingResponseDto> {
        return bookingRepository.findAll().toDto()
    }

    @GetMapping("/payments")
    @Operation(
        summary = "Получить все платежи",
        description = "Возвращает список всех платежей в системе",
        security = [SecurityRequirement(name = "basicAuth"), SecurityRequirement(name = "bearerAuth")]
    )
    fun getAllPayments(): List<PaymentResponseDto> {
        return paymentRepository.findAll().toDto()
    }

    @GetMapping("/bookings/user/{userId}")
    @Operation(
        summary = "Получить бронирования пользователя",
        description = "Возвращает все бронирования конкретного пользователя",
        security = [SecurityRequirement(name = "basicAuth"), SecurityRequirement(name = "bearerAuth")]
    )
    fun getBookingsByUser(@PathVariable userId: String): List<BookingResponseDto> {
        return bookingRepository.findByUserId(userId).toDto()
    }

    @GetMapping("/payments/booking/{bookingId}")
    @Operation(
        summary = "Получить платеж по ID бронирования",
        description = "Возвращает платеж, связанный с конкретным бронированием",
        security = [SecurityRequirement(name = "basicAuth"), SecurityRequirement(name = "bearerAuth")]
    )
    fun getPaymentByBooking(@PathVariable bookingId: String): PaymentResponseDto? {
        return paymentRepository.findByBookingId(bookingId).toDtoOrNull()
    }
}
