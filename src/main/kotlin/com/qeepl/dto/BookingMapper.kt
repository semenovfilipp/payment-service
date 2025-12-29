package com.qeepl.dto

import com.qeepl.model.Booking

fun Booking.toDto(): BookingResponseDto {
    return BookingResponseDto(
        id = this.id!!,
        token = this.token,
        userId = this.userId,
        amount = this.amount,
        currency = this.currency,
        description = this.description,
        status = this.status,
        createdAt = this.createdAt
    )
}

fun List<Booking>.toDto(): List<BookingResponseDto> {
    return this.map { it.toDto() }
}
