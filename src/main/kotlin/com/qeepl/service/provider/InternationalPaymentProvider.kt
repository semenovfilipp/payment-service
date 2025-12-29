package com.qeepl.service.provider

import com.qeepl.model.PaymentStatus
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.util.*
import java.util.concurrent.ConcurrentHashMap

@Component
class InternationalPaymentProvider : PaymentProvider {

    private val logger = LoggerFactory.getLogger(javaClass)
    private val transactions = ConcurrentHashMap<String, PaymentStatus>()

    override fun getName(): String = "INTERNATIONAL_PROVIDER"

    override fun processPayment(
        amount: Double,
        currency: String,
        cardNumber: String,
        cardHolder: String
    ): PaymentResult {
        logger.info("Processing payment with International provider: amount=$amount, currency=$currency")

        Thread.sleep(500)

        val transactionId = "INT-${UUID.randomUUID()}"

        val status = when {
            cardNumber.endsWith("0000") -> {
                logger.warn("Payment failed: card ending with 0000")
                PaymentStatus.FAILED
            }
            cardNumber.endsWith("9999") -> {
                logger.info("Payment pending: card ending with 9999")
                PaymentStatus.PENDING
            }
            amount > 10000 -> {
                logger.info("High amount payment - marked as pending")
                PaymentStatus.PENDING
            }
            else -> {
                logger.info("Payment successful")
                PaymentStatus.SUCCESS
            }
        }

        transactions[transactionId] = status

        return PaymentResult(
            status = status,
            transactionId = transactionId,
            errorMessage = if (status == PaymentStatus.FAILED) "Card declined by international network" else null
        )
    }

    override fun checkPaymentStatus(transactionId: String): PaymentResult {
        logger.info("Checking payment status for transaction: $transactionId")

        Thread.sleep(300)

        val status = transactions[transactionId] ?: return PaymentResult(
            status = PaymentStatus.FAILED,
            errorMessage = "Transaction not found"
        )

        val updatedStatus = if (status == PaymentStatus.PENDING) {
            val random = Random().nextInt(100)
            when {
                random < 60 -> PaymentStatus.SUCCESS
                random < 85 -> PaymentStatus.PENDING
                else -> PaymentStatus.FAILED
            }
        } else {
            status
        }

        transactions[transactionId] = updatedStatus

        return PaymentResult(
            status = updatedStatus,
            transactionId = transactionId,
            errorMessage = if (updatedStatus == PaymentStatus.FAILED) "Payment rejected during verification" else null
        )
    }
}
