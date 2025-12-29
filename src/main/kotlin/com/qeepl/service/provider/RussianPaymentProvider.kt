package com.qeepl.service.provider

import com.qeepl.model.PaymentStatus
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.util.*
import java.util.concurrent.ConcurrentHashMap

@Component
class RussianPaymentProvider : PaymentProvider {

    private val logger = LoggerFactory.getLogger(javaClass)
    private val transactions = ConcurrentHashMap<String, PaymentStatus>()

    override fun getName(): String = "RUSSIAN_PROVIDER"

    override fun processPayment(
        amount: Double,
        currency: String,
        cardNumber: String,
        cardHolder: String
    ): PaymentResult {
        logger.info("Processing payment with Russian provider: amount=$amount, currency=$currency")

        val transactionId = "RU-${UUID.randomUUID()}"

        val status = when {
            cardNumber.endsWith("0000") -> {
                logger.warn("Payment failed: card ending with 0000")
                PaymentStatus.FAILED
            }
            cardNumber.endsWith("9999") -> {
                logger.info("Payment pending: card ending with 9999")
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
            errorMessage = if (status == PaymentStatus.FAILED) "Card declined" else null
        )
    }

    override fun checkPaymentStatus(transactionId: String): PaymentResult {
        logger.info("Checking payment status for transaction: $transactionId")

        val status = transactions[transactionId] ?: return PaymentResult(
            status = PaymentStatus.FAILED,
            errorMessage = "Transaction not found"
        )

        val updatedStatus = if (status == PaymentStatus.PENDING) {
            val random = Random().nextInt(100)
            when {
                random < 70 -> PaymentStatus.SUCCESS
                random < 90 -> PaymentStatus.PENDING
                else -> PaymentStatus.FAILED
            }
        } else {
            status
        }

        transactions[transactionId] = updatedStatus

        return PaymentResult(
            status = updatedStatus,
            transactionId = transactionId,
            errorMessage = if (updatedStatus == PaymentStatus.FAILED) "Payment failed during processing" else null
        )
    }
}
