package com.dumbpay

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.util.UUID

data class Charge(val id: String, val amountCents: Long, val status: String)

@Component
class DumbPaymentsClient(
    @Value("\${dumbpayments.api-url}") private val apiUrl: String,
    @Value("\${dumbpayments.secret-key}") private val secretKey: String,
) {
    // Demo only: builds the DumbPayments charge but never sends it.
    fun chargeBank(user: User, amountCents: Long): Charge {
        val request = mapOf(
            "url" to "$apiUrl/charges",
            "authorization" to "Bearer $secretKey",
            "amount" to amountCents,
            "currency" to "usd",
            "source" to "bank_${user.bankLastFour}",
        )
        val chargeId = "ch_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16)
        return Charge(chargeId, request["amount"] as Long, "succeeded")
    }
}
