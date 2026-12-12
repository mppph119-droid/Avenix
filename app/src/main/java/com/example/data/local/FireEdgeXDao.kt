package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FireEdgeXDao {
    // Profiles
    @Query("SELECT * FROM user_profiles ORDER BY totalEarnings DESC")
    fun observeAllProfiles(): Flow<List<UserProfileEntity>>

    @Query("SELECT * FROM user_profiles WHERE id = :id LIMIT 1")
    fun observeProfile(id: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE id = :id LIMIT 1")
    suspend fun getProfile(id: String): UserProfileEntity?

    @Query("SELECT * FROM user_profiles WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getProfileByEmail(email: String): UserProfileEntity?

    @Query("SELECT * FROM user_profiles WHERE referralCode = :code LIMIT 1")
    suspend fun getProfileByReferralCode(code: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    // Tournaments & Participants
    @Query("SELECT * FROM tournaments ORDER BY matchTime ASC")
    fun observeTournaments(): Flow<List<TournamentEntity>>

    @Query("SELECT * FROM tournaments WHERE id = :id LIMIT 1")
    fun observeTournament(id: String): Flow<TournamentEntity?>

    @Query("SELECT * FROM tournaments WHERE id = :id LIMIT 1")
    suspend fun getTournament(id: String): TournamentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTournament(tournament: TournamentEntity)

    @Query("SELECT * FROM participants WHERE tournamentId = :tournamentId ORDER BY teamNumber ASC, createdAt ASC")
    fun observeParticipantsForTournament(tournamentId: String): Flow<List<ParticipantEntity>>

    @Query("SELECT * FROM participants WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeParticipantsForUser(userId: String): Flow<List<ParticipantEntity>>

    @Query("SELECT * FROM participants WHERE tournamentId = :tournamentId AND userId = :userId LIMIT 1")
    suspend fun getParticipant(tournamentId: String, userId: String): ParticipantEntity?

    @Query("SELECT * FROM participants WHERE id = :id LIMIT 1")
    suspend fun getParticipantById(id: String): ParticipantEntity?

    @Query("SELECT * FROM participants WHERE tournamentId = :tournamentId")
    suspend fun getParticipantsForTournamentOnce(tournamentId: String): List<ParticipantEntity>

    @Query("SELECT * FROM participants WHERE disputeStatus = 'open'")
    fun observeOpenTournamentDisputes(): Flow<List<ParticipantEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertParticipant(participant: ParticipantEntity)

    // PvP Challenges
    @Query("SELECT * FROM pvp_challenges ORDER BY createdAt DESC")
    fun observePvpChallenges(): Flow<List<PvpChallengeEntity>>

    @Query("SELECT * FROM pvp_challenges WHERE id = :id LIMIT 1")
    fun observePvpChallenge(id: String): Flow<PvpChallengeEntity?>

    @Query("SELECT * FROM pvp_challenges WHERE id = :id LIMIT 1")
    suspend fun getPvpChallenge(id: String): PvpChallengeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPvpChallenge(challenge: PvpChallengeEntity)

    // Clans, Members, Messages & Squads
    @Query("SELECT * FROM clans WHERE suspended = 0 ORDER BY xp DESC")
    fun observeClans(): Flow<List<ClanEntity>>

    @Query("SELECT * FROM clans WHERE id = :id LIMIT 1")
    fun observeClan(id: String): Flow<ClanEntity?>

    @Query("SELECT * FROM clans WHERE id = :id LIMIT 1")
    suspend fun getClan(id: String): ClanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertClan(clan: ClanEntity)

    @Query("SELECT * FROM clan_members")
    fun observeAllClanMembers(): Flow<List<ClanMemberEntity>>

    @Query("SELECT * FROM clan_members WHERE clanId = :clanId ORDER BY CASE role WHEN 'leader' THEN 0 WHEN 'co_leader' THEN 1 ELSE 2 END, joinedAt ASC")
    fun observeClanMembers(clanId: String): Flow<List<ClanMemberEntity>>

    @Query("SELECT * FROM clan_members WHERE clanId = :clanId AND userId = :userId LIMIT 1")
    suspend fun getClanMember(clanId: String, userId: String): ClanMemberEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertClanMember(member: ClanMemberEntity)

    @Query("DELETE FROM clan_members WHERE clanId = :clanId AND userId = :userId")
    suspend fun deleteClanMember(clanId: String, userId: String)

    @Query("SELECT * FROM clan_messages WHERE clanId = :clanId ORDER BY createdAt ASC")
    fun observeClanMessages(clanId: String): Flow<List<ClanMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClanMessage(message: ClanMessageEntity)

    @Query("SELECT * FROM squads ORDER BY createdAt DESC")
    fun observeSquads(): Flow<List<SquadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSquad(squad: SquadEntity)

    // Wallet: Transactions, Deposits, Withdrawals
    @Query("SELECT * FROM transactions WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeTransactions(userId: String): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(txn: TransactionEntity)

    @Query("SELECT * FROM deposit_requests WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeUserDeposits(userId: String): Flow<List<DepositRequestEntity>>

    @Query("SELECT * FROM deposit_requests ORDER BY createdAt DESC")
    fun observeAllDeposits(): Flow<List<DepositRequestEntity>>

    @Query("SELECT * FROM deposit_requests WHERE id = :id LIMIT 1")
    suspend fun getDepositRequest(id: String): DepositRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDepositRequest(req: DepositRequestEntity)

    @Query("SELECT * FROM withdrawal_requests WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeUserWithdrawals(userId: String): Flow<List<WithdrawalRequestEntity>>

    @Query("SELECT * FROM withdrawal_requests ORDER BY createdAt DESC")
    fun observeAllWithdrawals(): Flow<List<WithdrawalRequestEntity>>

    @Query("SELECT * FROM withdrawal_requests WHERE id = :id LIMIT 1")
    suspend fun getWithdrawalRequest(id: String): WithdrawalRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWithdrawalRequest(req: WithdrawalRequestEntity)

    // FF ID Store & Orders
    @Query("SELECT * FROM ff_id_listings ORDER BY featured DESC, createdAt DESC")
    fun observeStoreListings(): Flow<List<FfIdListingEntity>>

    @Query("SELECT * FROM ff_id_listings WHERE id = :id LIMIT 1")
    fun observeStoreListing(id: String): Flow<FfIdListingEntity?>

    @Query("SELECT * FROM ff_id_listings WHERE id = :id LIMIT 1")
    suspend fun getStoreListing(id: String): FfIdListingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStoreListing(listing: FfIdListingEntity)

    @Query("SELECT * FROM ff_id_orders WHERE buyerId = :userId ORDER BY createdAt DESC")
    fun observeUserStoreOrders(userId: String): Flow<List<FfIdOrderEntity>>

    @Query("SELECT * FROM ff_id_orders ORDER BY createdAt DESC")
    fun observeAllStoreOrders(): Flow<List<FfIdOrderEntity>>

    @Query("SELECT * FROM ff_id_orders WHERE id = :id LIMIT 1")
    suspend fun getStoreOrder(id: String): FfIdOrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStoreOrder(order: FfIdOrderEntity)

    // Notifications
    @Query("SELECT * FROM notifications WHERE userId = :userId OR userId = 'ALL' ORDER BY createdAt DESC")
    fun observeNotifications(userId: String): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET read = 1 WHERE userId = :userId OR userId = 'ALL'")
    suspend fun markAllNotificationsRead(userId: String)

    // KYC
    @Query("SELECT * FROM kyc_submissions WHERE userId = :userId LIMIT 1")
    fun observeUserKyc(userId: String): Flow<KycSubmissionEntity?>

    @Query("SELECT * FROM kyc_submissions ORDER BY createdAt DESC")
    fun observeAllKyc(): Flow<List<KycSubmissionEntity>>

    @Query("SELECT * FROM kyc_submissions WHERE id = :id LIMIT 1")
    suspend fun getKycById(id: String): KycSubmissionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertKyc(kyc: KycSubmissionEntity)

    // Promos
    @Query("SELECT * FROM promo_codes WHERE UPPER(code) = UPPER(:code) LIMIT 1")
    suspend fun getPromoCode(code: String): PromoCodeEntity?

    @Query("SELECT * FROM promo_redemptions WHERE code = :code AND userId = :userId LIMIT 1")
    suspend fun getPromoRedemption(code: String, userId: String): PromoRedemptionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPromoCode(promo: PromoCodeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPromoRedemption(redemption: PromoRedemptionEntity)

    // Support Messages
    @Query("SELECT * FROM support_messages WHERE userId = :userId ORDER BY createdAt ASC")
    fun observeSupportMessages(userId: String): Flow<List<SupportMessageEntity>>

    @Query("SELECT * FROM support_messages ORDER BY createdAt DESC")
    fun observeAllSupportMessages(): Flow<List<SupportMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupportMessage(msg: SupportMessageEntity)

    // Settings
    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AppSettingsEntity)

    // Seed check
    @Query("SELECT COUNT(*) FROM user_profiles")
    suspend fun countProfiles(): Int
}
