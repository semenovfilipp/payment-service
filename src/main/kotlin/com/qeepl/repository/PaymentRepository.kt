package com.qeepl.repository

import com.qeepl.model.Payment
import com.qeepl.model.PaymentStatus
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface PaymentRepository : MongoRepository<Payment, String> {
    fun findByBookingId(bookingId: String): Optional<Payment>
    fun findByStatus(status: PaymentStatus): List<Payment>
}
