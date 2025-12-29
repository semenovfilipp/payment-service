package com.qeepl.service.provider

import com.qeepl.model.PaymentStatus

data class PaymentResult(
    val status: PaymentStatus,
    val transactionId: String? = null,
    val errorMessage: String? = null
)

interface PaymentProvider {
    fun getName(): String
    fun processPayment(amount: Double, currency: String, cardNumber: String, cardHolder: String): PaymentResult
    fun checkPaymentStatus(transactionId: String): PaymentResult
}
