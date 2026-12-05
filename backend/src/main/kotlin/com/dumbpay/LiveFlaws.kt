package com.dumbpay

import org.springframework.beans.factory.annotation.Value
import org.springframework.core.env.Environment
import org.springframework.stereotype.Component

// Negative amounts and double spend stay off on the public copy; only the scanner-only copy sets LIVE_FLAWS=true.
@Component
class LiveFlaws(environment: Environment, @Value("\${LIVE_FLAWS:}") flag: String) {
    val enabled: Boolean = flag == "true" || !environment.matchesProfiles("production")
}
