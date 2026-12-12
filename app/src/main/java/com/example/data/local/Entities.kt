package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class RoomConverters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromStringList(value: List<String>): String = json.encodeToString(value)

    @TypeConverter
    fun toStringList(value: String): List<String> = runCatching {
        json.decodeFromString<List<String>>(value)
    }.getOrDefault(emptyList())
}

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val id: String,
    val email: String,
    val passwordHash: String,
    val username: String,
    val ffIgn: String,
    val ffUid: String,
    val phone: String = "",
    val role: String = "USER",
    val walletBalance: Double = 0.0,
    val wagerRequired: Double = 0.0,
    val referralCode: String,
    val referredBy: String? = null,
    val currentStreak: Int = 1,
    val longestStreak: Int = 1,
    val lastStreakClaimEpochDay: Long = 0L,
    val kycStatus: String = "none", // none, pending, approved, rejected
    val suspended: Boolean = false,
    val totalWins: Int = 0,
    val totalKills: Int = 0,
    val totalEarnings: Double = 0.0,
    val matchesJoined: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tournaments")
data class TournamentEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val gameMode: String, // BR, CS, Lone Wolf
    val mode: String, // solo, duo, squad
    val map: String,
    val teamSize: Int,
    val revealMinutes: Int = 15,
    val matchTime: Long,
    val entryFee: Double,
    val totalPrize: Double,
    val perKillBonus: Double,
    val placementSummary: String,
    val status: String, // upcoming, live, completed, cancelled
    val maxSlots: Int,
    val filledSlots: Int,
    val roomId: String? = null,
    val roomPassword: String? = null,
    val roomRevealed: Boolean = false,
    val hostId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "participants")
data class ParticipantEntity(
    @PrimaryKey val id: String,
    val tournamentId: String,
    val userId: String,
    val ffIgn: String,
    val ffUid: String,
    val teamNumber: Int,
    val killsConfirmed: Int = 0,
    val claimedKills: Int? = null,
    val placement: Int? = null,
    val claimedPlacement: Int? = null,
    val resultScreenshotUri: String? = null,
    val resultSubmittedAt: Long? = null,
    val winningsEarned: Double = 0.0,
    val status: String = "joined", // joined, eliminated
    val disputeReason: String? = null,
    val disputeStatus: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "pvp_challenges")
data class PvpChallengeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val matchType: String, // 1v1, 2v2, 4v4
    val map: String,
    val rules: List<String>,
    val description: String = "",
    val betAmount: Double,
    val prizeAmount: Double,
    val status: String, // open, accepted, submitted, resolved, cancelled, refunded
    val challengerId: String,
    val challengerIgn: String,
    val opponentId: String? = null,
    val opponentIgn: String? = null,
    val winnerId: String? = null,
    val claimedWinnerId: String? = null,
    val claimedBy: String? = null,
    val challengerScreenshotUri: String? = null,
    val opponentScreenshotUri: String? = null,
    val roomId: String? = null,
    val roomPassword: String? = null,
    val roomSetAt: Long? = null,
    val scheduledAt: Long? = null,
    val roomDeadlineAt: Long? = null,
    val cancelReason: String? = null,
    val disputed: Boolean = false,
    val disputeReason: String? = null,
    val adminNote: String? = null,
    val resolvedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "clans")
data class ClanEntity(
    @PrimaryKey val id: String,
    val name: String,
    val tag: String,
    val description: String,
    val isPublic: Boolean = true,
    val maxMembers: Int = 25,
    val leaderId: String,
    val xp: Int = 0,
    val totalWins: Int = 0,
    val totalMatches: Int = 0,
    val suspended: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "clan_members")
data class ClanMemberEntity(
    @PrimaryKey val id: String,
    val clanId: String,
    val userId: String,
    val username: String,
    val ffIgn: String,
    val role: String = "member", // leader, co_leader, member
    val joinedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "clan_messages")
data class ClanMessageEntity(
    @PrimaryKey val id: String,
    val clanId: String,
    val userId: String,
    val senderName: String,
    val body: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "squads")
data class SquadEntity(
    @PrimaryKey val id: String,
    val name: String,
    val leaderId: String,
    val memberIgns: List<String>,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val type: String, // deposit, entry, winning, withdrawal, adjust, referral, streak, promo, refund, bonus
    val amount: Double,
    val balanceAfter: Double,
    val note: String,
    val refId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "deposit_requests")
data class DepositRequestEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val username: String,
    val baseAmount: Double,
    val uniqueAmount: Double,
    val uniqueCode: String,
    val transactionId: String,
    val screenshotUri: String? = null,
    val status: String = "pending", // pending, approved, rejected
    val rejectionReason: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "withdrawal_requests")
data class WithdrawalRequestEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val username: String,
    val amount: Double,
    val method: String, // upi, bank, gift_card
    val destinationLabel: String, // UPI ID, Masked Acct, or Gift Type
    val status: String = "pending", // pending, approved, rejected
    val rejectionReason: String? = null,
    val giftCardCode: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ff_id_listings")
data class FfIdListingEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val price: Double,
    val level: Int,
    val rank: String,
    val server: String,
    val loginType: String,
    val elitePass: Boolean,
    val firstOwner: Boolean,
    val featured: Boolean,
    val evoGuns: List<String>,
    val bundles: List<String>,
    val emotes: List<String>,
    val availability: String = "available", // available, sold
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ff_id_orders")
data class FfIdOrderEntity(
    @PrimaryKey val id: String,
    val listingId: String,
    val listingTitle: String,
    val buyerId: String,
    val buyerName: String,
    val pricePaid: Double,
    val status: String = "pending", // pending, delivered, refunded
    val adminNotes: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val userId: String, // or "ALL"
    val title: String,
    val body: String,
    val type: String, // deposit, withdrawal, match, win, admin, system, referral, streak, promo
    val read: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "kyc_submissions")
data class KycSubmissionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val username: String,
    val fullName: String,
    val aadhaarLast4: String,
    val panNo: String,
    val docUri: String? = null,
    val status: String = "pending", // pending, approved, rejected
    val reason: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "promo_codes")
data class PromoCodeEntity(
    @PrimaryKey val code: String,
    val type: String, // flat, percent
    val value: Double,
    val maxUses: Int,
    val usedCount: Int = 0,
    val active: Boolean = true
)

@Entity(tableName = "promo_redemptions")
data class PromoRedemptionEntity(
    @PrimaryKey val id: String,
    val code: String,
    val userId: String,
    val amountCredited: Double,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "support_messages")
data class SupportMessageEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val senderName: String,
    val senderRole: String, // user, admin
    val body: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val upiId: String = "fireedgex@upi",
    val upiPayeeName: String = "FireEdgeX Esports",
    val minDeposit: Double = 20.0,
    val maxDeposit: Double = 10000.0,
    val depositCashbackPercent: Double = 5.0,
    val withdrawalMin: Double = 50.0,
    val withdrawalMax: Double = 5000.0,
    val kycThreshold: Double = 500.0,
    val pvpEnabled: Boolean = true,
    val pvpMinBet: Double = 20.0,
    val pvpMaxBet: Double = 5000.0,
    val pvpPayoutMultiplier: Double = 1.8,
    val referralBonus: Double = 25.0,
    val streakReward: Double = 10.0,
    val announcementText: String = "Welcome to FireEdgeX! 5% Instant Bonus on every deposit + Daily Booyah Rooms Live.",
    val maintenanceMode: Boolean = false,
    val blockDeposits: Boolean = false,
    val blockWithdrawals: Boolean = false,
    val blockJoins: Boolean = false,
    val killSwitchMessage: String = ""
)
