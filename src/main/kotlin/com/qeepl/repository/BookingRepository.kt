package com.qeepl.repository

import com.qeepl.model.Booking
import com.qeepl.model.BookingStatus
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface BookingRepository : MongoRepository<Booking, String> {
    fun findByToken(token: String): Optional<Booking>
    fun findByUserId(userId: String): List<Booking>
    fun findByStatus(status: BookingStatus): List<Booking>
}
