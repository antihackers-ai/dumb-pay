package com.dumbpay

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

data class SignUpRequest(val name: String, val handle: String, val email: String, val password: String)
data class SettingsUpdate(
    val name: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val defaultVisibility: String? = null,
    val notificationPreferences: Map<String, Boolean>? = null,
)
data class CommentInput(val text: String)

@RestController
@RequestMapping("/api")
class AccountController(
    private val store: WalletStore,
    private val sessions: Sessions,
    private val walletController: WalletController,
) {
    private val avatarColors = listOf("#0B6BFF", "#0F766E", "#7C3AED", "#B45309", "#BE123C", "#047857")

    @PostMapping("/signup")
    fun signUp(@RequestBody signUp: SignUpRequest, response: HttpServletResponse): MeView {
        val handle = signUp.handle.trim().removePrefix("@").lowercase()
        if (!Regex("^[a-z0-9-]{3,24}$").matches(handle)) throw failure(HttpStatus.BAD_REQUEST, "Usernames are 3 to 24 letters, numbers or dashes.")
        if (signUp.name.isBlank()) throw failure(HttpStatus.BAD_REQUEST, "Enter your name.")
        if (signUp.password.length < 8) throw failure(HttpStatus.BAD_REQUEST, "Use at least 8 characters for your password.")
        if (store.users.containsKey(handle)) throw failure(HttpStatus.CONFLICT, "That username is taken.")
        val user = User(
            id = handle,
            name = signUp.name.trim().take(60),
            password = signUp.password,
            balanceCents = 0,
            avatar = Avatar("/images/photos/avatar-$handle.jpg", avatarColors[handle.length % avatarColors.size]),
            friendIds = store.users.keys.toList(),
            bankLastFour = (1000 + handle.hashCode().mod(9000)).toString(),
        )
        user.email = signUp.email.trim()
        store.users[handle] = user
        sessions.start(user, response)
        return walletController.meView(user)
    }

    @GetMapping("/transfers/{id}")
    fun transfer(@PathVariable id: String, request: HttpServletRequest): TransactionDetailView {
        val user = sessions.currentUser(request)
        val transaction = store.transactions.firstOrNull { it.id == id } ?: throw failure(HttpStatus.NOT_FOUND, "Payment not found.")
        return detailView(transaction, user)
    }

    @PostMapping("/transfers/{id}/comments")
    fun comment(@PathVariable id: String, @RequestBody input: CommentInput, request: HttpServletRequest): TransactionDetailView {
        val user = sessions.currentUser(request)
        val transaction = store.transactions.firstOrNull { it.id == id } ?: throw failure(HttpStatus.NOT_FOUND, "Payment not found.")
        if (input.text.isBlank()) throw failure(HttpStatus.BAD_REQUEST, "Write a comment first.")
        transaction.comments.add(Comment(user.id, input.text.trim().take(280), Instant.now()))
        return detailView(transaction, user)
    }

    @GetMapping("/friends")
    fun friends(request: HttpServletRequest): List<FriendView> {
        val user = sessions.currentUser(request)
        val pending = store.requests.filter { it.status == "pending" }
        return user.friendIds.mapNotNull { store.users[it] }.map { friend ->
            val together = store.transactions.filter {
                (it.senderId == user.id && it.recipientId == friend.id) || (it.senderId == friend.id && it.recipientId == user.id)
            }.sortedByDescending { it.createdAt }
            FriendView(
                person = store.person(friend),
                paymentsTogether = together.size,
                lastNote = together.firstOrNull()?.note,
                lastActivity = together.firstOrNull()?.createdAt,
                owesYouCents = pending.filter { it.requesterId == user.id && it.payerId == friend.id }.sumOf { it.amountCents },
                youOweCents = pending.filter { it.requesterId == friend.id && it.payerId == user.id }.sumOf { it.amountCents },
            )
        }.sortedWith(compareByDescending<FriendView> { it.paymentsTogether }.thenBy { it.person.name })
    }

    @GetMapping("/notifications")
    fun notifications(request: HttpServletRequest): List<NotificationView> {
        val user = sessions.currentUser(request)
        val received = store.transactions.filter { it.recipientId == user.id }.take(8).map {
            val sender = store.users.getValue(it.senderId)
            NotificationView("n-${it.id}", "payment", "${sender.name} paid you ${dollars(it.amountCents)}", it.note, it.createdAt, store.person(sender), "/wallet/activity/${it.id}", it.createdAt.isAfter(Instant.now().minusSeconds(7200)))
        }
        val asked = store.requests.filter { it.payerId == user.id && it.status == "pending" }.map {
            val requester = store.users.getValue(it.requesterId)
            NotificationView("r-${it.id}", "request", "${requester.name} requested ${dollars(it.amountCents)}", it.note, it.createdAt, store.person(requester), "/wallet/pay", true)
        }
        val card = store.cardActivity.take(3).mapIndexed { index, activity ->
            NotificationView("c-$index", "card", "Card used at ${activity.merchant}", "${dollars(activity.amountCents)} · ${activity.category}", activity.createdAt, null, "/wallet/card", false)
        }
        val security = NotificationView("s-1", "security", "New sign-in on the web", "Chrome on macOS. If this wasn't you, change your password.", Instant.now().minusSeconds(60), null, "/wallet/settings", true)
        val product = NotificationView("p-1", "product", "Split by item is here", "Snap a receipt and assign each line to a friend.", Instant.now().minusSeconds(86400 * 3), null, "/wallet/split", false)
        return (received + asked + card + security + product).sortedByDescending { it.createdAt }
    }

    @GetMapping("/statements")
    fun statements(request: HttpServletRequest): List<StatementView> {
        val user = sessions.currentUser(request)
        val now = YearMonth.now(ZoneOffset.UTC)
        var closing = user.balanceCents
        return (0L until 6L).map { offset ->
            val month = now.minusMonths(offset)
            val transactions = monthTransactions(user, month)
            val received = transactions.filter { it.recipientId == user.id }.sumOf { it.amountCents }
            val sent = transactions.filter { it.senderId == user.id }.sumOf { it.amountCents }
            val cardSpend = if (offset == 0L) store.cardActivity.sumOf { it.amountCents } else 4200L + offset * 1337L
            val opening = closing - received + sent + cardSpend
            val statement = StatementView(month.toString(), month.format(DateTimeFormatter.ofPattern("MMMM yyyy")), opening, received, sent, cardSpend, closing, transactions.size)
            closing = opening
            statement
        }
    }

    @GetMapping("/statements/{month}.csv")
    fun statementCsv(@PathVariable month: String, request: HttpServletRequest): ResponseEntity<String> {
        val user = sessions.currentUser(request)
        val yearMonth = runCatching { YearMonth.parse(month) }.getOrElse { throw failure(HttpStatus.BAD_REQUEST, "Use a month like 2026-11.") }
        val rows = monthTransactions(user, yearMonth).joinToString("\n") {
            val outgoing = it.senderId == user.id
            val other = store.users.getValue(if (outgoing) it.recipientId else it.senderId)
            "${it.createdAt},${it.id},\"${other.name}\",\"${it.note.replace("\"", "'")}\",${if (outgoing) "-" else ""}${dollars(it.amountCents).removePrefix("$")}"
        }
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=dumbpay-statement-$month.csv")
            .contentType(MediaType.parseMediaType("text/csv"))
            .body("date,reference,with,note,amount\n$rows\n")
    }

    @GetMapping("/settings")
    fun settings(request: HttpServletRequest) = settingsView(sessions.currentUser(request))

    @PutMapping("/settings")
    fun updateSettings(@RequestBody update: SettingsUpdate, request: HttpServletRequest): SettingsView {
        val user = sessions.currentUser(request)
        update.name?.takeIf { it.isNotBlank() }?.let { user.name = it.trim().take(60) }
        update.email?.takeIf { it.isNotBlank() }?.let { user.email = it.trim() }
        update.phone?.takeIf { it.isNotBlank() }?.let { user.phone = it.trim() }
        update.defaultVisibility?.takeIf { it in listOf("public", "friends", "private") }?.let { user.defaultVisibility = it }
        update.notificationPreferences?.forEach { (key, value) -> if (key in user.notificationPreferences) user.notificationPreferences[key] = value }
        return settingsView(user)
    }

    private fun settingsView(user: User) = SettingsView(user.name, user.id, user.email, user.phone, user.defaultVisibility, user.notificationPreferences, user.bankLastFour, user.createdAt)

    private fun monthTransactions(user: User, month: YearMonth) = store.transactions.filter {
        (it.senderId == user.id || it.recipientId == user.id) && YearMonth.from(it.createdAt.atZone(ZoneOffset.UTC)) == month
    }.sortedByDescending { it.createdAt }

    private fun detailView(transaction: Transaction, viewer: User) = TransactionDetailView(
        transaction = walletController.transactionView(transaction, viewer),
        comments = transaction.comments.map { CommentView(store.person(store.users.getValue(it.authorId)), it.text, it.createdAt) },
        reference = "DP-" + (transaction.createdAt.epochSecond % 1_000_000).toString().padStart(6, '0') + "-" + transaction.id.uppercase(),
        fundingSource = "DumbPay balance",
        status = "Completed",
    )

    private fun dollars(cents: Long) = "$" + "%,.2f".format(cents / 100.0)
}
