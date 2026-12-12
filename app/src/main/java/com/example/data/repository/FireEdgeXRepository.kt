package com.example.data.repository

import com.example.data.local.*
import com.example.data.model.EsportsConstants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID
import kotlin.math.max
import kotlin.random.Random

class FireEdgeXRepository(private val dao: FireEdgeXDao) {

    private val _currentUserId = MutableStateFlow<String?>(null)
    val currentUserId: StateFlow<String?> = _currentUserId.asStateFlow()

    suspend fun ensureSeeded() {
        SeedData.seedIfEmpty(dao)
    }

    // Reactive Streams
    fun observeAllProfiles(): Flow<List<UserProfileEntity>> = dao.observeAllProfiles()
    fun observeProfile(userId: String): Flow<UserProfileEntity?> = dao.observeProfile(userId)
    fun observeTournaments(): Flow<List<TournamentEntity>> = dao.observeTournaments()
    fun observeTournament(id: String): Flow<TournamentEntity?> = dao.observeTournament(id)
    fun observeParticipantsForTournament(tid: String): Flow<List<ParticipantEntity>> = dao.observeParticipantsForTournament(tid)
    fun observeParticipantsForUser(uid: String): Flow<List<ParticipantEntity>> = dao.observeParticipantsForUser(uid)
    fun observeOpenTournamentDisputes(): Flow<List<ParticipantEntity>> = dao.observeOpenTournamentDisputes()
    fun observePvpChallenges(): Flow<List<PvpChallengeEntity>> = dao.observePvpChallenges()
    fun observePvpChallenge(id: String): Flow<PvpChallengeEntity?> = dao.observePvpChallenge(id)
    fun observeClans(): Flow<List<ClanEntity>> = dao.observeClans()
    fun observeClan(id: String): Flow<ClanEntity?> = dao.observeClan(id)
    fun observeAllClanMembers(): Flow<List<ClanMemberEntity>> = dao.observeAllClanMembers()
    fun observeClanMembers(clanId: String): Flow<List<ClanMemberEntity>> = dao.observeClanMembers(clanId)
    fun observeClanMessages(clanId: String): Flow<List<ClanMessageEntity>> = dao.observeClanMessages(clanId)
    fun observeSquads(): Flow<List<SquadEntity>> = dao.observeSquads()
    fun observeTransactions(uid: String): Flow<List<TransactionEntity>> = dao.observeTransactions(uid)
    fun observeUserDeposits(uid: String): Flow<List<DepositRequestEntity>> = dao.observeUserDeposits(uid)
    fun observeAllDeposits(): Flow<List<DepositRequestEntity>> = dao.observeAllDeposits()
    fun observeUserWithdrawals(uid: String): Flow<List<WithdrawalRequestEntity>> = dao.observeUserWithdrawals(uid)
    fun observeAllWithdrawals(): Flow<List<WithdrawalRequestEntity>> = dao.observeAllWithdrawals()
    fun observeStoreListings(): Flow<List<FfIdListingEntity>> = dao.observeStoreListings()
    fun observeStoreListing(id: String): Flow<FfIdListingEntity?> = dao.observeStoreListing(id)
    fun observeUserStoreOrders(uid: String): Flow<List<FfIdOrderEntity>> = dao.observeUserStoreOrders(uid)
    fun observeAllStoreOrders(): Flow<List<FfIdOrderEntity>> = dao.observeAllStoreOrders()
    fun observeNotifications(uid: String): Flow<List<NotificationEntity>> = dao.observeNotifications(uid)
    fun observeUserKyc(uid: String): Flow<KycSubmissionEntity?> = dao.observeUserKyc(uid)
    fun observeAllKyc(): Flow<List<KycSubmissionEntity>> = dao.observeAllKyc()
    fun observeSupportMessages(uid: String): Flow<List<SupportMessageEntity>> = dao.observeSupportMessages(uid)
    fun observeAllSupportMessages(): Flow<List<SupportMessageEntity>> = dao.observeAllSupportMessages()
    fun observeSettings(): Flow<AppSettingsEntity?> = dao.observeSettings()

    // Authentication
    suspend fun signIn(email: String, password: String): Result<UserProfileEntity> {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Email and password are required."))
        }
        val user = dao.getProfileByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("Account not found."))
        if (user.passwordHash != password) {
            return Result.failure(IllegalArgumentException("Invalid password."))
        }
        if (user.suspended) {
            return Result.failure(IllegalStateException("Account is suspended by admin."))
        }
        _currentUserId.value = user.id
        return Result.success(user)
    }

    suspend fun quickSwitchDemoAccount(userId: String): Result<UserProfileEntity> {
        val user = dao.getProfile(userId) ?: return Result.failure(IllegalStateException("Demo profile missing."))
        _currentUserId.value = user.id
        return Result.success(user)
    }

    suspend fun signInWithGoogle(email: String, displayName: String? = null): Result<UserProfileEntity> {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Select a valid Google account."))
        }
        val existing = dao.getProfileByEmail(cleanEmail)
        if (existing != null) {
            if (existing.suspended) {
                return Result.failure(IllegalStateException("Account is suspended by admin."))
            }
            _currentUserId.value = existing.id
            return Result.success(existing)
        }
        val baseName = (displayName?.takeIf { it.isNotBlank() } ?: cleanEmail.substringBefore("@"))
            .filter { it.isLetterOrDigit() || it == '_' }
            .ifBlank { "AvenixPlayer" }
        val uid = "u_${UUID.randomUUID().toString().take(8)}"
        val myRef = (baseName.uppercase().take(5) + Random.nextInt(10, 99))
        val newUser = UserProfileEntity(
            id = uid,
            email = cleanEmail,
            passwordHash = "google_oauth",
            username = baseName,
            ffIgn = "AX•${baseName.uppercase().take(7)}",
            ffUid = "${Random.nextInt(100000000, 999999999)}",
            role = "USER",
            walletBalance = 50.0,
            referralCode = myRef
        )
        dao.upsertProfile(newUser)
        dao.insertTransaction(
            TransactionEntity(
                id = newId("tx"),
                userId = uid,
                type = "bonus",
                amount = 50.0,
                balanceAfter = 50.0,
                note = "Google Welcome Bonus"
            )
        )
        _currentUserId.value = uid
        return Result.success(newUser)
    }

    suspend fun resetPassword(email: String, newPassword: String): Result<Unit> {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Enter a valid email address."))
        }
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("New password must be at least 6 characters."))
        }
        val user = dao.getProfileByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("No account found for $cleanEmail."))
        dao.upsertProfile(user.copy(passwordHash = newPassword))
        return Result.success(Unit)
    }

    suspend fun signUp(
        email: String,
        password: String,
        username: String,
        ffIgn: String,
        ffUid: String,
        referralCodeInput: String
    ): Result<UserProfileEntity> {
        if (email.isBlank() || !email.contains("@")) return Result.failure(IllegalArgumentException("Enter a valid email."))
        if (password.length < 6) return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        if (username.trim().length < 3) return Result.failure(IllegalArgumentException("Username must be at least 3 characters."))
        if (ffIgn.isBlank() || ffUid.length < 6) return Result.failure(IllegalArgumentException("Valid Free Fire IGN & UID required."))
        if (dao.getProfileByEmail(email.trim()) != null) {
            return Result.failure(IllegalArgumentException("An account with this email already exists."))
        }

        val uid = "u_${UUID.randomUUID().toString().take(8)}"
        val myRef = (username.filter { it.isLetterOrDigit() }.uppercase().take(5) + Random.nextInt(10, 99))
        val settings = dao.getSettings() ?: AppSettingsEntity()
        var startingBonus = 0.0
        var referrer: UserProfileEntity? = null

        if (referralCodeInput.isNotBlank()) {
            referrer = dao.getProfileByReferralCode(referralCodeInput.trim().uppercase())
            if (referrer != null) {
                startingBonus = settings.referralBonus
            }
        }

        val newUser = UserProfileEntity(
            id = uid,
            email = email.trim(),
            passwordHash = password,
            username = username.trim(),
            ffIgn = ffIgn.trim(),
            ffUid = ffUid.trim(),
            role = "USER",
            walletBalance = startingBonus,
            referralCode = myRef,
            referredBy = referrer?.id
        )
        dao.upsertProfile(newUser)

        if (referrer != null && startingBonus > 0.0) {
            dao.insertTransaction(
                TransactionEntity(
                    id = newId("tx"),
                    userId = uid,
                    type = "referral",
                    amount = startingBonus,
                    balanceAfter = startingBonus,
                    note = "Welcome referral bonus (${referrer.referralCode})"
                )
            )
            val refNewBal = referrer.walletBalance + startingBonus
            dao.upsertProfile(referrer.copy(walletBalance = refNewBal))
            dao.insertTransaction(
                TransactionEntity(
                    id = newId("tx"),
                    userId = referrer.id,
                    type = "referral",
                    amount = startingBonus,
                    balanceAfter = refNewBal,
                    note = "Referral reward for inviting ${newUser.username}"
                )
            )
        }
        dao.insertNotification(
            NotificationEntity(
                id = newId("n"),
                userId = uid,
                title = "Welcome to FireEdgeX!",
                body = "Your profile is ready. Join a Free Fire tournament or 1v1 PvP match to start earning.",
                type = "system"
            )
        )
        _currentUserId.value = uid
        return Result.success(newUser)
    }

    fun signOut() {
        _currentUserId.value = null
    }

    // Login Streak
    suspend fun claimLoginStreak(userId: String): Result<Double> {
        val user = dao.getProfile(userId) ?: return Result.failure(IllegalStateException("User not found"))
        val todayEpochDay = System.currentTimeMillis() / 86_400_000L
        if (user.lastStreakClaimEpochDay == todayEpochDay) {
            return Result.failure(IllegalStateException("Today's login streak reward already claimed."))
        }
        val settings = dao.getSettings() ?: AppSettingsEntity()
        val reward = settings.streakReward
        val nextStreak = if (user.lastStreakClaimEpochDay == todayEpochDay - 1L) user.currentStreak + 1 else 1
        val newBalance = user.walletBalance + reward
        dao.upsertProfile(
            user.copy(
                walletBalance = newBalance,
                currentStreak = nextStreak,
                longestStreak = max(user.longestStreak, nextStreak),
                lastStreakClaimEpochDay = todayEpochDay
            )
        )
        dao.insertTransaction(
            TransactionEntity(
                id = newId("tx"),
                userId = userId,
                type = "streak",
                amount = reward,
                balanceAfter = newBalance,
                note = "Day $nextStreak Login Streak Reward"
            )
        )
        return Result.success(reward)
    }

    // Tournaments
    suspend fun joinTournament(userId: String, tournamentId: String): Result<ParticipantEntity> {
        val settings = dao.getSettings() ?: AppSettingsEntity()
        if (settings.maintenanceMode || settings.blockJoins) {
            return Result.failure(IllegalStateException(settings.killSwitchMessage.ifBlank { "Match joins are temporarily paused." }))
        }
        val user = dao.getProfile(userId) ?: return Result.failure(IllegalStateException("Sign in first."))
        if (user.ffIgn.isBlank() || user.ffUid.isBlank()) {
            return Result.failure(IllegalStateException("Set your Free Fire IGN and UID in Profile first."))
        }
        val tournament = dao.getTournament(tournamentId) ?: return Result.failure(IllegalStateException("Tournament not found."))
        if (tournament.status != "upcoming" && tournament.status != "live") {
            return Result.failure(IllegalStateException("Tournament is no longer accepting entries."))
        }
        if (tournament.filledSlots >= tournament.maxSlots) {
            return Result.failure(IllegalStateException("All slots are filled."))
        }
        if (dao.getParticipant(tournamentId, userId) != null) {
            return Result.failure(IllegalStateException("You already joined this tournament."))
        }
        if (user.walletBalance < tournament.entryFee) {
            return Result.failure(IllegalStateException("Insufficient balance (${tournament.entryFee} required)."))
        }

        val newBalance = user.walletBalance - tournament.entryFee
        val newWager = max(0.0, user.wagerRequired - tournament.entryFee)
        dao.upsertProfile(
            user.copy(
                walletBalance = newBalance,
                wagerRequired = newWager,
                matchesJoined = user.matchesJoined + 1
            )
        )

        val nextSlot = tournament.filledSlots + 1
        dao.upsertTournament(tournament.copy(filledSlots = nextSlot))

        val participant = ParticipantEntity(
            id = newId("part"),
            tournamentId = tournamentId,
            userId = userId,
            ffIgn = user.ffIgn,
            ffUid = user.ffUid,
            teamNumber = nextSlot
        )
        dao.upsertParticipant(participant)

        if (tournament.entryFee > 0) {
            dao.insertTransaction(
                TransactionEntity(
                    id = newId("tx"),
                    userId = userId,
                    type = "entry",
                    amount = -tournament.entryFee,
                    balanceAfter = newBalance,
                    note = "Joined ${tournament.title}",
                    refId = tournamentId
                )
            )
        }
        dao.insertNotification(
            NotificationEntity(
                id = newId("n"),
                userId = userId,
                title = "Slot #$nextSlot Confirmed",
                body = "You are registered for ${tournament.title}. Room ID reveals ${tournament.revealMinutes}m before match.",
                type = "match"
            )
        )
        return Result.success(participant)
    }

    suspend fun submitTournamentResult(
        participantId: String,
        kills: Int,
        placement: Int,
        screenshotUri: String?
    ): Result<Unit> {
        val part = dao.getParticipantById(participantId)
            ?: return Result.failure(IllegalStateException("Registration not found."))
        dao.upsertParticipant(
            part.copy(
                claimedKills = kills.coerceAtLeast(0),
                claimedPlacement = placement.coerceAtLeast(1),
                resultScreenshotUri = screenshotUri,
                resultSubmittedAt = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    suspend fun raiseTournamentDispute(participantId: String, reason: String): Result<Unit> {
        if (reason.isBlank()) return Result.failure(IllegalArgumentException("Provide a dispute reason."))
        val part = dao.getParticipantById(participantId)
            ?: return Result.failure(IllegalStateException("Registration not found."))
        dao.upsertParticipant(
            part.copy(
                disputeReason = reason.trim(),
                disputeStatus = "open"
            )
        )
        return Result.success(Unit)
    }

    // PvP Challenges
    suspend fun createPvpChallenge(
        userId: String,
        title: String,
        matchType: String,
        map: String,
        stake: Double,
        rules: List<String>,
        description: String,
        minutesFromNow: Int
    ): Result<PvpChallengeEntity> {
        val settings = dao.getSettings() ?: AppSettingsEntity()
        if (!settings.pvpEnabled || settings.maintenanceMode || settings.blockJoins) {
            return Result.failure(IllegalStateException("PvP Arena is currently paused."))
        }
        if (stake < settings.pvpMinBet || stake > settings.pvpMaxBet) {
            return Result.failure(IllegalArgumentException("Stake must be between ₹${settings.pvpMinBet.toInt()} and ₹${settings.pvpMaxBet.toInt()}."))
        }
        val user = dao.getProfile(userId) ?: return Result.failure(IllegalStateException("Sign in first."))
        if (user.walletBalance < stake) {
            return Result.failure(IllegalStateException("Insufficient wallet balance."))
        }

        val newBal = user.walletBalance - stake
        dao.upsertProfile(
            user.copy(
                walletBalance = newBal,
                wagerRequired = max(0.0, user.wagerRequired - stake)
            )
        )

        val scheduledAt = System.currentTimeMillis() + minutesFromNow.coerceAtLeast(5) * 60_000L
        val prize = EsportsConstants.prizeFor(stake, settings.pvpPayoutMultiplier)
        val pvp = PvpChallengeEntity(
            id = newId("pvp"),
            title = title.ifBlank { "$matchType $map Challenge" },
            matchType = matchType,
            map = map,
            rules = rules,
            description = description.trim(),
            betAmount = stake,
            prizeAmount = prize,
            status = "open",
            challengerId = userId,
            challengerIgn = user.ffIgn,
            scheduledAt = scheduledAt,
            roomDeadlineAt = scheduledAt + 5 * 60_000L
        )
        dao.upsertPvpChallenge(pvp)
        dao.insertTransaction(
            TransactionEntity(
                id = newId("tx"),
                userId = userId,
                type = "entry",
                amount = -stake,
                balanceAfter = newBal,
                note = "Created PvP Challenge • ${pvp.title}",
                refId = pvp.id
            )
        )
        return Result.success(pvp)
    }

    suspend fun joinPvpChallenge(userId: String, pvpId: String): Result<PvpChallengeEntity> {
        val user = dao.getProfile(userId) ?: return Result.failure(IllegalStateException("Sign in first."))
        val pvp = dao.getPvpChallenge(pvpId) ?: return Result.failure(IllegalStateException("Challenge not found."))
        if (pvp.status != "open" || pvp.opponentId != null) {
            return Result.failure(IllegalStateException("Challenge already filled or closed."))
        }
        if (pvp.challengerId == userId) {
            return Result.failure(IllegalStateException("You cannot join your own challenge."))
        }
        if (user.walletBalance < pvp.betAmount) {
            return Result.failure(IllegalStateException("Insufficient balance for ₹${pvp.betAmount.toInt()} stake."))
        }

        val newBal = user.walletBalance - pvp.betAmount
        dao.upsertProfile(
            user.copy(
                walletBalance = newBal,
                wagerRequired = max(0.0, user.wagerRequired - pvp.betAmount)
            )
        )
        val updated = pvp.copy(
            opponentId = userId,
            opponentIgn = user.ffIgn,
            status = "accepted"
        )
        dao.upsertPvpChallenge(updated)
        dao.insertTransaction(
            TransactionEntity(
                id = newId("tx"),
                userId = userId,
                type = "entry",
                amount = -pvp.betAmount,
                balanceAfter = newBal,
                note = "Joined PvP • ${pvp.title}",
                refId = pvp.id
            )
        )
        dao.insertNotification(
            NotificationEntity(
                id = newId("n"),
                userId = pvp.challengerId,
                title = "Opponent Joined PvP!",
                body = "${user.ffIgn} accepted ${pvp.title}. Set your Room ID & Password.",
                type = "match"
            )
        )
        return Result.success(updated)
    }

    suspend fun setPvpRoom(userId: String, pvpId: String, roomId: String, password: String): Result<Unit> {
        if (roomId.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter both Room ID and Password."))
        }
        val pvp = dao.getPvpChallenge(pvpId) ?: return Result.failure(IllegalStateException("Challenge not found."))
        if (pvp.challengerId != userId) {
            return Result.failure(IllegalStateException("Only the challenger can set the room details."))
        }
        dao.upsertPvpChallenge(
            pvp.copy(
                roomId = roomId.trim(),
                roomPassword = password.trim(),
                roomSetAt = System.currentTimeMillis()
            )
        )
        pvp.opponentId?.let { oppId ->
            dao.insertNotification(
                NotificationEntity(
                    id = newId("n"),
                    userId = oppId,
                    title = "PvP Room Ready!",
                    body = "Room ID $roomId is live for ${pvp.title}.",
                    type = "match"
                )
            )
        }
        return Result.success(Unit)
    }

    suspend fun submitPvpResult(
        userId: String,
        pvpId: String,
        claimedWinnerId: String,
        screenshotUri: String?
    ): Result<Unit> {
        val pvp = dao.getPvpChallenge(pvpId) ?: return Result.failure(IllegalStateException("Challenge not found."))
        val isChallenger = pvp.challengerId == userId
        val isOpponent = pvp.opponentId == userId
        if (!isChallenger && !isOpponent) return Result.failure(IllegalStateException("Not a participant."))

        dao.upsertPvpChallenge(
            pvp.copy(
                status = "submitted",
                claimedWinnerId = claimedWinnerId,
                claimedBy = userId,
                challengerScreenshotUri = if (isChallenger) screenshotUri else pvp.challengerScreenshotUri,
                opponentScreenshotUri = if (isOpponent) screenshotUri else pvp.opponentScreenshotUri
            )
        )
        return Result.success(Unit)
    }

    suspend fun acceptPvpResult(userId: String, pvpId: String): Result<Unit> {
        val pvp = dao.getPvpChallenge(pvpId) ?: return Result.failure(IllegalStateException("Challenge not found."))
        val winnerId = pvp.claimedWinnerId ?: return Result.failure(IllegalStateException("No winner claim yet."))
        if (pvp.claimedBy == userId) {
            return Result.failure(IllegalStateException("Waiting for opponent to confirm your claim."))
        }
        awardPvpWinnerInternal(pvp, winnerId, "Opponent accepted result")
        return Result.success(Unit)
    }

    suspend fun raisePvpDispute(pvpId: String, reason: String): Result<Unit> {
        if (reason.isBlank()) return Result.failure(IllegalArgumentException("Enter dispute details."))
        val pvp = dao.getPvpChallenge(pvpId) ?: return Result.failure(IllegalStateException("Challenge not found."))
        dao.upsertPvpChallenge(pvp.copy(disputed = true, disputeReason = reason.trim()))
        return Result.success(Unit)
    }

    suspend fun cancelPvpAndRefund(userId: String, pvpId: String): Result<Unit> {
        val pvp = dao.getPvpChallenge(pvpId) ?: return Result.failure(IllegalStateException("Challenge not found."))
        if (pvp.challengerId != userId && dao.getProfile(userId)?.role == "USER") {
            return Result.failure(IllegalStateException("Only challenger or staff can cancel."))
        }
        if (pvp.status == "resolved" || pvp.status == "cancelled" || pvp.status == "refunded") {
            return Result.failure(IllegalStateException("Match already finalized."))
        }
        refundPlayer(pvp.challengerId, pvp.betAmount, "PvP Cancelled Refund • ${pvp.title}", pvp.id)
        pvp.opponentId?.let { opp ->
            refundPlayer(opp, pvp.betAmount, "PvP Cancelled Refund • ${pvp.title}", pvp.id)
        }
        dao.upsertPvpChallenge(pvp.copy(status = "refunded", cancelReason = "Cancelled & refunded"))
        return Result.success(Unit)
    }

    private suspend fun awardPvpWinnerInternal(pvp: PvpChallengeEntity, winnerId: String, note: String) {
        val winner = dao.getProfile(winnerId) ?: return
        val newBal = winner.walletBalance + pvp.prizeAmount
        dao.upsertProfile(
            winner.copy(
                walletBalance = newBal,
                totalWins = winner.totalWins + 1,
                totalEarnings = winner.totalEarnings + pvp.prizeAmount
            )
        )
        dao.insertTransaction(
            TransactionEntity(
                id = newId("tx"),
                userId = winnerId,
                type = "winning",
                amount = pvp.prizeAmount,
                balanceAfter = newBal,
                note = "PvP Win • ${pvp.title}",
                refId = pvp.id
            )
        )
        dao.upsertPvpChallenge(
            pvp.copy(
                status = "resolved",
                winnerId = winnerId,
                disputed = false,
                adminNote = note,
                resolvedAt = System.currentTimeMillis()
            )
        )
        dao.insertNotification(
            NotificationEntity(
                id = newId("n"),
                userId = winnerId,
                title = "PvP Victory: ₹${pvp.prizeAmount.toInt()}!",
                body = "You won ${pvp.title}. Winnings credited to your wallet.",
                type = "win"
            )
        )
    }

    // Clans & Squads
    suspend fun createClan(
        userId: String,
        name: String,
        tag: String,
        description: String,
        maxMembers: Int,
        isPublic: Boolean
    ): Result<ClanEntity> {
        if (name.trim().length < 3) return Result.failure(IllegalArgumentException("Clan name too short."))
        val cleanTag = tag.trim().uppercase().filter { it.isLetterOrDigit() }
        if (cleanTag.length !in 2..5) return Result.failure(IllegalArgumentException("Clan tag must be 2-5 characters."))
        val user = dao.getProfile(userId) ?: return Result.failure(IllegalStateException("Sign in required."))

        val clan = ClanEntity(
            id = newId("clan"),
            name = name.trim(),
            tag = cleanTag,
            description = description.trim(),
            isPublic = isPublic,
            maxMembers = maxMembers,
            leaderId = userId,
            xp = 100
        )
        dao.upsertClan(clan)
        dao.upsertClanMember(
            ClanMemberEntity(
                id = newId("cm"),
                clanId = clan.id,
                userId = userId,
                username = user.username,
                ffIgn = user.ffIgn,
                role = "leader"
            )
        )
        dao.insertClanMessage(
            ClanMessageEntity(
                id = newId("cmsg"),
                clanId = clan.id,
                userId = userId,
                senderName = user.username,
                body = "Clan [${clan.tag}] ${clan.name} founded! Welcome to the roster."
            )
        )
        return Result.success(clan)
    }

    suspend fun joinClan(userId: String, clanId: String): Result<Unit> {
        val user = dao.getProfile(userId) ?: return Result.failure(IllegalStateException("Sign in first."))
        val clan = dao.getClan(clanId) ?: return Result.failure(IllegalStateException("Clan not found."))
        if (dao.getClanMember(clanId, userId) != null) {
            return Result.failure(IllegalStateException("Already a member of this clan."))
        }
        dao.upsertClanMember(
            ClanMemberEntity(
                id = newId("cm"),
                clanId = clanId,
                userId = userId,
                username = user.username,
                ffIgn = user.ffIgn,
                role = "member"
            )
        )
        return Result.success(Unit)
    }

    suspend fun leaveClan(userId: String, clanId: String): Result<Unit> {
        val member = dao.getClanMember(clanId, userId)
            ?: return Result.failure(IllegalStateException("Not a member."))
        if (member.role == "leader") {
            return Result.failure(IllegalStateException("Leaders cannot leave without transferring leadership."))
        }
        dao.deleteClanMember(clanId, userId)
        return Result.success(Unit)
    }

    suspend fun toggleClanCoLeader(actorId: String, clanId: String, targetUserId: String): Result<Unit> {
        val actor = dao.getClanMember(clanId, actorId)
        if (actor?.role != "leader") return Result.failure(IllegalStateException("Only the Clan Leader can promote/demote."))
        val target = dao.getClanMember(clanId, targetUserId) ?: return Result.failure(IllegalStateException("Member not found."))
        if (target.role == "leader") return Result.failure(IllegalStateException("Cannot change leader role."))
        val nextRole = if (target.role == "co_leader") "member" else "co_leader"
        dao.upsertClanMember(target.copy(role = nextRole))
        return Result.success(Unit)
    }

    suspend fun kickClanMember(actorId: String, clanId: String, targetUserId: String): Result<Unit> {
        val actor = dao.getClanMember(clanId, actorId)
        if (actor?.role != "leader" && actor?.role != "co_leader") {
            return Result.failure(IllegalStateException("Only Leader or Co-Leader can kick members."))
        }
        val target = dao.getClanMember(clanId, targetUserId) ?: return Result.failure(IllegalStateException("Member not found."))
        if (target.role == "leader") return Result.failure(IllegalStateException("Cannot kick the leader."))
        dao.deleteClanMember(clanId, targetUserId)
        return Result.success(Unit)
    }

    suspend fun sendClanMessage(userId: String, clanId: String, body: String): Result<Unit> {
        if (body.isBlank()) return Result.failure(IllegalArgumentException("Message cannot be empty."))
        val user = dao.getProfile(userId) ?: return Result.failure(IllegalStateException("Sign in required."))
        dao.insertClanMessage(
            ClanMessageEntity(
                id = newId("cmsg"),
                clanId = clanId,
                userId = userId,
                senderName = user.username,
                body = body.trim()
            )
        )
        return Result.success(Unit)
    }

    suspend fun createSquad(userId: String, name: String, igns: List<String>): Result<Unit> {
        if (name.isBlank()) return Result.failure(IllegalArgumentException("Enter a squad name."))
        val cleaned = igns.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleaned.isEmpty()) return Result.failure(IllegalArgumentException("Add at least 1 player IGN."))
        dao.upsertSquad(
            SquadEntity(
                id = newId("sq"),
                name = name.trim(),
                leaderId = userId,
                memberIgns = cleaned
            )
        )
        return Result.success(Unit)
    }

    // Wallet: Deposits, Withdrawals, Promos
    suspend fun submitDepositRequest(
        userId: String,
        amount: Double,
        transactionId: String,
        screenshotUri: String?
    ): Result<DepositRequestEntity> {
        val settings = dao.getSettings() ?: AppSettingsEntity()
        if (settings.maintenanceMode || settings.blockDeposits) {
            return Result.failure(IllegalStateException("Deposits are temporarily paused."))
        }
        if (amount < settings.minDeposit || amount > settings.maxDeposit) {
            return Result.failure(IllegalArgumentException("Deposit must be between ₹${settings.minDeposit.toInt()} and ₹${settings.maxDeposit.toInt()}."))
        }
        if (transactionId.trim().length < 6) {
            return Result.failure(IllegalArgumentException("Enter a valid UPI UTR / Transaction ID."))
        }
        val user = dao.getProfile(userId) ?: return Result.failure(IllegalStateException("Sign in first."))
        val codeSuffix = Random.nextInt(11, 99)
        val req = DepositRequestEntity(
            id = newId("dep"),
            userId = userId,
            username = user.username,
            baseAmount = amount,
            uniqueAmount = amount + codeSuffix / 100.0,
            uniqueCode = "FX$codeSuffix",
            transactionId = transactionId.trim(),
            screenshotUri = screenshotUri,
            status = "pending"
        )
        dao.upsertDepositRequest(req)
        return Result.success(req)
    }

    suspend fun submitWithdrawalRequest(
        userId: String,
        amount: Double,
        method: String,
        destinationLabel: String
    ): Result<WithdrawalRequestEntity> {
        val settings = dao.getSettings() ?: AppSettingsEntity()
        if (settings.maintenanceMode || settings.blockWithdrawals) {
            return Result.failure(IllegalStateException("Withdrawals are temporarily paused."))
        }
        val user = dao.getProfile(userId) ?: return Result.failure(IllegalStateException("Sign in first."))
        if (amount < settings.withdrawalMin || amount > settings.withdrawalMax) {
            return Result.failure(IllegalArgumentException("Withdrawal must be between ₹${settings.withdrawalMin.toInt()} and ₹${settings.withdrawalMax.toInt()}."))
        }
        if (amount >= settings.kycThreshold && user.kycStatus != "approved") {
            return Result.failure(IllegalStateException("KYC verification required for withdrawals of ₹${settings.kycThreshold.toInt()} or more."))
        }
        if (user.wagerRequired > 0.0) {
            return Result.failure(IllegalStateException("Playthrough remaining: wager ₹${user.wagerRequired.toInt()} more in matches before withdrawing."))
        }
        if (user.walletBalance < amount) {
            return Result.failure(IllegalStateException("Insufficient wallet balance."))
        }
        if (destinationLabel.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter payout destination details."))
        }

        val newBal = user.walletBalance - amount
        dao.upsertProfile(user.copy(walletBalance = newBal))
        val req = WithdrawalRequestEntity(
            id = newId("wd"),
            userId = userId,
            username = user.username,
            amount = amount,
            method = method,
            destinationLabel = destinationLabel.trim(),
            status = "pending"
        )
        dao.upsertWithdrawalRequest(req)
        dao.insertTransaction(
            TransactionEntity(
                id = newId("tx"),
                userId = userId,
                type = "withdrawal",
                amount = -amount,
                balanceAfter = newBal,
                note = "Withdrawal requested (${method.uppercase()} • ${destinationLabel.trim()})",
                refId = req.id
            )
        )
        return Result.success(req)
    }

    suspend fun redeemPromoCode(userId: String, codeInput: String): Result<Double> {
        val clean = codeInput.trim().uppercase()
        if (clean.isBlank()) return Result.failure(IllegalArgumentException("Enter a promo code."))
        val promo = dao.getPromoCode(clean) ?: return Result.failure(IllegalArgumentException("Invalid promo code."))
        if (!promo.active || promo.usedCount >= promo.maxUses) {
            return Result.failure(IllegalStateException("Promo code has expired or reached its limit."))
        }
        if (dao.getPromoRedemption(promo.code, userId) != null) {
            return Result.failure(IllegalStateException("You already redeemed ${promo.code}."))
        }
        val user = dao.getProfile(userId) ?: return Result.failure(IllegalStateException("Sign in required."))
        val credit = promo.value
        val newBal = user.walletBalance + credit
        dao.upsertProfile(user.copy(walletBalance = newBal, wagerRequired = user.wagerRequired + credit))
        dao.upsertPromoCode(promo.copy(usedCount = promo.usedCount + 1))
        dao.insertPromoRedemption(PromoRedemptionEntity(newId("pr"), promo.code, userId, credit))
        dao.insertTransaction(
            TransactionEntity(
                id = newId("tx"),
                userId = userId,
                type = "promo",
                amount = credit,
                balanceAfter = newBal,
                note = "Promo Redeemed: ${promo.code}"
            )
        )
        return Result.success(credit)
    }

    // FF ID Store
    suspend fun purchaseFfId(userId: String, listingId: String): Result<FfIdOrderEntity> {
        val user = dao.getProfile(userId) ?: return Result.failure(IllegalStateException("Sign in first."))
        val listing = dao.getStoreListing(listingId) ?: return Result.failure(IllegalStateException("Listing not found."))
        if (listing.availability != "available") {
            return Result.failure(IllegalStateException("This FF ID has already been sold."))
        }
        if (user.walletBalance < listing.price) {
            return Result.failure(IllegalStateException("Insufficient balance (₹${listing.price.toInt()} required)."))
        }

        val newBal = user.walletBalance - listing.price
        dao.upsertProfile(user.copy(walletBalance = newBal))
        dao.upsertStoreListing(listing.copy(availability = "sold"))
        val order = FfIdOrderEntity(
            id = newId("ord"),
            listingId = listing.id,
            listingTitle = listing.title,
            buyerId = userId,
            buyerName = user.username,
            pricePaid = listing.price,
            status = "pending",
            adminNotes = "Escrow hold active. Admin will deliver login credentials shortly."
        )
        dao.upsertStoreOrder(order)
        dao.insertTransaction(
            TransactionEntity(
                id = newId("tx"),
                userId = userId,
                type = "entry",
                amount = -listing.price,
                balanceAfter = newBal,
                note = "Purchased FF ID: ${listing.title}",
                refId = order.id
            )
        )
        return Result.success(order)
    }

    // Profile, KYC & Support
    suspend fun updateProfile(userId: String, username: String, ffIgn: String, ffUid: String, phone: String): Result<Unit> {
        if (username.trim().length < 3) return Result.failure(IllegalArgumentException("Username min 3 chars."))
        if (ffIgn.isBlank() || ffUid.length < 6) return Result.failure(IllegalArgumentException("Enter valid FF IGN & UID."))
        val user = dao.getProfile(userId) ?: return Result.failure(IllegalStateException("User not found."))
        dao.upsertProfile(
            user.copy(
                username = username.trim(),
                ffIgn = ffIgn.trim(),
                ffUid = ffUid.trim(),
                phone = phone.trim()
            )
        )
        return Result.success(Unit)
    }

    suspend fun submitKyc(userId: String, fullName: String, aadhaarLast4: String, panNo: String, docUri: String?): Result<Unit> {
        if (fullName.trim().length < 3) return Result.failure(IllegalArgumentException("Enter full legal name."))
        if (aadhaarLast4.length != 4 || !aadhaarLast4.all { it.isDigit() }) {
            return Result.failure(IllegalArgumentException("Enter last 4 digits of Aadhaar."))
        }
        val user = dao.getProfile(userId) ?: return Result.failure(IllegalStateException("Sign in required."))
        dao.upsertKyc(
            KycSubmissionEntity(
                id = newId("kyc"),
                userId = userId,
                username = user.username,
                fullName = fullName.trim(),
                aadhaarLast4 = aadhaarLast4,
                panNo = panNo.trim().uppercase(),
                docUri = docUri,
                status = "pending"
            )
        )
        dao.upsertProfile(user.copy(kycStatus = "pending"))
        return Result.success(Unit)
    }

    suspend fun markAllNotificationsRead(userId: String) {
        dao.markAllNotificationsRead(userId)
    }

    suspend fun sendSupportMessage(userId: String, body: String, asAdmin: Boolean = false): Result<Unit> {
        if (body.isBlank()) return Result.failure(IllegalArgumentException("Message cannot be empty."))
        val user = dao.getProfile(userId) ?: return Result.failure(IllegalStateException("User not found."))
        dao.insertSupportMessage(
            SupportMessageEntity(
                id = newId("sup"),
                userId = userId,
                senderName = if (asAdmin) "FireEdgeX Support" else user.username,
                senderRole = if (asAdmin) "admin" else "user",
                body = body.trim()
            )
        )
        return Result.success(Unit)
    }

    // ================= ADMIN / STAFF OPERATIONS =================
    suspend fun adminCreateTournament(
        hostId: String,
        title: String,
        gameMode: String,
        mode: String,
        map: String,
        entryFee: Double,
        totalPrize: Double,
        perKillBonus: Double,
        maxSlots: Int,
        minutesFromNow: Int
    ): Result<TournamentEntity> {
        if (title.isBlank()) return Result.failure(IllegalArgumentException("Title required."))
        val teamSize = when (mode) {
            "duo" -> 2
            "squad" -> 4
            else -> 1
        }
        val t = TournamentEntity(
            id = newId("t"),
            title = title.trim(),
            description = "$gameMode $mode tournament on $map. Verified host lobby.",
            gameMode = gameMode,
            mode = mode,
            map = map,
            teamSize = teamSize,
            matchTime = System.currentTimeMillis() + minutesFromNow.coerceAtLeast(10) * 60_000L,
            entryFee = entryFee,
            totalPrize = totalPrize,
            perKillBonus = perKillBonus,
            placementSummary = "1st ₹${(totalPrize * 0.5).toInt()} • 2nd ₹${(totalPrize * 0.25).toInt()} • Per Kill ₹${perKillBonus.toInt()}",
            status = "upcoming",
            maxSlots = maxSlots.coerceIn(2, 100),
            filledSlots = 0,
            hostId = hostId
        )
        dao.upsertTournament(t)
        return Result.success(t)
    }

    suspend fun adminBroadcastRoom(tournamentId: String, roomId: String, roomPass: String): Result<Unit> {
        if (roomId.isBlank() || roomPass.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter Room ID and Password."))
        }
        val t = dao.getTournament(tournamentId) ?: return Result.failure(IllegalStateException("Tournament not found."))
        dao.upsertTournament(
            t.copy(
                roomId = roomId.trim(),
                roomPassword = roomPass.trim(),
                roomRevealed = true,
                status = "live"
            )
        )
        dao.insertNotification(
            NotificationEntity(
                id = newId("n"),
                userId = "ALL",
                title = "Room Live: ${t.title}",
                body = "Room ID & Password are now revealed for registered players!",
                type = "match"
            )
        )
        return Result.success(Unit)
    }

    suspend fun adminCompleteTournamentAndPayout(tournamentId: String): Result<Unit> {
        val t = dao.getTournament(tournamentId) ?: return Result.failure(IllegalStateException("Tournament not found."))
        if (t.status == "completed" || t.status == "cancelled") {
            return Result.failure(IllegalStateException("Tournament already finalized."))
        }
        val parts = dao.getParticipantsForTournamentOnce(tournamentId)
        parts.forEachIndexed { idx, p ->
            val kills = p.claimedKills ?: if (idx == 0) 5 else 2
            val placement = p.claimedPlacement ?: (idx + 1)
            val placementReward = when (placement) {
                1 -> t.totalPrize * 0.4
                2 -> t.totalPrize * 0.2
                3 -> t.totalPrize * 0.1
                else -> 0.0
            }
            val earned = placementReward + (kills * t.perKillBonus)
            if (earned > 0) {
                val u = dao.getProfile(p.userId)
                if (u != null) {
                    val bal = u.walletBalance + earned
                    dao.upsertProfile(
                        u.copy(
                            walletBalance = bal,
                            totalWins = u.totalWins + if (placement == 1) 1 else 0,
                            totalKills = u.totalKills + kills,
                            totalEarnings = u.totalEarnings + earned
                        )
                    )
                    dao.insertTransaction(
                        TransactionEntity(
                            id = newId("tx"),
                            userId = u.id,
                            type = "winning",
                            amount = earned,
                            balanceAfter = bal,
                            note = "#$placement + $kills Kills • ${t.title}",
                            refId = t.id
                        )
                    )
                }
            }
            dao.upsertParticipant(p.copy(killsConfirmed = kills, placement = placement, winningsEarned = earned))
        }
        dao.upsertTournament(t.copy(status = "completed"))
        return Result.success(Unit)
    }

    suspend fun adminCancelTournamentAndRefund(tournamentId: String): Result<Unit> {
        val t = dao.getTournament(tournamentId) ?: return Result.failure(IllegalStateException("Tournament not found."))
        if (t.status == "completed" || t.status == "cancelled") {
            return Result.failure(IllegalStateException("Already finalized."))
        }
        val parts = dao.getParticipantsForTournamentOnce(tournamentId)
        if (t.entryFee > 0) {
            parts.forEach { p ->
                refundPlayer(p.userId, t.entryFee, "Tournament Cancelled Refund • ${t.title}", t.id)
            }
        }
        dao.upsertTournament(t.copy(status = "cancelled"))
        return Result.success(Unit)
    }

    suspend fun adminReviewDeposit(depositId: String, approve: Boolean, reason: String = ""): Result<Unit> {
        val dep = dao.getDepositRequest(depositId) ?: return Result.failure(IllegalStateException("Request not found."))
        if (dep.status != "pending") return Result.failure(IllegalStateException("Already reviewed."))
        val settings = dao.getSettings() ?: AppSettingsEntity()
        if (approve) {
            val user = dao.getProfile(dep.userId) ?: return Result.failure(IllegalStateException("User not found."))
            val bonus = (dep.baseAmount * settings.depositCashbackPercent) / 100.0
            val afterDep = user.walletBalance + dep.baseAmount
            val finalBal = afterDep + bonus
            dao.upsertProfile(user.copy(walletBalance = finalBal, wagerRequired = user.wagerRequired + dep.baseAmount))
            dao.upsertDepositRequest(dep.copy(status = "approved"))
            dao.insertTransaction(
                TransactionEntity(
                    id = newId("tx"),
                    userId = dep.userId,
                    type = "deposit",
                    amount = dep.baseAmount,
                    balanceAfter = afterDep,
                    note = "UPI Deposit Approved (${dep.transactionId})",
                    refId = dep.id
                )
            )
            if (bonus > 0) {
                dao.insertTransaction(
                    TransactionEntity(
                        id = newId("tx"),
                        userId = dep.userId,
                        type = "bonus",
                        amount = bonus,
                        balanceAfter = finalBal,
                        note = "${settings.depositCashbackPercent.toInt()}% Deposit Bonus",
                        refId = dep.id
                    )
                )
            }
            dao.insertNotification(
                NotificationEntity(
                    id = newId("n"),
                    userId = dep.userId,
                    title = "Deposit Approved: ₹${dep.baseAmount.toInt()}",
                    body = "Credited to your wallet with ₹${bonus.toInt()} bonus.",
                    type = "deposit"
                )
            )
        } else {
            dao.upsertDepositRequest(dep.copy(status = "rejected", rejectionReason = reason.ifBlank { "Transaction not verified." }))
        }
        return Result.success(Unit)
    }

    suspend fun adminReviewWithdrawal(withdrawalId: String, approve: Boolean, reason: String = ""): Result<Unit> {
        val wd = dao.getWithdrawalRequest(withdrawalId) ?: return Result.failure(IllegalStateException("Request not found."))
        if (wd.status != "pending") return Result.failure(IllegalStateException("Already reviewed."))
        if (approve) {
            dao.upsertWithdrawalRequest(
                wd.copy(
                    status = "approved",
                    giftCardCode = if (wd.method == "gift_card") "PLAY-${Random.nextInt(1000, 9999)}-FFX" else null
                )
            )
            dao.insertNotification(
                NotificationEntity(
                    id = newId("n"),
                    userId = wd.userId,
                    title = "Withdrawal Approved: ₹${wd.amount.toInt()}",
                    body = "Sent via ${wd.method.uppercase()} to ${wd.destinationLabel}.",
                    type = "withdrawal"
                )
            )
        } else {
            dao.upsertWithdrawalRequest(wd.copy(status = "rejected", rejectionReason = reason.ifBlank { "Details mismatch." }))
            refundPlayer(wd.userId, wd.amount, "Withdrawal Rejected Refund", wd.id)
        }
        return Result.success(Unit)
    }

    suspend fun adminReviewKyc(kycId: String, approve: Boolean, reason: String = ""): Result<Unit> {
        val kyc = dao.getKycById(kycId) ?: return Result.failure(IllegalStateException("KYC not found."))
        val status = if (approve) "approved" else "rejected"
        dao.upsertKyc(kyc.copy(status = status, reason = reason.ifBlank { null }))
        dao.getProfile(kyc.userId)?.let { u ->
            dao.upsertProfile(u.copy(kycStatus = status))
        }
        return Result.success(Unit)
    }

    suspend fun adminResolvePvpDispute(pvpId: String, winnerId: String, note: String): Result<Unit> {
        val pvp = dao.getPvpChallenge(pvpId) ?: return Result.failure(IllegalStateException("PvP not found."))
        awardPvpWinnerInternal(pvp, winnerId, note.ifBlank { "Resolved by Staff/Admin" })
        return Result.success(Unit)
    }

    suspend fun adminMarkStoreOrderDelivered(orderId: String, credentialsNote: String): Result<Unit> {
        val order = dao.getStoreOrder(orderId) ?: return Result.failure(IllegalStateException("Order not found."))
        dao.upsertStoreOrder(
            order.copy(
                status = "delivered",
                adminNotes = credentialsNote.ifBlank { "Credentials delivered via secure support." }
            )
        )
        dao.insertNotification(
            NotificationEntity(
                id = newId("n"),
                userId = order.buyerId,
                title = "FF ID Order Delivered!",
                body = "${order.listingTitle} credentials are now visible in Store -> Orders.",
                type = "admin"
            )
        )
        return Result.success(Unit)
    }

    suspend fun adminCreateStoreListing(
        title: String,
        price: Double,
        level: Int,
        rank: String,
        server: String,
        loginType: String,
        evoGunsCsv: String
    ): Result<Unit> {
        if (title.isBlank() || price <= 0) return Result.failure(IllegalArgumentException("Title and price required."))
        val guns = evoGunsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        dao.upsertStoreListing(
            FfIdListingEntity(
                id = newId("ff"),
                title = title.trim(),
                description = "Admin-verified Free Fire account listing.",
                price = price,
                level = level.coerceIn(1, 100),
                rank = rank.ifBlank { "Heroic" },
                server = server.ifBlank { "India" },
                loginType = loginType.ifBlank { "Google" },
                elitePass = true,
                firstOwner = true,
                featured = true,
                evoGuns = guns.ifEmpty { listOf("AK47 Draco") },
                bundles = listOf("Verified Vault"),
                emotes = listOf("Booyah!")
            )
        )
        return Result.success(Unit)
    }

    suspend fun adminUpdateSettings(updated: AppSettingsEntity) {
        dao.upsertSettings(updated)
    }

    suspend fun adminSendBroadcast(title: String, body: String): Result<Unit> {
        if (title.isBlank() || body.isBlank()) return Result.failure(IllegalArgumentException("Title and message required."))
        dao.insertNotification(
            NotificationEntity(
                id = newId("n"),
                userId = "ALL",
                title = title.trim(),
                body = body.trim(),
                type = "admin"
            )
        )
        return Result.success(Unit)
    }

    private suspend fun refundPlayer(userId: String, amount: Double, note: String, refId: String) {
        if (amount <= 0.0) return
        val user = dao.getProfile(userId) ?: return
        val newBal = user.walletBalance + amount
        dao.upsertProfile(user.copy(walletBalance = newBal))
        dao.insertTransaction(
            TransactionEntity(
                id = newId("tx"),
                userId = userId,
                type = "refund",
                amount = amount,
                balanceAfter = newBal,
                note = note,
                refId = refId
            )
        )
        dao.insertNotification(
            NotificationEntity(
                id = newId("n"),
                userId = userId,
                title = "Refund Credited: ₹${amount.toInt()}",
                body = note,
                type = "deposit"
            )
        )
    }

    private fun newId(prefix: String): String = "${prefix}_${UUID.randomUUID().toString().take(8)}"
}
