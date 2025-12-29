package com.qeepl.controller

import com.qeepl.dto.BookingResponse
import com.qeepl.dto.PaymentResponse
import com.qeepl.service.BookingService
import com.qeepl.service.PaymentService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

// TODO А есть тест что он доступен только админам?
// TODO Добавить JWT надо проверку, а то не работает и не понятно как ты будешь не давать доступ к другим урлам дургим пользователям
// TODO почему мы возвращаем ResponseEntity а не какие-то toDto мапперы? Вот пример /home/f-semenov/IdeaProjects/act-core/src/main/kotlin/com/activarium/core/endpoints/dto/EventCardDto.kt
@RestController
@RequestMapping("/api/admin")
@Tag(name = "Admin", description = "Административный API (доступен только администраторам)")
class AdminController(
    private val bookingService: BookingService,
    private val paymentService: PaymentService
) {

    // TODO надо бы тест на каждый эндпоинт сделать
    @GetMapping("/bookings")
    @Operation(
        summary = "Получить все бронирования",
        description = "Возвращает список всех бронирований в системе",
        security = [SecurityRequirement(name = "basicAuth")]
    )
    fun getAllBookings(): ResponseEntity<List<BookingResponse>> {
        val bookings = bookingService.getAllBookings()
        return ResponseEntity.ok(bookings)
    }

    @GetMapping("/payments")
    @Operation(
        summary = "Получить все платежи",
        description = "Возвращает список всех платежей в системе",
        security = [SecurityRequirement(name = "basicAuth")]
    )
    fun getAllPayments(): ResponseEntity<List<PaymentResponse>> {
        val payments = paymentService.getAllPayments()
        return ResponseEntity.ok(payments)
    }

    @GetMapping("/bookings/user/{userId}")
    @Operation(
        summary = "Получить бронирования пользователя",
        description = "Возвращает все бронирования конкретного пользователя",
        security = [SecurityRequirement(name = "basicAuth")]
    )
    fun getBookingsByUser(@PathVariable userId: String): ResponseEntity<List<BookingResponse>> {
        val bookings = bookingService.getBookingsByUserId(userId)
        return ResponseEntity.ok(bookings)
    }

    @GetMapping("/payments/booking/{bookingId}")
    @Operation(
        summary = "Получить платеж по ID бронирования",
        description = "Возвращает платеж, связанный с конкретным бронированием",
        security = [SecurityRequirement(name = "basicAuth")]
    )
    fun getPaymentByBooking(@PathVariable bookingId: String): ResponseEntity<PaymentResponse?> {
        val payment = paymentService.getPaymentByBookingId(bookingId)
        return ResponseEntity.ok(payment)
    }
}
