package com.dumbpay

import java.time.Instant

data class Avatar(
    val photo: String,
    val color: String,
)

class User(
    val id: String,
    var name: String,
    val password: String,
    balanceCents: Long,
    val avatar: Avatar,
    val friendIds: List<String>,
    val bankLastFour: String,
) {
    @Volatile
    var balanceCents: Long = balanceCents
    var email: String = "$id@dumbpay.example"
    var phone: String = "+1 (555) 010-" + (1000 + id.hashCode().mod(9000)).toString().take(4)
    var defaultVisibility: String = "friends"
    val notificationPreferences: MutableMap<String, Boolean> = mutableMapOf("payments" to true, "requests" to true, "card" to true, "product" to false)
    val createdAt: java.time.Instant = java.time.Instant.parse("2024-03-14T17:00:00Z")
}

data class Comment(val authorId: String, val text: String, val createdAt: Instant)

data class Transaction(
    val id: String,
    val senderId: String,
    val recipientId: String,
    val amountCents: Long,
    val note: String,
    val visibility: String,
    val createdAt: Instant,
    var likes: Int = 0,
    val comments: MutableList<Comment> = mutableListOf(),
)

data class MoneyRequest(
    val id: String,
    val requesterId: String,
    val payerId: String,
    val amountCents: Long,
    val note: String,
    val createdAt: Instant,
    var status: String = "pending",
    val splitId: String? = null,
)

data class CardActivity(
    val merchant: String,
    val category: String,
    val amountCents: Long,
    val createdAt: Instant,
)

data class PersonView(val handle: String, val name: String, val avatar: Avatar)

data class MeView(
    val handle: String,
    val name: String,
    val avatar: Avatar,
    val balanceCents: Long,
    val bankLastFour: String,
    val liveFlaws: Boolean,
)

data class TransactionView(
    val id: String,
    val sender: PersonView,
    val recipient: PersonView,
    val amountCents: Long?,
    val direction: String?,
    val note: String,
    val visibility: String,
    val createdAt: Instant,
    val likes: Int,
    val comments: Int,
)

data class RequestView(
    val id: String,
    val requester: PersonView,
    val payer: PersonView,
    val amountCents: Long,
    val note: String,
    val createdAt: Instant,
    val status: String,
)

data class CommentView(val author: PersonView, val text: String, val createdAt: Instant)

data class TransactionDetailView(
    val transaction: TransactionView,
    val comments: List<CommentView>,
    val reference: String,
    val fundingSource: String,
    val status: String,
)

data class FriendView(
    val person: PersonView,
    val paymentsTogether: Int,
    val lastNote: String?,
    val lastActivity: Instant?,
    val owesYouCents: Long,
    val youOweCents: Long,
)

data class NotificationView(
    val id: String,
    val kind: String,
    val title: String,
    val body: String,
    val createdAt: Instant,
    val person: PersonView?,
    val link: String,
    val unread: Boolean,
)

data class StatementView(
    val month: String,
    val label: String,
    val openingCents: Long,
    val receivedCents: Long,
    val sentCents: Long,
    val cardCents: Long,
    val closingCents: Long,
    val transactionCount: Int,
)

data class SettingsView(
    val name: String,
    val handle: String,
    val email: String,
    val phone: String,
    val defaultVisibility: String,
    val notificationPreferences: Map<String, Boolean>,
    val bankLastFour: String,
    val memberSince: Instant,
)
