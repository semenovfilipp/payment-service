package com.qeepl.dto

import com.qeepl.model.Booking
import com.qeepl.model.BookingStatus
import java.time.LocalDateTime

data class BookingResponse(
    val id: String,
    val token: String,
    val userId: String,
    val amount: Double,
    val currency: String,
    val description: String,
    val status: BookingStatus,
    val createdAt: LocalDateTime
)

fun List<Booking>.toDto(): List<BookingResponseDto> {
    return this.map { it.toDto() }
}