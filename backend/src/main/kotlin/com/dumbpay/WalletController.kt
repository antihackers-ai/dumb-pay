package com.dumbpay

import jakarta.servlet.http.HttpServletRequest
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant

data class TransferRequest(val to: String, val amount: BigDecimal, val note: String = "", val visibility: String = "friends")
data class MoneyRequestInput(val from: String, val amount: BigDecimal, val note: String = "")
data class SplitInput(val total: BigDecimal, val note: String, val friends: List<String>, val includeMe: Boolean = true)
data class TopUpInput(val amount: BigDecimal)

@RestController
@RequestMapping("/api")
class WalletController(
    private val store: WalletStore,
    private val sessions: Sessions,
    private val transfers: TransferService,
    private val dumbPayments: DumbPaymentsClient,
    private val liveFlaws: LiveFlaws,
    @Value("\${dumbpay.card-issuer}") private val cardIssuer: String,
) {
    @GetMapping("/me")
    fun me(request: HttpServletRequest) = meView(sessions.currentUser(request))

    @GetMapping("/feed")
    fun feed(@RequestParam(defaultValue = "everyone") scope: String, request: HttpServletRequest): List<TransactionView> {
        val user = sessions.currentUser(request)
        return store.transactions
            .filter { transaction ->
                val mine = transaction.senderId == user.id || transaction.recipientId == user.id
                when (scope) {
                    "mine" -> mine
                    "friends" -> mine || (transaction.visibility != "private" && (transaction.senderId in user.friendIds || transaction.recipientId in user.friendIds))
                    else -> mine || transaction.visibility == "public"
                }
            }
            .sortedByDescending { it.createdAt }
            .take(40)
            .map { transactionView(it, user) }
    }

    @GetMapping("/people")
    fun people(@RequestParam(defaultValue = "") query: String, request: HttpServletRequest): List<PersonView> {
        val user = sessions.currentUser(request)
        val search = query.trim().removePrefix("@").lowercase()
        return store.users.values
            .filter { it.id != user.id && (search.isEmpty() || it.id.contains(search) || it.name.lowercase().contains(search)) }
            .sortedBy { it.name }
            .map { store.person(it) }
    }

    @PostMapping("/transfers")
    fun send(@RequestBody transfer: TransferRequest, request: HttpServletRequest): TransactionView {
        val user = sessions.currentUser(request)
        val transaction = transfers.send(user, transfer.to, transfer.amount, transfer.note.take(140), transfer.visibility)
        return transactionView(transaction, user)
    }

    @PostMapping("/transfers/{id}/like")
    fun like(@PathVariable id: String, request: HttpServletRequest): TransactionView {
        val user = sessions.currentUser(request)
        val transaction = store.transactions.firstOrNull { it.id == id } ?: throw failure(HttpStatus.NOT_FOUND, "Payment not found.")
        transaction.likes += 1
        return transactionView(transaction, user)
    }

    @GetMapping("/requests")
    fun requests(request: HttpServletRequest): Map<String, List<RequestView>> {
        val user = sessions.currentUser(request)
        val pending = store.requests.filter { it.status == "pending" }
        return mapOf(
            "incoming" to pending.filter { it.payerId == user.id }.map { requestView(it) },
            "outgoing" to pending.filter { it.requesterId == user.id }.map { requestView(it) },
        )
    }

    @PostMapping("/requests")
    fun createRequest(@RequestBody input: MoneyRequestInput, request: HttpServletRequest): RequestView {
        val user = sessions.currentUser(request)
        return requestView(transfers.request(user, input.from, input.amount, input.note.take(140)))
    }

    @PostMapping("/requests/{id}/pay")
    fun payRequest(@PathVariable id: String, request: HttpServletRequest): TransactionView {
        val user = sessions.currentUser(request)
        return transactionView(transfers.payRequest(user, id), user)
    }

    @PostMapping("/requests/{id}/decline")
    fun declineRequest(@PathVariable id: String, request: HttpServletRequest): Map<String, String> {
        val user = sessions.currentUser(request)
        val moneyRequest = store.requests.firstOrNull { it.id == id && it.payerId == user.id } ?: throw failure(HttpStatus.NOT_FOUND, "Request not found.")
        moneyRequest.status = "declined"
        return mapOf("status" to "declined")
    }

    @PostMapping("/splits")
    fun split(@RequestBody input: SplitInput, request: HttpServletRequest): Map<String, Any> {
        val user = sessions.currentUser(request)
        if (input.friends.isEmpty()) throw failure(HttpStatus.BAD_REQUEST, "Pick at least one friend to split with.")
        val people = input.friends.size + if (input.includeMe) 1 else 0
        val share = input.total.divide(BigDecimal(people), 2, RoundingMode.HALF_UP)
        val splitId = store.newId()
        val created = input.friends.map { handle -> requestView(transfers.request(user, handle, share, input.note.take(140), splitId)) }
        return mapOf("splitId" to splitId, "shareCents" to share.movePointRight(2).toLong(), "requests" to created)
    }

    @GetMapping("/card")
    fun card(request: HttpServletRequest): Map<String, Any> {
        val user = sessions.currentUser(request)
        return mapOf(
            "holder" to user.name,
            "number" to "4000 0127 5531 ${user.bankLastFour}",
            "expiry" to "09/30",
            "cvc" to "318",
            "issuer" to cardIssuer,
            "activity" to store.cardActivity,
        )
    }

    @PostMapping("/topups")
    fun topUp(@RequestBody input: TopUpInput, request: HttpServletRequest): Map<String, Any> {
        val user = sessions.currentUser(request)
        val amountCents = input.amount.setScale(2, RoundingMode.HALF_UP).movePointRight(2).toLong()
        if (amountCents <= 0 || amountCents > 50_000) throw failure(HttpStatus.BAD_REQUEST, "Add between \$0.01 and \$500.")
        val charge = dumbPayments.chargeBank(user, amountCents)
        user.balanceCents += amountCents
        return mapOf("chargeId" to charge.id, "balanceCents" to user.balanceCents)
    }

    fun meView(user: User) = MeView(user.id, user.name, user.avatar, user.balanceCents, user.bankLastFour, liveFlaws.enabled)

    fun transactionView(transaction: Transaction, viewer: User): TransactionView {
        val mine = transaction.senderId == viewer.id || transaction.recipientId == viewer.id
        return TransactionView(
            id = transaction.id,
            sender = store.person(store.users.getValue(transaction.senderId)),
            recipient = store.person(store.users.getValue(transaction.recipientId)),
            amountCents = if (mine) transaction.amountCents else null,
            direction = if (!mine) null else if (transaction.senderId == viewer.id) "out" else "in",
            note = transaction.note,
            visibility = transaction.visibility,
            createdAt = transaction.createdAt,
            likes = transaction.likes,
            comments = transaction.comments.size,
        )
    }

    fun requestView(moneyRequest: MoneyRequest) = RequestView(
        id = moneyRequest.id,
        requester = store.person(store.users.getValue(moneyRequest.requesterId)),
        payer = store.person(store.users.getValue(moneyRequest.payerId)),
        amountCents = moneyRequest.amountCents,
        note = moneyRequest.note,
        createdAt = moneyRequest.createdAt,
        status = moneyRequest.status,
    )
}
