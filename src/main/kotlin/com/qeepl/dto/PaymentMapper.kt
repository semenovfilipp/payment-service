package com.qeepl.dto

import com.qeepl.model.Payment

fun Payment.toDto(): PaymentResponseDto {
    return PaymentResponseDto(
        id = this.id ?: error("Payment ID cannot be null"),
        bookingId = this.bookingId,
        amount = this.amount,
        currency = this.currency,
        status = this.status,
        providerName = this.providerName,
        transactionId = this.providerTransactionId,
        errorMessage = this.errorMessage,
        createdAt = this.createdAt
    )
}

fun Payment?.toDtoOrNull(): PaymentResponseDto? {
    return this?.toDto()
}

fun List<Payment>.toDto(): List<PaymentResponseDto> {
    return this.map { it.toDto() }
}
