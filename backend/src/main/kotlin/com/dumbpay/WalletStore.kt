package com.dumbpay

import org.springframework.stereotype.Component
import java.time.Duration
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

@Component
class WalletStore {
    val users = ConcurrentHashMap<String, User>()
    val transactions = CopyOnWriteArrayList<Transaction>()
    val requests = CopyOnWriteArrayList<MoneyRequest>()
    val cardActivity = CopyOnWriteArrayList<CardActivity>()
    val sessions = ConcurrentHashMap<String, String>()

    init {
        seed()
    }

    fun findUser(handle: String): User? = users[handle.trim().removePrefix("@").lowercase()]

    fun person(user: User) = PersonView(user.id, user.name, user.avatar)

    fun newId(): String = UUID.randomUUID().toString().substring(0, 8)

    private fun seed() {
        val people = listOf(
            Triple("maya-chen", "Maya Chen", 128450L) to "#0B6BFF",
            Triple("jordan-reyes", "Jordan Reyes", 42010L) to "#0F766E",
            Triple("priya-patel", "Priya Patel", 96525L) to "#7C3AED",
            Triple("sam-okafor", "Sam Okafor", 31540L) to "#B45309",
            Triple("lena-fischer", "Lena Fischer", 210075L) to "#BE123C",
            Triple("theo-brooks", "Theo Brooks", 8820L) to "#1D4ED8",
            Triple("ava-martin", "Ava Martin", 57300L) to "#047857",
            Triple("noah-kim", "Noah Kim", 64215L) to "#9333EA",
            Triple("zoe-alvarez", "Zoe Alvarez", 19990L) to "#C2410C",
            Triple("marcus-bell", "Marcus Bell", 143060L) to "#334155",
        )
        val handles = people.map { it.first.first }
        people.forEachIndexed { index, (person, color) ->
            val (handle, name, balance) = person
            users[handle] = User(
                id = handle,
                name = name,
                password = "dumbpay",
                balanceCents = balance,
                avatar = Avatar("/images/photos/avatar-$handle.jpg", color),
                friendIds = handles.filter { it != handle },
                bankLastFour = (4821 + index * 137).toString().takeLast(4),
            )
        }

        val now = Instant.now()
        fun ago(minutes: Long) = now.minus(Duration.ofMinutes(minutes))
        val seedPayments = listOf(
            listOf("jordan-reyes", "maya-chen", "3150", "🌮 Tacos and a very long walk home", "4", "public", "3", "1"),
            listOf("maya-chen", "priya-patel", "6400", "🛒 Half of the cabin groceries", "38", "friends", "5", "2"),
            listOf("lena-fischer", "theo-brooks", "2200", "🎾 Pickleball court, Saturday", "52", "public", "2", "0"),
            listOf("sam-okafor", "maya-chen", "4875", "🎂 Birthday dinner, your share", "95", "public", "9", "4"),
            listOf("ava-martin", "noah-kim", "120000", "🏠 December rent", "180", "private", "0", "0"),
            listOf("maya-chen", "zoe-alvarez", "1800", "🪴 Plant sitting. They all lived", "240", "public", "12", "3"),
            listOf("marcus-bell", "jordan-reyes", "2500", "🏈 Fantasy league buy-in", "320", "public", "6", "7"),
            listOf("priya-patel", "maya-chen", "9200", "🎟️ Concert tickets", "600", "friends", "4", "1"),
            listOf("noah-kim", "lena-fischer", "3600", "🚚 Moving van, half", "1440", "public", "1", "0"),
            listOf("maya-chen", "jordan-reyes", "640", "☕ Coffee run", "2100", "public", "2", "0"),
            listOf("theo-brooks", "sam-okafor", "1500", "🧗 Climbing gym day pass", "2900", "public", "3", "1"),
            listOf("zoe-alvarez", "maya-chen", "2733", "⚡ Electric bill, split three ways", "4300", "public", "1", "0"),
        )
        val commentPool = listOf(
            "Worth every penny", "Next round is on me", "Thank you!!", "Best night in ages", "You're the best",
            "Same time next week?", "Finally squared away", "Legend", "We have to go back", "Paid in full, as promised",
        )
        seedPayments.forEachIndexed { index, row ->
            val commentCount = row[7].toInt()
            transactions.add(
                Transaction(
                    id = "tx" + (1000 + index),
                    senderId = row[0],
                    recipientId = row[1],
                    amountCents = row[2].toLong(),
                    note = row[3],
                    visibility = row[5],
                    createdAt = ago(row[4].toLong()),
                    likes = row[6].toInt(),
                    comments = MutableList(commentCount) { commentIndex ->
                        val author = if (commentIndex % 2 == 0) row[1] else row[0]
                        Comment(author, commentPool[(index + commentIndex) % commentPool.size], ago(row[4].toLong() - 1 - commentIndex))
                    },
                ),
            )
        }

        val history = listOf(
            "🥞 Brunch at the corner place", "Concert parking", "⛽ Gas for the drive up", "Book club snacks", "🎁 Wedding gift, group pot",
            "Internet bill", "Dog walking", "Farmers market haul", "🎳 Bowling night", "Cabin deposit", "🥡 Takeout Thursday",
            "Haircut tip I owed you", "⛴️ Ferry tickets", "Grocery run", "Trivia night tab", "Electric bill", "Ski rental",
            "🍿 Movie night", "Running club dues", "Housewarming flowers", "🍕 Late-night pizza", "Museum tickets",
        )
        val friendsOfMaya = handles.filter { it != "maya-chen" }
        history.forEachIndexed { index, note ->
            val friend = friendsOfMaya[(index * 3) % friendsOfMaya.size]
            val outgoing = index % 3 != 0
            transactions.add(
                Transaction(
                    id = "tx" + (2000 + index),
                    senderId = if (outgoing) "maya-chen" else friend,
                    recipientId = if (outgoing) friend else "maya-chen",
                    amountCents = 900L + ((index * 3779L) % 9000L),
                    note = note,
                    visibility = listOf("friends", "public", "private")[index % 3],
                    createdAt = ago(60L * 24 * (4 + index * 7) + index * 37L),
                    likes = index % 5,
                ),
            )
        }

        requests.add(MoneyRequest(newId(), "lena-fischer", "maya-chen", 4250, "⛷️ Ski lift tickets", ago(70)))
        requests.add(MoneyRequest(newId(), "noah-kim", "maya-chen", 1199, "📺 Streaming, this month", ago(1500)))
        requests.add(MoneyRequest(newId(), "maya-chen", "theo-brooks", 2600, "🍜 Thai takeout", ago(400)))

        cardActivity.add(CardActivity("Corner Market", "Groceries", 2318, ago(90)))
        cardActivity.add(CardActivity("Northside Transit", "Transport", 275, ago(420)))
        cardActivity.add(CardActivity("Bluebird Coffee", "Food and drink", 540, ago(1300)))
        cardActivity.add(CardActivity("Lumen Cinema", "Entertainment", 1650, ago(2900)))
        cardActivity.add(CardActivity("Harbor Hardware", "Home", 4709, ago(5000)))
    }
}
