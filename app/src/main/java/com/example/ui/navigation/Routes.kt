package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoute {
    @Serializable data object Auth : AppRoute
    @Serializable data object Arena : AppRoute
    @Serializable data object Pvp : AppRoute
    @Serializable data object Clans : AppRoute
    @Serializable data object Store : AppRoute
    @Serializable data object Wallet : AppRoute
    @Serializable data object Profile : AppRoute
    @Serializable data object Admin : AppRoute
    @Serializable data object Leaderboard : AppRoute
    @Serializable data object Notifications : AppRoute
    @Serializable data object Support : AppRoute
    @Serializable data class MatchDetail(val tournamentId: String) : AppRoute
    @Serializable data class PvpDetail(val pvpId: String) : AppRoute
    @Serializable data class ClanDetail(val clanId: String) : AppRoute
    @Serializable data class StoreDetail(val listingId: String) : AppRoute
}
