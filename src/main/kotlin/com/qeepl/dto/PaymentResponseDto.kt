package com.qeepl.dto

import com.qeepl.model.PaymentStatus
import java.time.LocalDateTime

data class PaymentResponseDto(
    val id: String,
    val bookingId: String,
    val amount: Double,
    val currency: String,
    val status: PaymentStatus,
    val providerName: String,
    val transactionId: String?,
    val errorMessage: String?,
    val createdAt: LocalDateTime
)
