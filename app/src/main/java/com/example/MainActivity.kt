package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.ui.components.FireEdgeXTopBar
import com.example.ui.navigation.AppRoute
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.FireEdgeXViewModel

private data class TopLevelDestination(
    val route: AppRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as FireEdgeXApplication

        setContent {
            val windowSize = calculateWindowSizeClass(this)
            val useRail = windowSize.widthSizeClass != WindowWidthSizeClass.Compact

            FireEdgeXTheme {
                val viewModel: FireEdgeXViewModel = viewModel(
                    factory = FireEdgeXViewModel.Factory(app.repository)
                )
                FireEdgeXAppShell(viewModel = viewModel, useRail = useRail)
            }
        }
    }
}

@Composable
private fun FireEdgeXAppShell(
    viewModel: FireEdgeXViewModel,
    useRail: Boolean
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val currentUserId by viewModel.currentUserId.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val unreadCount by viewModel.unreadNotificationCount.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.feedbackMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
        }
    }

    val destinations = remember {
        listOf(
            TopLevelDestination(AppRoute.Arena, "Arena", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports, "nav_arena"),
            TopLevelDestination(AppRoute.Pvp, "PvP", Icons.Filled.FlashOn, Icons.Outlined.FlashOn, "nav_pvp"),
            TopLevelDestination(AppRoute.Clans, "Clans", Icons.Filled.Groups, Icons.Outlined.Groups, "nav_clans"),
            TopLevelDestination(AppRoute.Store, "Store", Icons.Filled.Storefront, Icons.Outlined.Storefront, "nav_store"),
            TopLevelDestination(AppRoute.Wallet, "Wallet", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_wallet"),
            TopLevelDestination(AppRoute.Profile, "Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
        )
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination
    val showTopLevelChrome = currentUserId != null && destinations.any { d ->
        currentDest?.hasRoute(d.route::class) == true
    }

    LaunchedEffect(currentUserId) {
        if (currentUserId == null && currentDest != null && !currentDest.hasRoute(AppRoute.Auth::class)) {
            navController.navigate(AppRoute.Auth) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val activeTitle = when {
        currentDest?.hasRoute(AppRoute.Pvp::class) == true -> "PvP Challenges"
        currentDest?.hasRoute(AppRoute.Clans::class) == true -> "Clans & Squads"
        currentDest?.hasRoute(AppRoute.Store::class) == true -> "FF ID Store"
        currentDest?.hasRoute(AppRoute.Wallet::class) == true -> "Wallet"
        currentDest?.hasRoute(AppRoute.Profile::class) == true -> "Profile"
        else -> "Tournaments"
    }

    fun navigateTopLevel(route: AppRoute) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = ObsidianBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (showTopLevelChrome) {
                FireEdgeXTopBar(
                    title = activeTitle,
                    walletBalance = currentUser?.walletBalance,
                    unreadNotifications = unreadCount,
                    onWalletClick = { navigateTopLevel(AppRoute.Wallet) },
                    onLeaderboardClick = { navController.navigate(AppRoute.Leaderboard) },
                    onNotificationsClick = { navController.navigate(AppRoute.Notifications) }
                )
            }
        },
        bottomBar = {
            if (showTopLevelChrome && !useRail) {
                NavigationBar(
                    containerColor = ObsidianSurface,
                    contentColor = TextPrimary
                ) {
                    destinations.forEach { dest ->
                        val selected = currentDest?.hasRoute(dest.route::class) == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTopLevel(dest.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label
                                )
                            },
                            label = { Text(dest.label, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ObsidianBg,
                                selectedTextColor = AmberGold,
                                indicatorColor = AmberGold,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            ),
                            modifier = Modifier.testTag(dest.tag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (showTopLevelChrome && useRail) {
                NavigationRail(containerColor = ObsidianSurface) {
                    destinations.forEach { dest ->
                        val selected = currentDest?.hasRoute(dest.route::class) == true
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTopLevel(dest.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = dest.label
                                )
                            },
                            label = { Text(dest.label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = ObsidianBg,
                                selectedTextColor = AmberGold,
                                indicatorColor = AmberGold,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            ),
                            modifier = Modifier.testTag("${dest.tag}_rail")
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                val initialDestination = remember {
                    if (currentUserId == null) AppRoute.Auth else AppRoute.Arena
                }
                NavHost(
                    navController = navController,
                    startDestination = initialDestination
                ) {
                    composable<AppRoute.Auth> {
                        AuthScreen(
                            viewModel = viewModel,
                            onAuthenticated = {
                                navController.navigate(AppRoute.Arena) {
                                    popUpTo(AppRoute.Auth) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }
                    composable<AppRoute.Arena> {
                        ArenaScreen(
                            viewModel = viewModel,
                            onOpenMatch = { id -> navController.navigate(AppRoute.MatchDetail(id)) },
                            onOpenWallet = { navigateTopLevel(AppRoute.Wallet) },
                            onOpenPvp = { navigateTopLevel(AppRoute.Pvp) }
                        )
                    }
                    composable<AppRoute.Pvp> {
                        PvpScreen(
                            viewModel = viewModel,
                            onOpenPvpDetail = { id -> navController.navigate(AppRoute.PvpDetail(id)) }
                        )
                    }
                    composable<AppRoute.Clans> {
                        ClansScreen(
                            viewModel = viewModel,
                            onOpenClanDetail = { id -> navController.navigate(AppRoute.ClanDetail(id)) }
                        )
                    }
                    composable<AppRoute.Store> {
                        StoreScreen(
                            viewModel = viewModel,
                            onOpenListing = { id -> navController.navigate(AppRoute.StoreDetail(id)) }
                        )
                    }
                    composable<AppRoute.Wallet> {
                        WalletScreen(viewModel = viewModel)
                    }
                    composable<AppRoute.Profile> {
                        ProfileScreen(
                            viewModel = viewModel,
                            onOpenSupport = { navController.navigate(AppRoute.Support) },
                            onOpenLeaderboard = { navController.navigate(AppRoute.Leaderboard) },
                            onOpenAdmin = { navController.navigate(AppRoute.Admin) },
                            onSignedOut = {
                                navController.navigate(AppRoute.Auth) {
                                    popUpTo(navController.graph.id) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }
                    composable<AppRoute.MatchDetail> { entry ->
                        val args = entry.toRoute<AppRoute.MatchDetail>()
                        MatchDetailScreen(
                            tournamentId = args.tournamentId,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable<AppRoute.PvpDetail> { entry ->
                        val args = entry.toRoute<AppRoute.PvpDetail>()
                        PvpDetailScreen(
                            pvpId = args.pvpId,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable<AppRoute.ClanDetail> { entry ->
                        val args = entry.toRoute<AppRoute.ClanDetail>()
                        ClanDetailScreen(
                            clanId = args.clanId,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable<AppRoute.StoreDetail> { entry ->
                        val args = entry.toRoute<AppRoute.StoreDetail>()
                        StoreDetailScreen(
                            listingId = args.listingId,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable<AppRoute.Leaderboard> {
                        LeaderboardScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                    }
                    composable<AppRoute.Notifications> {
                        NotificationsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                    }
                    composable<AppRoute.Support> {
                        SupportScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                    }
                    composable<AppRoute.Admin> {
                        AdminScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}
