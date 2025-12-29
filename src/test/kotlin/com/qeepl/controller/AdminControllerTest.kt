package com.qeepl.controller

import com.qeepl.model.Booking
import com.qeepl.model.BookingStatus
import com.qeepl.model.Payment
import com.qeepl.model.PaymentStatus
import com.qeepl.repository.BookingRepository
import com.qeepl.repository.PaymentRepository
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.testcontainers.containers.MongoDBContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import java.time.LocalDateTime

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class AdminControllerTest {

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
    private lateinit var mockMvc: MockMvc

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
    fun `GET all bookings should return all bookings for admin`() {
        val booking1 = bookingRepository.save(
            Booking(
                token = "token1",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Test booking 1",
                status = BookingStatus.NEW
            )
        )
        val booking2 = bookingRepository.save(
            Booking(
                token = "token2",
                userId = "user2",
                amount = 200.0,
                currency = "USD",
                description = "Test booking 2",
                status = BookingStatus.PAID
            )
        )

        mockMvc.perform(
            get("/api/admin/bookings")
                .with(httpBasic("admin", "admin123"))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].token").value("token1"))
            .andExpect(jsonPath("$[1].token").value("token2"))
    }

    @Test
    fun `GET all payments should return all payments for admin`() {
        val booking = bookingRepository.save(
            Booking(
                token = "token1",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Test booking",
                status = BookingStatus.NEW
            )
        )

        paymentRepository.save(
            Payment(
                bookingId = booking.id!!,
                amount = 100.0,
                currency = "USD",
                cardNumber = "1234****5678",
                cardHolder = "John Doe",
                providerName = "TestProvider",
                status = PaymentStatus.SUCCESS
            )
        )

        mockMvc.perform(
            get("/api/admin/payments")
                .with(httpBasic("admin", "admin123"))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].providerName").value("TestProvider"))
    }

    @Test
    fun `GET bookings by userId should return user bookings for admin`() {
        bookingRepository.save(
            Booking(
                token = "token1",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "User1 booking",
                status = BookingStatus.NEW
            )
        )
        bookingRepository.save(
            Booking(
                token = "token2",
                userId = "user2",
                amount = 200.0,
                currency = "USD",
                description = "User2 booking",
                status = BookingStatus.PAID
            )
        )

        mockMvc.perform(
            get("/api/admin/bookings/user/user1")
                .with(httpBasic("admin", "admin123"))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].userId").value("user1"))
    }

    @Test
    fun `GET payment by bookingId should return payment for admin`() {
        val booking = bookingRepository.save(
            Booking(
                token = "token1",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Test booking",
                status = BookingStatus.PAID
            )
        )

        paymentRepository.save(
            Payment(
                bookingId = booking.id!!,
                amount = 100.0,
                currency = "USD",
                cardNumber = "1234****5678",
                cardHolder = "John Doe",
                providerName = "TestProvider",
                status = PaymentStatus.SUCCESS
            )
        )

        mockMvc.perform(
            get("/api/admin/payments/booking/${booking.id}")
                .with(httpBasic("admin", "admin123"))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.bookingId").value(booking.id))
            .andExpect(jsonPath("$.providerName").value("TestProvider"))
    }

    @Test
    fun `admin endpoints should return 403 for regular users`() {
        mockMvc.perform(
            get("/api/admin/bookings")
                .with(httpBasic("user1", "password1"))
        )
            .andExpect(status().isForbidden)
    }
}
