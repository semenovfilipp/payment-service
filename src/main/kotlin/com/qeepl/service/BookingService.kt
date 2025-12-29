package com.qeepl.service

import com.qeepl.dto.BookingRequestDto
import com.qeepl.dto.BookingResponse
import com.qeepl.dto.BookingStatusResponse
import com.qeepl.exception.BookingAlreadyPaidException
import com.qeepl.exception.BookingCanceledException
import com.qeepl.exception.BookingNotFoundException
import com.qeepl.exception.UnauthorizedException
import com.qeepl.model.Booking
import com.qeepl.model.BookingStatus
import com.qeepl.repository.BookingRepository
import com.qeepl.repository.PaymentRepository
import com.qeepl.utils.WithLogger
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.*


@Service
class BookingService(
    private val bookingRepository: BookingRepository,
    private val paymentRepository: PaymentRepository
) : WithLogger {

    @Transactional
    fun createBooking(request: BookingRequestDto): BookingResponse {
        logger.info("Creating booking for user: ${request.userId}")

        val token = generateToken()

        val booking = Booking(
            token = token,
            userId = request.userId,
            amount = request.amount,
            currency = request.currency,
            description = request.description,
            status = BookingStatus.NEW
        )

        val savedBooking = bookingRepository.save(booking)
        logger.info("Booking created successfully: ${savedBooking.id}")

        return mapToResponse(savedBooking)
    }

    fun getBookingStatus(token: String, userId: String): BookingStatusResponse {
        logger.info("Getting booking status for token: $token")

        val booking = bookingRepository.findByToken(token)
            .orElseThrow { BookingNotFoundException("Booking not found with token: $token") }

        if (booking.userId != userId) {
            throw UnauthorizedException("You are not authorized to view this booking")
        }

        val bookingId = booking.id ?: throw IllegalStateException("Booking ID cannot be null")
        val payment = paymentRepository.findByBookingId(bookingId)

        return BookingStatusResponse(
            bookingId = bookingId,
            bookingStatus = booking.status,
            paymentStatus = payment?.status,
            paymentId = payment?.id
        )
    }

    @Transactional
    fun cancelBooking(token: String, userId: String): BookingResponse {
        logger.info("Canceling booking with token: $token")

        val booking = bookingRepository.findByToken(token)
            .orElseThrow { BookingNotFoundException("Booking not found with token: $token") }

        if (booking.userId != userId) {
            throw UnauthorizedException("You are not authorized to cancel this booking")
        }

        if (booking.status == BookingStatus.PAID) {
            throw BookingAlreadyPaidException("Cannot cancel paid booking")
        }

        if (booking.status == BookingStatus.CANCELED) {
            throw BookingCanceledException("Booking is already canceled")
        }

        val canceledBooking = booking.copy(
            status = BookingStatus.CANCELED,
            updatedAt = LocalDateTime.now()
        )

        val savedBooking = bookingRepository.save(canceledBooking)
        logger.info("Booking canceled successfully: ${savedBooking.id}")

        return mapToResponse(savedBooking)
    }

    fun getBookingByToken(token: String): Booking {
        return bookingRepository.findByToken(token)
            .orElseThrow { BookingNotFoundException("Booking not found with token: $token") }
    }

    fun getAllBookings(): List<BookingResponse> {
        return bookingRepository.findAll().map { mapToResponse(it) }
    }

    fun getBookingsByUserId(userId: String): List<BookingResponse> {
        return bookingRepository.findByUserId(userId).map { mapToResponse(it) }
    }

    @Transactional
    fun updateBookingStatus(bookingId: String, status: BookingStatus): Booking {
        val booking = bookingRepository.findById(bookingId)
            .orElseThrow { BookingNotFoundException("Booking not found with id: $bookingId") }

        val updatedBooking = booking.copy(
            status = status,
            updatedAt = LocalDateTime.now()
        )

        return bookingRepository.save(updatedBooking)
    }

    private fun generateToken(): String {
        return UUID.randomUUID().toString()
    }

    private fun mapToResponse(booking: Booking): BookingResponse {
        return BookingResponse(
            id = booking.id!!,
            token = booking.token,
            userId = booking.userId,
            amount = booking.amount,
            currency = booking.currency,
            description = booking.description,
            status = booking.status,
            createdAt = booking.createdAt
        )
    }
}
