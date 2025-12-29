package com.qeepl.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.time.LocalDateTime

@Document(collection = "bookings")
data class Booking(
    @Id
    val id: String? = null,

    @Indexed(unique = true)
    val token: String,

    @Indexed
    val userId: String,

    val amount: Double,

    val currency: String = "USD",

    val description: String,

    val status: BookingStatus = BookingStatus.NEW,

    val createdAt: LocalDateTime = LocalDateTime.now(),

    val updatedAt: LocalDateTime = LocalDateTime.now()
)
