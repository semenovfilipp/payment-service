package com.qeepl.dto

import com.qeepl.model.Booking
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank

data class BookingRequestDto(
    @field:NotBlank(message = "User ID is required")
    val userId: String,

    @field:Min(value = 1, message = "Amount must be greater than 0")
    val amount: Double,

    @field:NotBlank(message = "Currency is required")
    val currency: String = "USD",

    @field:NotBlank(message = "Description is required")
    val description: String,

    @field:NotBlank(message = "Country is required")
    val country: String = "US"
)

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