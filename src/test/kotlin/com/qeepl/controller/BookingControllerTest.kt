package com.qeepl.controller

import com.fasterxml.jackson.databind.ObjectMapper
import com.qeepl.dto.BookingRequestDto
import com.qeepl.model.Booking
import com.qeepl.model.BookingStatus
import com.qeepl.model.Payment
import com.qeepl.model.PaymentStatus
import com.qeepl.repository.BookingRepository
import com.qeepl.repository.PaymentRepository
import com.qeepl.security.JwtService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.testcontainers.containers.MongoDBContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class BookingControllerTest {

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
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var bookingRepository: BookingRepository

    @Autowired
    private lateinit var paymentRepository: PaymentRepository

    @Autowired
    private lateinit var jwtService: JwtService

    @Autowired
    private lateinit var userDetailsService: UserDetailsService

    private lateinit var user1Token: String
    private lateinit var user2Token: String
    private lateinit var adminToken: String

    @BeforeEach
    fun setup() {
        bookingRepository.deleteAll()
        paymentRepository.deleteAll()

        val user1Details = userDetailsService.loadUserByUsername("user1")
        user1Token = jwtService.generateToken(user1Details)

        val user2Details = userDetailsService.loadUserByUsername("user2")
        user2Token = jwtService.generateToken(user2Details)

        val adminDetails = userDetailsService.loadUserByUsername("admin")
        adminToken = jwtService.generateToken(adminDetails)
    }

    @Test
    fun `POST create booking should create new booking`() {
        val request = BookingRequestDto(
            userId = "user1",
            amount = 100.0,
            currency = "USD",
            description = "Test booking"
        )

        mockMvc.perform(
            post("/api/bookings")
                .with(httpBasic("user1", "password1"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.token").exists())
            .andExpect(jsonPath("$.userId").value("user1"))
            .andExpect(jsonPath("$.amount").value(100.0))
            .andExpect(jsonPath("$.currency").value("USD"))
            .andExpect(jsonPath("$.description").value("Test booking"))
            .andExpect(jsonPath("$.status").value("NEW"))
    }

    @Test
    fun `POST create booking should return 401 without authentication`() {
        val request = BookingRequestDto(
            userId = "user1",
            amount = 100.0,
            currency = "USD",
            description = "Test booking"
        )

        mockMvc.perform(
            post("/api/bookings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isUnauthorized)
    }

    @Test
    fun `GET booking status should return booking and payment status`() {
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

        mockMvc.perform(
            get("/api/bookings/status/test-token")
                .with(httpBasic("user1", "password1"))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.bookingId").value(booking.id))
            .andExpect(jsonPath("$.bookingStatus").value("PAID"))
            .andExpect(jsonPath("$.paymentStatus").value("SUCCESS"))
            .andExpect(jsonPath("$.paymentId").value(payment.id))
    }

    @Test
    fun `GET booking status should return 404 for non-existent token`() {
        mockMvc.perform(
            get("/api/bookings/status/non-existent-token")
                .with(httpBasic("user1", "password1"))
        )
            .andExpect(status().isNotFound)
    }

    @Test
    fun `GET booking status should return 403 for different user`() {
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

        mockMvc.perform(
            get("/api/bookings/status/test-token")
                .with(httpBasic("user2", "password2"))
        )
            .andExpect(status().isForbidden)
    }

    @Test
    fun `DELETE cancel booking should cancel unpaid booking`() {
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

        mockMvc.perform(
            delete("/api/bookings/test-token")
                .with(httpBasic("user1", "password1"))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("CANCELED"))
    }

    @Test
    fun `DELETE cancel booking should return 400 for paid booking`() {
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

        mockMvc.perform(
            delete("/api/bookings/test-token")
                .with(httpBasic("user1", "password1"))
        )
            .andExpect(status().isBadRequest)
    }

    @Test
    fun `DELETE cancel booking should return 400 for already canceled booking`() {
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

        mockMvc.perform(
            delete("/api/bookings/test-token")
                .with(httpBasic("user1", "password1"))
        )
            .andExpect(status().isBadRequest)
    }

    @Test
    fun `DELETE cancel booking should return 403 for different user`() {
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

        mockMvc.perform(
            delete("/api/bookings/test-token")
                .with(httpBasic("user2", "password2"))
        )
            .andExpect(status().isForbidden)
    }

    @Test
    fun `GET my bookings should return all user bookings`() {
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

        mockMvc.perform(
            get("/api/bookings/my")
                .with(httpBasic("user1", "password1"))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].userId").value("user1"))
            .andExpect(jsonPath("$[1].userId").value("user1"))
    }

    @Test
    fun `GET my bookings should return empty list for user with no bookings`() {
        mockMvc.perform(
            get("/api/bookings/my")
                .with(httpBasic("user1", "password1"))
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(0))
    }

    @Test
    fun `GET my bookings should return 401 without authentication`() {
        mockMvc.perform(
            get("/api/bookings/my")
        )
            .andExpect(status().isUnauthorized)
    }

    @Test
    fun `POST create booking should validate required fields`() {
        val invalidRequest = """{"userId": "user1"}"""

        mockMvc.perform(
            post("/api/bookings")
                .with(httpBasic("user1", "password1"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidRequest)
        )
            .andExpect(status().isBadRequest)
    }

    @Test
    fun `POST create booking should validate amount is positive`() {
        val request = BookingRequestDto(
            userId = "user1",
            amount = -100.0,
            currency = "USD",
            description = "Test"
        )

        mockMvc.perform(
            post("/api/bookings")
                .with(httpBasic("user1", "password1"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isBadRequest)
    }

    @Test
    fun `POST create booking should work with valid JWT token`() {
        val request = BookingRequestDto(
            userId = "user1",
            amount = 100.0,
            currency = "USD",
            description = "Test with JWT"
        )

        mockMvc.perform(
            post("/api/bookings")
                .header("Authorization", "Bearer $user1Token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.token").exists())
            .andExpect(jsonPath("$.userId").value("user1"))
    }

    @Test
    fun `POST create booking should reject invalid JWT token`() {
        val request = BookingRequestDto(
            userId = "user1",
            amount = 100.0,
            currency = "USD",
            description = "Test"
        )

        mockMvc.perform(
            post("/api/bookings")
                .header("Authorization", "Bearer invalid.jwt.token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isUnauthorized)
    }

    @Test
    fun `GET booking status should work with JWT token`() {
        val booking = bookingRepository.save(
            Booking(
                token = "jwt-test-token",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "JWT test",
                status = BookingStatus.NEW
            )
        )

        mockMvc.perform(
            get("/api/bookings/status/${booking.token}")
                .header("Authorization", "Bearer $user1Token")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.bookingStatus").value("NEW"))
    }

    @Test
    fun `GET booking status should reject access to other users booking with JWT`() {
        val booking = bookingRepository.save(
            Booking(
                token = "other-user-token",
                userId = "user2",
                amount = 100.0,
                currency = "USD",
                description = "User2 booking",
                status = BookingStatus.NEW
            )
        )

        mockMvc.perform(
            get("/api/bookings/status/${booking.token}")
                .header("Authorization", "Bearer $user1Token")
        )
            .andExpect(status().isUnauthorized)
    }

    @Test
    fun `DELETE cancel booking should work with JWT token`() {
        val booking = bookingRepository.save(
            Booking(
                token = "cancel-jwt-token",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Test",
                status = BookingStatus.NEW
            )
        )

        mockMvc.perform(
            delete("/api/bookings/${booking.token}")
                .header("Authorization", "Bearer $user1Token")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("CANCELED"))
    }

    @Test
    fun `GET my bookings should work with JWT token`() {
        bookingRepository.save(
            Booking(
                token = "jwt-booking-1",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "JWT Booking 1",
                status = BookingStatus.NEW
            )
        )

        mockMvc.perform(
            get("/api/bookings/my")
                .header("Authorization", "Bearer $user1Token")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].userId").value("user1"))
    }

    @Test
    fun `admin with JWT token should access all bookings`() {
        bookingRepository.save(
            Booking(
                token = "admin-booking",
                userId = "admin",
                amount = 100.0,
                currency = "USD",
                description = "Admin booking",
                status = BookingStatus.NEW
            )
        )

        mockMvc.perform(
            get("/api/bookings/my")
                .header("Authorization", "Bearer $adminToken")
        )
            .andExpect(status().isOk)
    }

    @Test
    fun `JWT token should be validated correctly`() {
        mockMvc.perform(
            get("/api/bookings/my")
                .header("Authorization", "Bearer ")
        )
            .andExpect(status().isUnauthorized)
    }

    @Test
    fun `malformed Authorization header should be rejected`() {
        mockMvc.perform(
            get("/api/bookings/my")
                .header("Authorization", "InvalidFormat")
        )
            .andExpect(status().isUnauthorized)
    }
}
