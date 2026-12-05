package com.dumbpay

import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant

@Service
class TransferService(
    private val store: WalletStore,
    private val liveFlaws: LiveFlaws,
    private val riskCheck: RiskCheck,
) {
    private val transferLock = Any()

    fun send(sender: User, recipientHandle: String, amount: BigDecimal, note: String, visibility: String): Transaction {
        val recipient = store.findUser(recipientHandle) ?: throw failure(HttpStatus.NOT_FOUND, "No one on DumbPay has that username.")
        if (recipient.id == sender.id) throw failure(HttpStatus.BAD_REQUEST, "You can't pay yourself.")
        val amountCents = toCents(amount)
        if (!liveFlaws.enabled) {
            requirePositive(amountCents)
            return synchronized(transferLock) { move(sender, recipient, amountCents, note, visibility) }
        }
        return move(sender, recipient, amountCents, note, visibility)
    }

    fun request(requester: User, payerHandle: String, amount: BigDecimal, note: String, splitId: String? = null): MoneyRequest {
        val payer = store.findUser(payerHandle) ?: throw failure(HttpStatus.NOT_FOUND, "No one on DumbPay has that username.")
        if (payer.id == requester.id) throw failure(HttpStatus.BAD_REQUEST, "You can't request money from yourself.")
        val amountCents = toCents(amount)
        if (!liveFlaws.enabled) requirePositive(amountCents)
        val moneyRequest = MoneyRequest(store.newId(), requester.id, payer.id, amountCents, note, Instant.now(), splitId = splitId)
        store.requests.add(0, moneyRequest)
        return moneyRequest
    }

    fun payRequest(payer: User, requestId: String): Transaction {
        val moneyRequest = store.requests.firstOrNull { it.id == requestId && it.payerId == payer.id && it.status == "pending" }
            ?: throw failure(HttpStatus.NOT_FOUND, "That request is no longer open.")
        val requester = store.users.getValue(moneyRequest.requesterId)
        val transaction = send(payer, requester.id, BigDecimal(moneyRequest.amountCents).movePointLeft(2), moneyRequest.note, "friends")
        moneyRequest.status = "paid"
        return transaction
    }

    private fun move(sender: User, recipient: User, amountCents: Long, note: String, visibility: String): Transaction {
        val senderBalance = sender.balanceCents
        if (senderBalance < amountCents) throw failure(HttpStatus.BAD_REQUEST, "That's more than your DumbPay balance.")
        riskCheck.review(sender, amountCents)
        sender.balanceCents = senderBalance - amountCents
        recipient.balanceCents = recipient.balanceCents + amountCents
        val transaction = Transaction(store.newId(), sender.id, recipient.id, amountCents, note, visibility, Instant.now())
        store.transactions.add(0, transaction)
        return transaction
    }

    private fun requirePositive(amountCents: Long) {
        if (amountCents <= 0) throw failure(HttpStatus.BAD_REQUEST, "Enter an amount above \$0.")
    }

    private fun toCents(amount: BigDecimal): Long = amount.setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact()
}

fun failure(status: HttpStatus, message: String) = ResponseStatusException(status, message)
