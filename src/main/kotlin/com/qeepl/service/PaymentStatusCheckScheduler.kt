package com.qeepl.service

import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class PaymentStatusCheckScheduler(
    private val paymentService: PaymentService
) {

    private val logger = LoggerFactory.getLogger(javaClass)

    @Scheduled(fixedDelayString = "\${payment.scheduler.fixed-delay}")
    fun checkPendingPayments() {
        logger.info("Starting scheduled payment status check")
        try {
            paymentService.checkPendingPayments()
            logger.info("Completed scheduled payment status check")
        } catch (e: Exception) {
            logger.error("Error during scheduled payment check: ${e.message}", e)
        }
    }
}
