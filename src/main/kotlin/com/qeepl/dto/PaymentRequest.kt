package com.qeepl.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern

data class PaymentRequest(
    @field:NotBlank(message = "Token is required")
    val token: String,

    @field:NotBlank(message = "Card number is required")
    @field:Pattern(regexp = "\\d{16}", message = "Card number must be 16 digits")
    val cardNumber: String,

    @field:NotBlank(message = "Card holder name is required")
    val cardHolder: String,

    @field:NotBlank(message = "CVV is required")
    @field:Pattern(regexp = "\\d{3,4}", message = "CVV must be 3 or 4 digits")
    val cvv: String,

    @field:NotBlank(message = "Expiry date is required")
    @field:Pattern(regexp = "(0[1-9]|1[0-2])/\\d{2}", message = "Expiry date must be in MM/YY format")
    val expiryDate: String
)
