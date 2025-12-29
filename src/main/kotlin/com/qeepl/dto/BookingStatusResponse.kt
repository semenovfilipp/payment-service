package com.qeepl.dto

import com.qeepl.model.BookingStatus
import com.qeepl.model.PaymentStatus

data class BookingStatusResponse(
    val bookingId: String,
    val bookingStatus: BookingStatus,
    val paymentStatus: PaymentStatus?,
    val paymentId: String?
)
