package com.qeepl.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.time.LocalDateTime

@Document(collection = "payments")
data class Payment(
    @Id
    val id: String? = null,

    @Indexed
    val bookingId: String,

    val amount: Double,

    val currency: String = "USD",

    val cardNumber: String,

    val cardHolder: String,

    val providerName: String,

    val providerTransactionId: String? = null,

    val status: PaymentStatus = PaymentStatus.PENDING,

    val errorMessage: String? = null,

    val createdAt: LocalDateTime = LocalDateTime.now(),

    val updatedAt: LocalDateTime = LocalDateTime.now()
)
