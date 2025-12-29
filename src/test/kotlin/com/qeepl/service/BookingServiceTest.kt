package com.qeepl.service

import com.qeepl.dto.BookingRequestDto
import com.qeepl.exception.BookingAlreadyPaidException
import com.qeepl.exception.BookingCanceledException
import com.qeepl.exception.BookingNotFoundException
import com.qeepl.exception.UnauthorizedException
import com.qeepl.model.Booking
import com.qeepl.model.BookingStatus
import com.qeepl.model.Payment
import com.qeepl.model.PaymentStatus
import com.qeepl.repository.BookingRepository
import com.qeepl.repository.PaymentRepository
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
class BookingServiceTest {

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
    private lateinit var bookingService: BookingService

    @Autowired
    private lateinit var bookingRepository: BookingRepository

    @Autowired
    private lateinit var paymentRepository: PaymentRepository

    @BeforeEach
    fun setup() {
        bookingRepository.deleteAll()
        paymentRepository.deleteAll()
    }

    @Test
    fun `createBooking should create new booking with generated token`() {
        val request = BookingRequestDto(
            userId = "user1",
            amount = 100.0,
            currency = "USD",
            description = "Test booking"
        )

        val result = bookingService.createBooking(request)

        assertNotNull(result)
        assertNotNull(result.token)
        assertEquals("user1", result.userId)
        assertEquals(100.0, result.amount)
        assertEquals("USD", result.currency)
        assertEquals("Test booking", result.description)
        assertEquals(BookingStatus.NEW, result.status)
    }

    @Test
    fun `createBooking should save booking to repository`() {
        val request = BookingRequestDto(
            userId = "user1",
            amount = 100.0,
            currency = "USD",
            description = "Test"
        )

        val result = bookingService.createBooking(request)

        val saved = bookingRepository.findByToken(result.token)
        assertTrue(saved.isPresent)
        assertEquals(result.userId, saved.get().userId)
    }

    @Test
    fun `getBookingStatus should return booking status without payment`() {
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

        val result = bookingService.getBookingStatus("test-token", "user1")

        assertEquals(booking.id, result.bookingId)
        assertEquals(BookingStatus.NEW, result.bookingStatus)
        assertNull(result.paymentStatus)
        assertNull(result.paymentId)
    }

    @Test
    fun `getBookingStatus should return booking and payment status when payment exists`() {
        val booking = bookingRepository.save(
            Booking(
                token = "test-token",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Test",
                status = BookingStatus.PAID
            )
        )

        val payment = paymentRepository.save(
            Payment(
                bookingId = booking.id!!,
                amount = 100.0,
                currency = "USD",
                cardNumber = "****1234",
                cardHolder = "John Doe",
                providerName = "TestProvider",
                status = PaymentStatus.SUCCESS
            )
        )

        val result = bookingService.getBookingStatus("test-token", "user1")

        assertEquals(booking.id, result.bookingId)
        assertEquals(BookingStatus.PAID, result.bookingStatus)
        assertEquals(PaymentStatus.SUCCESS, result.paymentStatus)
        assertEquals(payment.id, result.paymentId)
    }

    @Test
    fun `getBookingStatus should throw BookingNotFoundException for non-existent token`() {
        assertThrows<BookingNotFoundException> {
            bookingService.getBookingStatus("non-existent-token", "user1")
        }
    }

    @Test
    fun `getBookingStatus should throw UnauthorizedException when userId does not match`() {
        bookingRepository.save(
            Booking(
                token = "test-token",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Test",
                status = BookingStatus.NEW
            )
        )

        assertThrows<UnauthorizedException> {
            bookingService.getBookingStatus("test-token", "user2")
        }
    }

    @Test
    fun `cancelBooking should cancel unpaid booking`() {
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

        val result = bookingService.cancelBooking("test-token", "user1")

        assertEquals(BookingStatus.CANCELED, result.status)
        val updated = bookingRepository.findById(booking.id!!).get()
        assertEquals(BookingStatus.CANCELED, updated.status)
    }

    @Test
    fun `cancelBooking should throw BookingAlreadyPaidException for paid booking`() {
        bookingRepository.save(
            Booking(
                token = "test-token",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Test",
                status = BookingStatus.PAID
            )
        )

        assertThrows<BookingAlreadyPaidException> {
            bookingService.cancelBooking("test-token", "user1")
        }
    }

    @Test
    fun `cancelBooking should throw BookingCanceledException for already canceled booking`() {
        bookingRepository.save(
            Booking(
                token = "test-token",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Test",
                status = BookingStatus.CANCELED
            )
        )

        assertThrows<BookingCanceledException> {
            bookingService.cancelBooking("test-token", "user1")
        }
    }

    @Test
    fun `cancelBooking should throw UnauthorizedException when userId does not match`() {
        bookingRepository.save(
            Booking(
                token = "test-token",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Test",
                status = BookingStatus.NEW
            )
        )

        assertThrows<UnauthorizedException> {
            bookingService.cancelBooking("test-token", "user2")
        }
    }

    @Test
    fun `getBookingByToken should return booking`() {
        val saved = bookingRepository.save(
            Booking(
                token = "test-token",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Test",
                status = BookingStatus.NEW
            )
        )

        val result = bookingService.getBookingByToken("test-token")

        assertEquals(saved.id, result.id)
        assertEquals(saved.token, result.token)
    }

    @Test
    fun `getBookingByToken should throw BookingNotFoundException`() {
        assertThrows<BookingNotFoundException> {
            bookingService.getBookingByToken("non-existent-token")
        }
    }

    @Test
    fun `getBookingsByUserId should return user bookings`() {
        bookingRepository.save(
            Booking(
                token = "token1",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Booking 1",
                status = BookingStatus.NEW
            )
        )
        bookingRepository.save(
            Booking(
                token = "token2",
                userId = "user1",
                amount = 200.0,
                currency = "USD",
                description = "Booking 2",
                status = BookingStatus.PAID
            )
        )
        bookingRepository.save(
            Booking(
                token = "token3",
                userId = "user2",
                amount = 300.0,
                currency = "USD",
                description = "Booking 3",
                status = BookingStatus.NEW
            )
        )

        val result = bookingService.getBookingsByUserId("user1")

        assertEquals(2, result.size)
        assertTrue(result.all { it.userId == "user1" })
    }

    @Test
    fun `updateBookingStatus should update booking status`() {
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

        val result = bookingService.updateBookingStatus(booking.id!!, BookingStatus.PAID)

        assertEquals(BookingStatus.PAID, result.status)
        val updated = bookingRepository.findById(booking.id!!).get()
        assertEquals(BookingStatus.PAID, updated.status)
    }

    @Test
    fun `updateBookingStatus should throw BookingNotFoundException for non-existent id`() {
        assertThrows<BookingNotFoundException> {
            bookingService.updateBookingStatus("non-existent-id", BookingStatus.PAID)
        }
    }

    @Test
    fun `getAllBookings should return all bookings`() {
        bookingRepository.save(
            Booking(
                token = "token1",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Booking 1",
                status = BookingStatus.NEW
            )
        )
        bookingRepository.save(
            Booking(
                token = "token2",
                userId = "user2",
                amount = 200.0,
                currency = "USD",
                description = "Booking 2",
                status = BookingStatus.PAID
            )
        )

        val result = bookingService.getAllBookings()

        assertEquals(2, result.size)
    }

    @Test
    fun `booking tokens should be unique`() {
        val request = BookingRequestDto(
            userId = "user1",
            amount = 100.0,
            currency = "USD",
            description = "Test"
        )

        val booking1 = bookingService.createBooking(request)
        val booking2 = bookingService.createBooking(request)

        assertNotEquals(booking1.token, booking2.token)
    }
}
