package com.qeepl.dto

import com.qeepl.model.BookingStatus
import java.time.LocalDateTime

data class BookingResponseDto(
    val id: String,
    val token: String,
    val userId: String,
    val amount: Double,
    val currency: String,
    val description: String,
    val status: BookingStatus,
    val createdAt: LocalDateTime
)
