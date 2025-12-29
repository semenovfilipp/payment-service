package com.qeepl.controller

import com.fasterxml.jackson.databind.ObjectMapper
import com.qeepl.dto.PaymentRequest
import com.qeepl.model.Booking
import com.qeepl.model.BookingStatus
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
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import org.testcontainers.containers.MongoDBContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class PaymentControllerTest {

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
    fun `POST payment should process payment with valid JWT token`() {
        val booking = bookingRepository.save(
            Booking(
                token = "payment-token-1",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Test payment",
                status = BookingStatus.NEW
            )
        )

        val paymentRequest = PaymentRequest(
            token = booking.token,
            cardNumber = "4111111111111111",
            cardHolder = "John Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        mockMvc.perform(
            post("/api/payments")
                .header("Authorization", "Bearer $user1Token")
                .param("country", "US")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(paymentRequest))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.bookingId").value(booking.id))
            .andExpect(jsonPath("$.amount").value(100.0))
            .andExpect(jsonPath("$.status").exists())
            .andExpect(jsonPath("$.providerName").exists())
    }

    @Test
    fun `POST payment should work with Basic Auth`() {
        val booking = bookingRepository.save(
            Booking(
                token = "payment-token-2",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Test payment",
                status = BookingStatus.NEW
            )
        )

        val paymentRequest = PaymentRequest(
            token = booking.token,
            cardNumber = "4111111111111111",
            cardHolder = "John Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        mockMvc.perform(
            post("/api/payments")
                .with(httpBasic("user1", "password1"))
                .param("country", "US")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(paymentRequest))
        )
            .andExpect(status().isCreated)
    }

    @Test
    fun `POST payment should return 401 without authentication`() {
        val paymentRequest = PaymentRequest(
            token = "some-token",
            cardNumber = "4111111111111111",
            cardHolder = "John Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        mockMvc.perform(
            post("/api/payments")
                .param("country", "US")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(paymentRequest))
        )
            .andExpect(status().isUnauthorized)
    }

    @Test
    fun `POST payment should return 401 with invalid JWT token`() {
        val paymentRequest = PaymentRequest(
            token = "some-token",
            cardNumber = "4111111111111111",
            cardHolder = "John Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        mockMvc.perform(
            post("/api/payments")
                .header("Authorization", "Bearer invalid.jwt.token")
                .param("country", "US")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(paymentRequest))
        )
            .andExpect(status().isUnauthorized)
    }

    @Test
    fun `POST payment should return 404 for non-existent booking token`() {
        val paymentRequest = PaymentRequest(
            token = "non-existent-token",
            cardNumber = "4111111111111111",
            cardHolder = "John Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        mockMvc.perform(
            post("/api/payments")
                .header("Authorization", "Bearer $user1Token")
                .param("country", "US")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(paymentRequest))
        )
            .andExpect(status().isNotFound)
    }

    @Test
    fun `POST payment should return 400 for already paid booking`() {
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

        val paymentRequest = PaymentRequest(
            token = booking.token,
            cardNumber = "4111111111111111",
            cardHolder = "John Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        mockMvc.perform(
            post("/api/payments")
                .header("Authorization", "Bearer $user1Token")
                .param("country", "US")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(paymentRequest))
        )
            .andExpect(status().isBadRequest)
    }

    @Test
    fun `POST payment should return 400 for canceled booking`() {
        val booking = bookingRepository.save(
            Booking(
                token = "canceled-token",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Canceled booking",
                status = BookingStatus.CANCELED
            )
        )

        val paymentRequest = PaymentRequest(
            token = booking.token,
            cardNumber = "4111111111111111",
            cardHolder = "John Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        mockMvc.perform(
            post("/api/payments")
                .header("Authorization", "Bearer $user1Token")
                .param("country", "US")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(paymentRequest))
        )
            .andExpect(status().isBadRequest)
    }

    @Test
    fun `POST payment should use RussianPaymentProvider for RU country`() {
        val booking = bookingRepository.save(
            Booking(
                token = "ru-payment-token",
                userId = "user1",
                amount = 1000.0,
                currency = "RUB",
                description = "Russian payment",
                status = BookingStatus.NEW
            )
        )

        val paymentRequest = PaymentRequest(
            token = booking.token,
            cardNumber = "4111111111111111",
            cardHolder = "Ivan Petrov",
            expiryDate = "12/25",
            cvv = "123"
        )

        mockMvc.perform(
            post("/api/payments")
                .header("Authorization", "Bearer $user1Token")
                .param("country", "RU")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(paymentRequest))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.providerName").value("RussianPaymentProvider"))
    }

    @Test
    fun `POST payment should use InternationalPaymentProvider for non-RU country`() {
        val booking = bookingRepository.save(
            Booking(
                token = "intl-payment-token",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "International payment",
                status = BookingStatus.NEW
            )
        )

        val paymentRequest = PaymentRequest(
            token = booking.token,
            cardNumber = "4111111111111111",
            cardHolder = "John Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        mockMvc.perform(
            post("/api/payments")
                .header("Authorization", "Bearer $user1Token")
                .param("country", "US")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(paymentRequest))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.providerName").value("InternationalPaymentProvider"))
    }

    @Test
    fun `POST payment should mask card number in response`() {
        val booking = bookingRepository.save(
            Booking(
                token = "mask-test-token",
                userId = "user1",
                amount = 100.0,
                currency = "USD",
                description = "Card masking test",
                status = BookingStatus.NEW
            )
        )

        val paymentRequest = PaymentRequest(
            token = booking.token,
            cardNumber = "4111111111111111",
            cardHolder = "John Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        mockMvc.perform(
            post("/api/payments")
                .header("Authorization", "Bearer $user1Token")
                .param("country", "US")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(paymentRequest))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.cardNumber").value("************1111"))
    }

    @Test
    fun `POST payment should return 400 for invalid request data`() {
        val invalidRequest = """{"token": "", "cardNumber": ""}"""

        mockMvc.perform(
            post("/api/payments")
                .header("Authorization", "Bearer $user1Token")
                .param("country", "US")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidRequest)
        )
            .andExpect(status().isBadRequest)
    }

    @Test
    fun `admin with JWT token should be able to process payments`() {
        val booking = bookingRepository.save(
            Booking(
                token = "admin-payment-token",
                userId = "admin",
                amount = 100.0,
                currency = "USD",
                description = "Admin payment",
                status = BookingStatus.NEW
            )
        )

        val paymentRequest = PaymentRequest(
            token = booking.token,
            cardNumber = "4111111111111111",
            cardHolder = "Admin User",
            expiryDate = "12/25",
            cvv = "123"
        )

        mockMvc.perform(
            post("/api/payments")
                .header("Authorization", "Bearer $adminToken")
                .param("country", "US")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(paymentRequest))
        )
            .andExpect(status().isCreated)
    }

    @Test
    fun `POST payment should reject malformed JWT token`() {
        val paymentRequest = PaymentRequest(
            token = "some-token",
            cardNumber = "4111111111111111",
            cardHolder = "John Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        mockMvc.perform(
            post("/api/payments")
                .header("Authorization", "NotBearerFormat")
                .param("country", "US")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(paymentRequest))
        )
            .andExpect(status().isUnauthorized)
    }

    @Test
    fun `POST payment should reject empty JWT token`() {
        val paymentRequest = PaymentRequest(
            token = "some-token",
            cardNumber = "4111111111111111",
            cardHolder = "John Doe",
            expiryDate = "12/25",
            cvv = "123"
        )

        mockMvc.perform(
            post("/api/payments")
                .header("Authorization", "Bearer ")
                .param("country", "US")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(paymentRequest))
        )
            .andExpect(status().isUnauthorized)
    }
}
