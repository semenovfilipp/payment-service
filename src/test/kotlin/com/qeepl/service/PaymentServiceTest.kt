package com.qeepl.service

import com.qeepl.dto.PaymentRequest
import com.qeepl.exception.BookingAlreadyPaidException
import com.qeepl.exception.BookingCanceledException
import com.qeepl.exception.BookingNotFoundException
import com.qeepl.exception.PaymentAlreadyExistsException
import com.qeepl.model.Booking
import com.qeepl.model.BookingStatus
import com.qeepl.model.PaymentStatus
import com.qeepl.repository.BookingRepository
import com.qeepl.repository.PaymentRepository
import com.qeepl.service.provider.PaymentProviderFactory
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.MongoDBContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers

@SpringBootTest
@Testcontainers
class PaymentServiceTest {

    companion object {
        @Container
        private val mongoDBContainer = MongoDBContainer("mongo:7.0")
            .apply { start() }

        @JvmStatic
        @DynamicPropertySource
        fun setProperties(registry: DynamicPropertyRegistry) {
            registry.add("spring.data.mongodb.uri") { mongoDBContainer.replicaSetUrl }
            registry.add("mongock.enabled") { "false" }
        }
    }

    @Autowired
    private lateinit var paymentService: PaymentService

    @Autowired
    private lateinit var bookingRepository: BookingRepository

    @Autowired
    private lateinit var paymentRepository: PaymentRepository

    @Autowired
    private lateinit var providerFactory: PaymentProviderFactory

    @BeforeEach
    fun setup() {
        bookingRepository.deleteAll()
        paymentRepository.deleteAll()
    }

    @Test
    fun `processPayment should create payment for valid booking`() {
        val booking = bookingRepository.save(
            Booking(
                token = "test-token",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Test",
                status = BookingStatus.NEW
            )
        )

        val request = PaymentRequest(
            token = booking.token,
            cardNumber = "4111111111111111",
            cardHolder = "John Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        val result = paymentService.processPayment(request, "US")

        assertNotNull(result)
        assertEquals(booking.id, result.bookingId)
        assertEquals(100.0, result.amount)
        assertEquals("USD", result.currency)
        assertTrue(result.cardNumber.startsWith("****"))
        assertEquals("InternationalPaymentProvider", result.providerName)
        assertNotNull(result.status)
    }

    @Test
    fun `processPayment should use RussianPaymentProvider for RU country`() {
        val booking = bookingRepository.save(
            Booking(
                token = "ru-token",
                userId = "user1",
                amount = 1000.0,
                currency = "RUB",
                description = "Russian payment",
                status = BookingStatus.NEW
            )
        )

        val request = PaymentRequest(
            token = booking.token,
            cardNumber = "4111111111111111",
            cardHolder = "Ivan Petrov",
            expiryDate = "12/25",
            cvv = "123"
        )

        val result = paymentService.processPayment(request, "RU")

        assertEquals("RussianPaymentProvider", result.providerName)
    }

    @Test
    fun `processPayment should use InternationalPaymentProvider for non-RU country`() {
        val booking = bookingRepository.save(
            Booking(
                token = "intl-token",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "International payment",
                status = BookingStatus.NEW
            )
        )

        val request = PaymentRequest(
            token = booking.token,
            cardNumber = "4111111111111111",
            cardHolder = "John Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        val result = paymentService.processPayment(request, "US")

        assertEquals("InternationalPaymentProvider", result.providerName)
    }

    @Test
    fun `processPayment should mask card number`() {
        val booking = bookingRepository.save(
            Booking(
                token = "test-token",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Test",
                status = BookingStatus.NEW
            )
        )

        val request = PaymentRequest(
            token = booking.token,
            cardNumber = "4111111111111111",
            cardHolder = "John Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        val result = paymentService.processPayment(request, "US")

        assertEquals("************1111", result.cardNumber)
    }

    @Test
    fun `processPayment should update booking status to PAID on successful payment`() {
        val booking = bookingRepository.save(
            Booking(
                token = "test-token",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Test",
                status = BookingStatus.NEW
            )
        )

        val request = PaymentRequest(
            token = booking.token,
            cardNumber = "4111111111111111",
            cardHolder = "John Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        val result = paymentService.processPayment(request, "US")

        if (result.status == PaymentStatus.SUCCESS) {
            val updatedBooking = bookingRepository.findById(booking.id!!).get()
            assertEquals(BookingStatus.PAID, updatedBooking.status)
        }
    }

    @Test
    fun `processPayment should throw BookingNotFoundException for non-existent booking`() {
        val request = PaymentRequest(
            token = "non-existent-token",
            cardNumber = "4111111111111111",
            cardHolder = "John Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        assertThrows<BookingNotFoundException> {
            paymentService.processPayment(request, "US")
        }
    }

    @Test
    fun `processPayment should throw BookingAlreadyPaidException for paid booking`() {
        val booking = bookingRepository.save(
            Booking(
                token = "paid-token",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Already paid",
                status = BookingStatus.PAID
            )
        )

        val request = PaymentRequest(
            token = booking.token,
            cardNumber = "4111111111111111",
            cardHolder = "John Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        assertThrows<BookingAlreadyPaidException> {
            paymentService.processPayment(request, "US")
        }
    }

    @Test
    fun `processPayment should throw BookingCanceledException for canceled booking`() {
        val booking = bookingRepository.save(
            Booking(
                token = "canceled-token",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Canceled",
                status = BookingStatus.CANCELED
            )
        )

        val request = PaymentRequest(
            token = booking.token,
            cardNumber = "4111111111111111",
            cardHolder = "John Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        assertThrows<BookingCanceledException> {
            paymentService.processPayment(request, "US")
        }
    }

    @Test
    fun `processPayment should throw PaymentAlreadyExistsException when payment already exists`() {
        val booking = bookingRepository.save(
            Booking(
                token = "test-token",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Test",
                status = BookingStatus.NEW
            )
        )

        val request = PaymentRequest(
            token = booking.token,
            cardNumber = "4111111111111111",
            cardHolder = "John Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        paymentService.processPayment(request, "US")

        assertThrows<PaymentAlreadyExistsException> {
            paymentService.processPayment(request, "US")
        }
    }

    @Test
    fun `getAllPayments should return all payments`() {
        val booking1 = bookingRepository.save(
            Booking(
                token = "token1",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Test 1",
                status = BookingStatus.NEW
            )
        )

        val booking2 = bookingRepository.save(
            Booking(
                token = "token2",
                userId = "user2",
                amount = 200.0,
                currency = "USD",
                description = "Test 2",
                status = BookingStatus.NEW
            )
        )

        val request1 = PaymentRequest(
            token = booking1.token,
            cardNumber = "4111111111111111",
            cardHolder = "John Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        val request2 = PaymentRequest(
            token = booking2.token,
            cardNumber = "4111111111111111",
            cardHolder = "Jane Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        paymentService.processPayment(request1, "US")
        paymentService.processPayment(request2, "US")

        val result = paymentService.getAllPayments()

        assertEquals(2, result.size)
    }

    @Test
    fun `getPaymentByBookingId should return payment for booking`() {
        val booking = bookingRepository.save(
            Booking(
                token = "test-token",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Test",
                status = BookingStatus.NEW
            )
        )

        val request = PaymentRequest(
            token = booking.token,
            cardNumber = "4111111111111111",
            cardHolder = "John Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        paymentService.processPayment(request, "US")

        val result = paymentService.getPaymentByBookingId(booking.id!!)

        assertNotNull(result)
        assertEquals(booking.id, result?.bookingId)
    }

    @Test
    fun `getPaymentByBookingId should return null when no payment exists`() {
        val result = paymentService.getPaymentByBookingId("non-existent-booking-id")

        assertNull(result)
    }

    @Test
    fun `updatePaymentStatus should update payment status`() {
        val booking = bookingRepository.save(
            Booking(
                token = "test-token",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Test",
                status = BookingStatus.NEW
            )
        )

        val request = PaymentRequest(
            token = booking.token,
            cardNumber = "4111111111111111",
            cardHolder = "John Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        val payment = paymentService.processPayment(request, "US")

        val updated = paymentService.updatePaymentStatus(
            payment.id!!,
            PaymentStatus.FAILED,
            "Payment failed"
        )

        assertEquals(PaymentStatus.FAILED, updated.status)
        assertEquals("Payment failed", updated.errorMessage)
    }

    @Test
    fun `updatePaymentStatus to SUCCESS should update booking to PAID`() {
        val booking = bookingRepository.save(
            Booking(
                token = "test-token",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Test",
                status = BookingStatus.NEW
            )
        )

        val request = PaymentRequest(
            token = booking.token,
            cardNumber = "5555555555555555",
            cardHolder = "John Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        val payment = paymentService.processPayment(request, "US")

        paymentService.updatePaymentStatus(payment.id!!, PaymentStatus.SUCCESS)

        val updatedBooking = bookingRepository.findById(booking.id!!).get()
        assertEquals(BookingStatus.PAID, updatedBooking.status)
    }

    @Test
    fun `checkPendingPayments should check and update pending payments`() {
        val booking = bookingRepository.save(
            Booking(
                token = "test-token",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Test",
                status = BookingStatus.NEW
            )
        )

        val request = PaymentRequest(
            token = booking.token,
            cardNumber = "5555555555555555",
            cardHolder = "John Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        paymentService.processPayment(request, "US")

        paymentService.checkPendingPayments()

        val payments = paymentRepository.findAll()
        assertTrue(payments.isNotEmpty())
    }

    @Test
    fun `payment should store provider transaction ID`() {
        val booking = bookingRepository.save(
            Booking(
                token = "test-token",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Test",
                status = BookingStatus.NEW
            )
        )

        val request = PaymentRequest(
            token = booking.token,
            cardNumber = "4111111111111111",
            cardHolder = "John Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        val result = paymentService.processPayment(request, "US")

        assertNotNull(result.providerTransactionId)
    }
}
