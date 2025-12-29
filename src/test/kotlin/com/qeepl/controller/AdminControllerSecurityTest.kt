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
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.testcontainers.containers.MongoDBContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import java.time.LocalDateTime

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class AdminControllerSecurityTest {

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

        val booking = Booking(
            token = "test-token-123",
            userId = "user1",
            amount = 100.0,
            currency = "USD",
            description = "Test booking",
            status = BookingStatus.NEW
        )
        bookingRepository.save(booking)
    }

    @Test
    fun `admin endpoints should be accessible for admin user`() {
        mockMvc.perform(
            get("/api/admin/bookings")
                .with(httpBasic("admin", "admin123"))
        )
            .andExpect(status().isOk)

        mockMvc.perform(
            get("/api/admin/payments")
                .with(httpBasic("admin", "admin123"))
        )
            .andExpect(status().isOk)

        mockMvc.perform(
            get("/api/admin/bookings/user/user1")
                .with(httpBasic("admin", "admin123"))
        )
            .andExpect(status().isOk)
    }

    @Test
    fun `admin endpoints should be forbidden for regular user`() {
        mockMvc.perform(
            get("/api/admin/bookings")
                .with(httpBasic("user1", "password1"))
        )
            .andExpect(status().isForbidden)

        mockMvc.perform(
            get("/api/admin/payments")
                .with(httpBasic("user1", "password1"))
        )
            .andExpect(status().isForbidden)

        mockMvc.perform(
            get("/api/admin/bookings/user/user1")
                .with(httpBasic("user1", "password1"))
        )
            .andExpect(status().isForbidden)
    }

    @Test
    fun `admin endpoints should require authentication`() {
        mockMvc.perform(get("/api/admin/bookings"))
            .andExpect(status().isUnauthorized)

        mockMvc.perform(get("/api/admin/payments"))
            .andExpect(status().isUnauthorized)

        mockMvc.perform(get("/api/admin/bookings/user/user1"))
            .andExpect(status().isUnauthorized)
    }

    @Test
    fun `admin endpoints should reject invalid credentials`() {
        mockMvc.perform(
            get("/api/admin/bookings")
                .with(httpBasic("admin", "wrongpassword"))
        )
            .andExpect(status().isUnauthorized)

        mockMvc.perform(
            get("/api/admin/bookings")
                .with(httpBasic("nonexistent", "password"))
        )
            .andExpect(status().isUnauthorized)
    }
}
