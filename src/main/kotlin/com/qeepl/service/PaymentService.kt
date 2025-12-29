package com.qeepl.service

import com.qeepl.dto.PaymentRequest
import com.qeepl.dto.PaymentResponse
import com.qeepl.exception.BookingAlreadyPaidException
import com.qeepl.exception.BookingCanceledException
import com.qeepl.exception.BookingNotFoundException
import com.qeepl.exception.PaymentAlreadyExistsException
import com.qeepl.model.Booking
import com.qeepl.model.BookingStatus
import com.qeepl.model.Payment
import com.qeepl.model.PaymentStatus
import com.qeepl.repository.BookingRepository
import com.qeepl.repository.PaymentRepository
import com.qeepl.service.provider.PaymentProvider
import com.qeepl.service.provider.PaymentProviderFactory
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class PaymentService(
    private val paymentRepository: PaymentRepository,
    private val bookingRepository: BookingRepository,
    private val bookingService: BookingService,
    private val providerFactory: PaymentProviderFactory
) : WithLogger{

    // TODO про логгер ты уже видел
    private val logger = LoggerFactory.getLogger(javaClass)

    @Transactional
    fun processPayment(request: PaymentRequest, country: String): PaymentResponse {
        logger.info("Processing payment for token: ${request.token}")

        val booking = bookingRepository.findByToken(request.token)
            .orElseThrow { BookingNotFoundException("Booking not found with token: ${request.token}") }

        validateBookingForPayment(booking)

        if (paymentRepository.findByBookingId(booking.id!!).isPresent) {
            throw PaymentAlreadyExistsException("Payment already exists for this booking")
        }

        val provider = providerFactory.getProvider(country)
        logger.info("Using provider: ${provider.getName()}")

        val result = provider.processPayment(
            amount = booking.amount,
            currency = booking.currency,
            cardNumber = request.cardNumber,
            cardHolder = request.cardHolder
        )

        val payment = Payment(
            bookingId = booking.id,
            amount = booking.amount,
            currency = booking.currency,
            cardNumber = maskCardNumber(request.cardNumber),
            cardHolder = request.cardHolder,
            providerName = provider.getName(),
            providerTransactionId = result.transactionId,
            status = result.status,
            errorMessage = result.errorMessage
        )

        val savedPayment = paymentRepository.save(payment)
        logger.info("Payment created with status: ${savedPayment.status}")

        if (result.status == PaymentStatus.SUCCESS) {
            bookingService.updateBookingStatus(booking.id, BookingStatus.PAID)
            logger.info("Booking marked as PAID")
        }

        return mapToResponse(savedPayment)
    }

    fun getAllPayments(): List<PaymentResponse> {
        return paymentRepository.findAll().map { mapToResponse(it) }
    }

    fun getPaymentByBookingId(bookingId: String): PaymentResponse? {
        return paymentRepository.findByBookingId(bookingId)
            .map { mapToResponse(it) }
            .orElse(null)
    }

    @Transactional
    fun updatePaymentStatus(paymentId: String, status: PaymentStatus, errorMessage: String? = null): Payment {
        val payment = paymentRepository.findById(paymentId)
            .orElseThrow { RuntimeException("Payment not found") }

        val updatedPayment = payment.copy(
            status = status,
            errorMessage = errorMessage,
            updatedAt = LocalDateTime.now()
        )

        val savedPayment = paymentRepository.save(updatedPayment)

        if (status == PaymentStatus.SUCCESS) {
            bookingService.updateBookingStatus(payment.bookingId, BookingStatus.PAID)
            logger.info("Booking ${payment.bookingId} marked as PAID after status update")
        }

        return savedPayment
    }

    fun checkPendingPayments() {
        logger.info("Checking pending payments...")

        val pendingPayments = paymentRepository.findByStatus(PaymentStatus.PENDING)
        logger.info("Found ${pendingPayments.size} pending payments")

        pendingPayments.forEach { payment ->
            try {
                checkAndUpdatePaymentStatus(payment)
            } catch (e: Exception) {
                logger.error("Error checking payment ${payment.id}: ${e.message}", e)
            }
        }
    }

    private fun checkAndUpdatePaymentStatus(payment: Payment) {
        if (payment.providerTransactionId == null) {
            logger.warn("Payment ${payment.id} has no transaction ID")
            return
        }

        val provider = getProviderByName(payment.providerName)
        val result = provider.checkPaymentStatus(payment.providerTransactionId)

        logger.info("Payment ${payment.id} status: ${result.status}")

        if (result.status != payment.status) {
            updatePaymentStatus(payment.id!!, result.status, result.errorMessage)
            logger.info("Payment ${payment.id} status updated to ${result.status}")
        }
    }

    private fun getProviderByName(providerName: String): PaymentProvider {
        return providerFactory.getAllProviders()
            .first { it.getName() == providerName }
    }

    private fun validateBookingForPayment(booking: Booking) {
        when (booking.status) {
            BookingStatus.PAID -> throw BookingAlreadyPaidException("Booking is already paid")
            BookingStatus.CANCELED -> throw BookingCanceledException("Cannot pay for canceled booking")
            else -> {}
        }
    }

    // TODO че за magic number? Надо где-то выше обозначить если уж делаешь проверку такую
    private fun maskCardNumber(cardNumber: String): String {
        return if (cardNumber.length >= 4) {
            "*".repeat(cardNumber.length - 4) + cardNumber.takeLast(4)
        } else {
            cardNumber
        }
    }

    private fun mapToResponse(payment: Payment): PaymentResponse {
        return PaymentResponse(
            id = payment.id!!, // !! убери
            bookingId = payment.bookingId,
            amount = payment.amount,
            currency = payment.currency,
            status = payment.status,
            providerName = payment.providerName,
            transactionId = payment.providerTransactionId,
            errorMessage = payment.errorMessage,
            createdAt = payment.createdAt
        )
    }
}
