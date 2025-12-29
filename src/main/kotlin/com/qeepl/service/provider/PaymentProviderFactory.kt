package com.qeepl.service.provider

import org.springframework.stereotype.Component

@Component
class PaymentProviderFactory(
    private val russianProvider: RussianPaymentProvider,
    private val internationalProvider: InternationalPaymentProvider
) {

    fun getProvider(country: String): PaymentProvider {
        return when (country.uppercase()) {
            "RU", "RUSSIA" -> russianProvider
            else -> internationalProvider
        }
    }

    fun getAllProviders(): List<PaymentProvider> {
        return listOf(russianProvider, internationalProvider)
    }
}
