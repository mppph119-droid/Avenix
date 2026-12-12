package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.*
import com.example.data.repository.FireEdgeXRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class FireEdgeXViewModel(private val repo: FireEdgeXRepository) : ViewModel() {

    private val _feedbackMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val feedbackMessage: SharedFlow<String> = _feedbackMessage.asSharedFlow()

    val currentUserId: StateFlow<String?> = repo.currentUserId

    val currentUser: StateFlow<UserProfileEntity?> = repo.currentUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(null) else repo.observeProfile(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val settings: StateFlow<AppSettingsEntity> = repo.observeSettings()
        .map { it ?: AppSettingsEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettingsEntity())

    val allProfiles: StateFlow<List<UserProfileEntity>> = repo.observeAllProfiles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tournaments: StateFlow<List<TournamentEntity>> = repo.observeTournaments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myParticipations: StateFlow<List<ParticipantEntity>> = repo.currentUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList()) else repo.observeParticipantsForUser(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pvpChallenges: StateFlow<List<PvpChallengeEntity>> = repo.observePvpChallenges()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val clans: StateFlow<List<ClanEntity>> = repo.observeClans()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allClanMembers: StateFlow<List<ClanMemberEntity>> = repo.observeAllClanMembers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val squads: StateFlow<List<SquadEntity>> = repo.observeSquads()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<TransactionEntity>> = repo.currentUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList()) else repo.observeTransactions(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myDeposits: StateFlow<List<DepositRequestEntity>> = repo.currentUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList()) else repo.observeUserDeposits(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myWithdrawals: StateFlow<List<WithdrawalRequestEntity>> = repo.currentUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList()) else repo.observeUserWithdrawals(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val storeListings: StateFlow<List<FfIdListingEntity>> = repo.observeStoreListings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myStoreOrders: StateFlow<List<FfIdOrderEntity>> = repo.currentUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList()) else repo.observeUserStoreOrders(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = repo.currentUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList()) else repo.observeNotifications(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadNotificationCount: StateFlow<Int> = notifications
        .map { list -> list.count { !it.read } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val myKyc: StateFlow<KycSubmissionEntity?> = repo.currentUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(null) else repo.observeUserKyc(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val mySupportMessages: StateFlow<List<SupportMessageEntity>> = repo.currentUserId
        .flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList()) else repo.observeSupportMessages(uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Admin Flows
    val allDeposits: StateFlow<List<DepositRequestEntity>> = repo.observeAllDeposits()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allWithdrawals: StateFlow<List<WithdrawalRequestEntity>> = repo.observeAllWithdrawals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allKyc: StateFlow<List<KycSubmissionEntity>> = repo.observeAllKyc()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allStoreOrders: StateFlow<List<FfIdOrderEntity>> = repo.observeAllStoreOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val openTournamentDisputes: StateFlow<List<ParticipantEntity>> = repo.observeOpenTournamentDisputes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allSupportMessages: StateFlow<List<SupportMessageEntity>> = repo.observeAllSupportMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Detail Observers
    fun observeTournament(id: String): Flow<TournamentEntity?> = repo.observeTournament(id)
    fun observeParticipants(tid: String): Flow<List<ParticipantEntity>> = repo.observeParticipantsForTournament(tid)
    fun observePvp(id: String): Flow<PvpChallengeEntity?> = repo.observePvpChallenge(id)
    fun observeClan(id: String): Flow<ClanEntity?> = repo.observeClan(id)
    fun observeClanMembers(id: String): Flow<List<ClanMemberEntity>> = repo.observeClanMembers(id)
    fun observeClanMessages(id: String): Flow<List<ClanMessageEntity>> = repo.observeClanMessages(id)
    fun observeListing(id: String): Flow<FfIdListingEntity?> = repo.observeStoreListing(id)

    private fun emit(msg: String) {
        _feedbackMessage.tryEmit(msg)
    }

    private fun runAction(onSuccessMsg: ((Any?) -> String)? = null, block: suspend () -> Result<Any?>) {
        viewModelScope.launch {
            val res = block()
            res.fold(
                onSuccess = { v -> onSuccessMsg?.invoke(v)?.let { emit(it) } },
                onFailure = { e -> emit(e.message ?: "Action failed") }
            )
        }
    }

    fun signIn(email: String, password: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.signIn(email, password).fold(
                onSuccess = {
                    emit("Welcome back, ${it.username}!")
                    onDone()
                },
                onFailure = { emit(it.message ?: "Sign in failed") }
            )
        }
    }

    fun quickSwitchAccount(userId: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.quickSwitchDemoAccount(userId).fold(
                onSuccess = {
                    emit("Switched to ${it.username} (${it.role})")
                    onDone()
                },
                onFailure = { emit(it.message ?: "Switch failed") }
            )
        }
    }

    fun signInWithGoogle(email: String, displayName: String? = null, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.signInWithGoogle(email, displayName).fold(
                onSuccess = {
                    emit("Signed in with Google as ${it.username}!")
                    onDone()
                },
                onFailure = { emit(it.message ?: "Google sign-in failed") }
            )
        }
    }

    fun resetPassword(email: String, newPassword: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.resetPassword(email, newPassword).fold(
                onSuccess = {
                    emit("Password updated! You can now log in.")
                    onDone()
                },
                onFailure = { emit(it.message ?: "Reset failed") }
            )
        }
    }

    fun signUp(
        email: String,
        password: String,
        username: String,
        ffIgn: String,
        ffUid: String,
        referralCode: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repo.signUp(email, password, username, ffIgn, ffUid, referralCode).fold(
                onSuccess = {
                    emit("Account created! Welcome to FireEdgeX.")
                    onDone()
                },
                onFailure = { emit(it.message ?: "Registration failed") }
            )
        }
    }

    fun signOut() {
        repo.signOut()
        emit("Signed out")
    }

    fun claimLoginStreak() {
        val uid = currentUserId.value ?: return
        runAction({ r -> "Daily streak claimed! +₹${(r as Double).toInt()}" }) {
            repo.claimLoginStreak(uid)
        }
    }

    fun joinTournament(tournamentId: String) {
        val uid = currentUserId.value ?: return
        runAction({ "Slot booked! Room ID reveals before match start." }) {
            repo.joinTournament(uid, tournamentId)
        }
    }

    fun submitTournamentResult(participantId: String, kills: Int, placement: Int, screenshotUri: String?) {
        runAction({ "Match result submitted for verification." }) {
            repo.submitTournamentResult(participantId, kills, placement, screenshotUri)
        }
    }

    fun raiseTournamentDispute(participantId: String, reason: String) {
        runAction({ "Dispute ticket opened for staff review." }) {
            repo.raiseTournamentDispute(participantId, reason)
        }
    }

    fun createPvp(
        title: String,
        matchType: String,
        map: String,
        stake: Double,
        rules: List<String>,
        description: String,
        minutesFromNow: Int
    ) {
        val uid = currentUserId.value ?: return
        runAction({ "PvP Challenge posted to Arena!" }) {
            repo.createPvpChallenge(uid, title, matchType, map, stake, rules, description, minutesFromNow)
        }
    }

    fun joinPvp(pvpId: String) {
        val uid = currentUserId.value ?: return
        runAction({ "Challenge accepted! Watch for Room ID." }) {
            repo.joinPvpChallenge(uid, pvpId)
        }
    }

    fun setPvpRoom(pvpId: String, roomId: String, password: String) {
        val uid = currentUserId.value ?: return
        runAction({ "Room details shared with opponent." }) {
            repo.setPvpRoom(uid, pvpId, roomId, password)
        }
    }

    fun submitPvpResult(pvpId: String, claimedWinnerId: String, screenshotUri: String?) {
        val uid = currentUserId.value ?: return
        runAction({ "Result proof submitted!" }) {
            repo.submitPvpResult(uid, pvpId, claimedWinnerId, screenshotUri)
        }
    }

    fun acceptPvpResult(pvpId: String) {
        val uid = currentUserId.value ?: return
        runAction({ "Result confirmed & prize credited!" }) {
            repo.acceptPvpResult(uid, pvpId)
        }
    }

    fun raisePvpDispute(pvpId: String, reason: String) {
        runAction({ "Dispute raised. Staff notified." }) {
            repo.raisePvpDispute(pvpId, reason)
        }
    }

    fun cancelPvp(pvpId: String) {
        val uid = currentUserId.value ?: return
        runAction({ "PvP match cancelled and stakes refunded." }) {
            repo.cancelPvpAndRefund(uid, pvpId)
        }
    }

    fun createClan(name: String, tag: String, description: String, maxMembers: Int, isPublic: Boolean) {
        val uid = currentUserId.value ?: return
        runAction({ "Clan [$tag] created!" }) {
            repo.createClan(uid, name, tag, description, maxMembers, isPublic)
        }
    }

    fun joinClan(clanId: String) {
        val uid = currentUserId.value ?: return
        runAction({ "Joined clan!" }) {
            repo.joinClan(uid, clanId)
        }
    }

    fun leaveClan(clanId: String) {
        val uid = currentUserId.value ?: return
        runAction({ "Left clan." }) {
            repo.leaveClan(uid, clanId)
        }
    }

    fun toggleClanCoLeader(clanId: String, targetUserId: String) {
        val uid = currentUserId.value ?: return
        runAction({ "Clan member role updated." }) {
            repo.toggleClanCoLeader(uid, clanId, targetUserId)
        }
    }

    fun kickClanMember(clanId: String, targetUserId: String) {
        val uid = currentUserId.value ?: return
        runAction({ "Member removed from clan." }) {
            repo.kickClanMember(uid, clanId, targetUserId)
        }
    }

    fun sendClanMessage(clanId: String, body: String) {
        val uid = currentUserId.value ?: return
        runAction(null) { repo.sendClanMessage(uid, clanId, body) }
    }

    fun createSquad(name: String, igns: List<String>) {
        val uid = currentUserId.value ?: return
        runAction({ "Squad saved!" }) {
            repo.createSquad(uid, name, igns)
        }
    }

    fun submitDeposit(amount: Double, txnId: String, screenshotUri: String?) {
        val uid = currentUserId.value ?: return
        runAction({ "Deposit request submitted for verification!" }) {
            repo.submitDepositRequest(uid, amount, txnId, screenshotUri)
        }
    }

    fun submitWithdrawal(amount: Double, method: String, destination: String) {
        val uid = currentUserId.value ?: return
        runAction({ "Withdrawal request queued!" }) {
            repo.submitWithdrawalRequest(uid, amount, method, destination)
        }
    }

    fun redeemPromo(code: String) {
        val uid = currentUserId.value ?: return
        runAction({ credit -> "Promo redeemed! +₹${(credit as Double).toInt()} added." }) {
            repo.redeemPromoCode(uid, code)
        }
    }

    fun buyFfId(listingId: String) {
        val uid = currentUserId.value ?: return
        runAction({ "FF ID purchased! Track delivery in Orders." }) {
            repo.purchaseFfId(uid, listingId)
        }
    }

    fun updateProfile(username: String, ffIgn: String, ffUid: String, phone: String) {
        val uid = currentUserId.value ?: return
        runAction({ "Profile updated!" }) {
            repo.updateProfile(uid, username, ffIgn, ffUid, phone)
        }
    }

    fun submitKyc(fullName: String, aadhaarLast4: String, panNo: String, docUri: String?) {
        val uid = currentUserId.value ?: return
        runAction({ "KYC submitted for verification." }) {
            repo.submitKyc(uid, fullName, aadhaarLast4, panNo, docUri)
        }
    }

    fun markNotificationsRead() {
        val uid = currentUserId.value ?: return
        viewModelScope.launch { repo.markAllNotificationsRead(uid) }
    }

    fun sendSupportMessage(body: String, targetUserId: String? = null, asAdmin: Boolean = false) {
        val uid = targetUserId ?: currentUserId.value ?: return
        runAction(null) { repo.sendSupportMessage(uid, body, asAdmin) }
    }

    // Admin actions
    fun adminCreateTournament(
        title: String,
        gameMode: String,
        mode: String,
        map: String,
        entryFee: Double,
        totalPrize: Double,
        perKillBonus: Double,
        maxSlots: Int,
        minutesFromNow: Int
    ) {
        val uid = currentUserId.value ?: return
        runAction({ "Tournament published!" }) {
            repo.adminCreateTournament(uid, title, gameMode, mode, map, entryFee, totalPrize, perKillBonus, maxSlots, minutesFromNow)
        }
    }

    fun adminBroadcastRoom(tournamentId: String, roomId: String, pass: String) {
        runAction({ "Room broadcasted to participants!" }) {
            repo.adminBroadcastRoom(tournamentId, roomId, pass)
        }
    }

    fun adminCompleteTournament(tournamentId: String) {
        runAction({ "Tournament settled & prizes credited!" }) {
            repo.adminCompleteTournamentAndPayout(tournamentId)
        }
    }

    fun adminCancelTournament(tournamentId: String) {
        runAction({ "Tournament cancelled & entry fees refunded." }) {
            repo.adminCancelTournamentAndRefund(tournamentId)
        }
    }

    fun adminReviewDeposit(id: String, approve: Boolean) {
        runAction({ if (approve) "Deposit approved & credited." else "Deposit rejected." }) {
            repo.adminReviewDeposit(id, approve)
        }
    }

    fun adminReviewWithdrawal(id: String, approve: Boolean) {
        runAction({ if (approve) "Withdrawal approved." else "Withdrawal rejected & refunded." }) {
            repo.adminReviewWithdrawal(id, approve)
        }
    }

    fun adminReviewKyc(id: String, approve: Boolean) {
        runAction({ if (approve) "KYC Approved." else "KYC Rejected." }) {
            repo.adminReviewKyc(id, approve)
        }
    }

    fun adminResolvePvp(pvpId: String, winnerId: String, note: String) {
        runAction({ "PvP dispute resolved & prize awarded." }) {
            repo.adminResolvePvpDispute(pvpId, winnerId, note)
        }
    }

    fun adminDeliverOrder(orderId: String, note: String) {
        runAction({ "FF ID order marked delivered!" }) {
            repo.adminMarkStoreOrderDelivered(orderId, note)
        }
    }

    fun adminCreateListing(title: String, price: Double, level: Int, rank: String, server: String, loginType: String, evoGuns: String) {
        runAction({ "FF ID listing published to Store!" }) {
            repo.adminCreateStoreListing(title, price, level, rank, server, loginType, evoGuns)
        }
    }

    fun adminUpdateSettings(updated: AppSettingsEntity) {
        viewModelScope.launch {
            repo.adminUpdateSettings(updated)
            emit("Platform settings saved.")
        }
    }

    fun adminSendBroadcast(title: String, body: String) {
        runAction({ "Broadcast sent to all players!" }) {
            repo.adminSendBroadcast(title, body)
        }
    }

    class Factory(private val repo: FireEdgeXRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FireEdgeXViewModel(repo) as T
        }
    }
}
