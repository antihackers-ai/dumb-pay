package com.dumbpay.app

import android.content.Intent

object DeepLinkHandler {
    fun isSendLink(intent: Intent?): Boolean = intent?.data?.let { it.scheme == "dumbpay" && it.host == "send" } == true

    suspend fun handle(intent: Intent?): String? {
        val link = intent?.data ?: return null
        if (!isSendLink(intent)) return null
        val recipient = link.getQueryParameter("to") ?: return null
        val amount = link.getQueryParameter("amount") ?: return null
        val note = link.getQueryParameter("note") ?: "Sent from a link"
        DumbPayApi.sendMoney(recipient, amount, note)
        return "Sent \$$amount to @$recipient"
    }
}
