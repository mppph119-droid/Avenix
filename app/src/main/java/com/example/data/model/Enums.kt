package com.example.data.model

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

enum class AppRole(val label: String) {
    USER("Player"),
    STAFF("Staff"),
    ADMIN("Admin"),
    SUPER_ADMIN("Super Admin");

    fun isStaffOrAbove(): Boolean = this == STAFF || this == ADMIN || this == SUPER_ADMIN
    fun isAdminOrAbove(): Boolean = this == ADMIN || this == SUPER_ADMIN
}

enum class GameMode(val code: String, val displayName: String) {
    BR("BR", "Battle Royale"),
    CS("CS", "Clash Squad"),
    LONE_WOLF("Lone Wolf", "Lone Wolf")
}

enum class TournamentMode(val code: String, val displayName: String, val teamSize: Int) {
    SOLO("solo", "Solo", 1),
    DUO("duo", "Duo", 2),
    SQUAD("squad", "Squad", 4)
}

enum class TournamentStatus(val code: String, val label: String) {
    UPCOMING("upcoming", "Upcoming"),
    LIVE("live", "Live"),
    COMPLETED("completed", "Completed"),
    CANCELLED("cancelled", "Cancelled")
}

enum class PvpMatchType(val code: String) {
    ONE_V_ONE("1v1"),
    TWO_V_TWO("2v2"),
    FOUR_V_FOUR("4v4")
}

enum class PvpStage(val label: String) {
    WAITING("Waiting for Opponent"),
    FULL("Full — Room Pending"),
    ROOM("Room Created"),
    LIVE("Live"),
    SUBMITTED("Proof Submitted"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled"),
    REFUNDED("Refunded"),
    DISPUTED("Disputed")
}

enum class ClanRole(val code: String, val label: String) {
    LEADER("leader", "Leader"),
    CO_LEADER("co_leader", "Co-Leader"),
    MEMBER("member", "Member")
}

enum class TxnType(val code: String, val label: String, val isCredit: Boolean) {
    DEPOSIT("deposit", "Deposit", true),
    ENTRY("entry", "Match Entry", false),
    WINNING("winning", "Winnings", true),
    WITHDRAWAL("withdrawal", "Withdrawal", false),
    ADJUST("adjust", "Adjustment", true),
    REFERRAL("referral", "Referral Bonus", true),
    STREAK("streak", "Login Streak", true),
    PROMO("promo", "Promo Credit", true),
    REFUND("refund", "Refund", true),
    BONUS("bonus", "Deposit Bonus", true)
}

enum class RequestStatus(val code: String, val label: String) {
    PENDING("pending", "Pending"),
    APPROVED("approved", "Approved"),
    REJECTED("rejected", "Rejected")
}

enum class DisputeStatus(val code: String, val label: String) {
    OPEN("open", "Open"),
    RESOLVED("resolved", "Resolved"),
    REJECTED("rejected", "Rejected")
}

object EsportsConstants {
    val PVP_MAPS = listOf(
        "Bermuda", "Purgatory", "Kalahari", "Alpine",
        "Nexterra", "Solara", "Iron Cage", "Bermuda Remastered"
    )

    val RULE_PRESETS = listOf(
        "No Grenades",
        "Desert Eagle Only",
        "No Character Skills",
        "No Healing",
        "No Camping",
        "No Gloo Walls",
        "Headshot Only",
        "No Vehicles"
    )

    const val XP_PER_LEVEL = 500
    val CLAN_MAX_MEMBER_OPTIONS = listOf(10, 25, 50, 100)
    const val DEFAULT_PAYOUT_MULTIPLIER = 1.8

    fun prizeFor(stake: Double, multiplier: Double = DEFAULT_PAYOUT_MULTIPLIER): Double {
        return ((stake * multiplier) * 100.0).roundToInt() / 100.0
    }

    fun clanLevel(xp: Int): Int = (xp.coerceAtLeast(0) / XP_PER_LEVEL) + 1

    fun clanXpIntoLevel(xp: Int): Int = xp.coerceAtLeast(0) % XP_PER_LEVEL

    fun clanXpPercent(xp: Int): Float = (clanXpIntoLevel(xp).toFloat() / XP_PER_LEVEL.toFloat()).coerceIn(0f, 1f)
}

data class LifecycleNotice(val isDanger: Boolean, val isWarn: Boolean, val text: String)

fun computePvpStage(
    status: String,
    roomSetAt: Long?,
    disputed: Boolean,
    scheduledAt: Long?
): PvpStage {
    return when {
        status == "cancelled" -> PvpStage.CANCELLED
        status == "refunded" -> PvpStage.REFUNDED
        status == "resolved" -> PvpStage.COMPLETED
        disputed -> PvpStage.DISPUTED
        status == "submitted" -> PvpStage.SUBMITTED
        status == "accepted" -> {
            if (roomSetAt == null) PvpStage.FULL
            else if (scheduledAt != null && scheduledAt <= System.currentTimeMillis()) PvpStage.LIVE
            else PvpStage.ROOM
        }
        else -> PvpStage.WAITING
    }
}

fun computeLifecycleNotice(
    status: String,
    scheduledAt: Long?,
    roomSetAt: Long?,
    roomDeadlineAt: Long?,
    cancelReason: String?,
    opponentId: String?,
    graceMinutes: Int = 5
): LifecycleNotice? {
    if (status == "cancelled" || status == "refunded") {
        val slots = (cancelReason ?: "").contains("slots", ignoreCase = true)
        return LifecycleNotice(
            isDanger = true,
            isWarn = false,
            text = if (slots) "Match Cancelled — Required Slots Not Filled" else "Match Cancelled — Full Refund"
        )
    }
    if (status != "open" && status != "accepted") return null
    if (roomSetAt != null) return null
    val now = System.currentTimeMillis()
    if (scheduledAt != null && now < scheduledAt) {
        return LifecycleNotice(isDanger = false, isWarn = false, text = "Waiting for Match Start")
    }
    if (opponentId == null) {
        return LifecycleNotice(isDanger = false, isWarn = true, text = "Waiting for an opponent to join")
    }
    val dl = roomDeadlineAt ?: scheduledAt?.plus(graceMinutes * 60_000L)
    if (dl != null && now >= dl - 60_000L) {
        return LifecycleNotice(
            isDanger = true,
            isWarn = false,
            text = "Room details not received yet. Match may be cancelled."
        )
    }
    return LifecycleNotice(isDanger = false, isWarn = true, text = "Waiting for Room Details")
}

object Formatters {
    private val inrFormat = NumberFormat.getNumberInstance(Locale("en", "IN")).apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 0
    }

    fun inr(amount: Double): String = "₹${inrFormat.format(amount)}"

    fun fmtDate(epochMs: Long?): String {
        if (epochMs == null || epochMs <= 0L) return ""
        val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale("en", "IN"))
        return sdf.format(Date(epochMs))
    }

    fun fmtRel(epochMs: Long?): String {
        if (epochMs == null || epochMs <= 0L) return ""
        val ms = epochMs - System.currentTimeMillis()
        val minutes = (abs(ms) / 60_000.0).roundToInt()
        if (minutes < 60) return if (ms >= 0) "in ${minutes}m" else "${minutes}m ago"
        val hours = (minutes / 60.0).roundToInt()
        if (hours < 24) return if (ms >= 0) "in ${hours}h" else "${hours}h ago"
        val days = (hours / 24.0).roundToInt()
        return if (ms >= 0) "in ${days}d" else "${days}d ago"
    }
}
