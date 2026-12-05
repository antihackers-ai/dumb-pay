package com.dumbpay

import org.springframework.stereotype.Component

@Component
class RiskCheck {
    fun review(sender: User, amountCents: Long) {
        Thread.sleep(250)
    }
}
