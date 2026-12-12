package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.TournamentEntity
import com.example.data.model.Formatters
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.FireEdgeXViewModel

@Composable
fun ArenaScreen(
    viewModel: FireEdgeXViewModel,
    onOpenMatch: (String) -> Unit,
    onOpenWallet: () -> Unit,
    onOpenPvp: () -> Unit
) {
    val tournaments by viewModel.tournaments.collectAsStateWithLifecycle()
    val myParts by viewModel.myParticipations.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    var selectedMode by remember { mutableStateOf("ALL") }
    var onlyJoined by remember { mutableStateOf(false) }

    val joinedIds = remember(myParts) { myParts.map { it.tournamentId }.toSet() }
    val filtered = remember(tournaments, selectedMode, onlyJoined, joinedIds) {
        tournaments.filter { t ->
            val modeMatch = selectedMode == "ALL" || t.gameMode.equals(selectedMode, ignoreCase = true)
            val joinedMatch = !onlyJoined || joinedIds.contains(t.id)
            modeMatch && joinedMatch
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Announcement / Kill Switch Banner
        if (settings.maintenanceMode || settings.announcementText.isNotBlank()) {
            item {
                val isMaint = settings.maintenanceMode
                ObsidianCard(
                    highlightColor = if (isMaint) DangerRed else AmberGold,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (isMaint) Icons.Filled.Warning else Icons.Filled.Campaign,
                            contentDescription = "Announcement",
                            tint = if (isMaint) DangerRed else AmberGold
                        )
                        Text(
                            text = if (isMaint) settings.killSwitchMessage.ifBlank { "Maintenance mode active." }
                            else settings.announcementText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        // Hero Arena Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.hero_arena_bg_1796949082346),
                    contentDescription = "FireEdgeX Esports Arena",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    ObsidianBg.copy(alpha = 0.92f),
                                    ObsidianBg.copy(alpha = 0.55f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        StatusPill("SEASON 12 • LIVE", CrimsonAccent)
                        Text(
                            text = "WELCOME, ${currentUser?.ffIgn ?: "SURVIVOR"}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Daily Free Fire Rooms • Instant Prize Settlement",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onOpenPvp,
                            colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianBg),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("hero_pvp_cta")
                        ) {
                            Icon(Icons.Filled.FlashOn, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("1v1 PvP Arena")
                        }
                        OutlinedButton(
                            onClick = onOpenWallet,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("hero_wallet_cta")
                        ) {
                            Text("Add Funds +5%", color = AmberGoldBright)
                        }
                    }
                }
            }
        }

        // Promo Banners Carousel
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    PromoBannerTile(
                        resId = R.drawable.banner_bonus_one,
                        desc = "5% Deposit Bonus Banner",
                        onClick = onOpenWallet
                    )
                }
                item {
                    PromoBannerTile(
                        resId = R.drawable.banner_bonus_two,
                        desc = "Instant 5% Bonus Top Up Banner",
                        onClick = onOpenWallet
                    )
                }
            }
        }

        // Filters
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(
                    title = "Tournaments",
                    subtitle = "${filtered.size} active lobbies",
                    actionLabel = if (onlyJoined) "Show All" else "My Matches (${joinedIds.size})",
                    onAction = { onlyJoined = !onlyJoined }
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("ALL" to "All Modes", "BR" to "Battle Royale", "CS" to "Clash Squad", "Lone Wolf" to "Lone Wolf").forEach { (key, label) ->
                        FilterChip(
                            selected = selectedMode == key,
                            onClick = { selectedMode = key },
                            label = { Text(label) },
                            modifier = Modifier.testTag("arena_filter_${key.lowercase().replace(" ", "_")}")
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.SportsEsports,
                    title = "No Matches Found",
                    subtitle = if (onlyJoined) "You haven't joined a tournament in this category yet." else "Check back soon for upcoming rooms.",
                    actionLabel = "Reset Filters",
                    onAction = {
                        selectedMode = "ALL"
                        onlyJoined = false
                    }
                )
            }
        } else {
            items(filtered, key = { it.id }) { tournament ->
                TournamentCard(
                    tournament = tournament,
                    isJoined = joinedIds.contains(tournament.id),
                    onClick = { onOpenMatch(tournament.id) }
                )
            }
        }
    }
}

@Composable
private fun PromoBannerTile(resId: Int, desc: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .width(280.dp)
            .height(145.dp)
    ) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = desc,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun TournamentCard(
    tournament: TournamentEntity,
    isJoined: Boolean,
    onClick: () -> Unit
) {
    val statusColor = when (tournament.status) {
        "live" -> CrimsonAccent
        "upcoming" -> AmberGold
        "completed" -> EmeraldSuccess
        else -> TextMuted
    }
    val fillRatio = (tournament.filledSlots.toFloat() / tournament.maxSlots.coerceAtLeast(1)).coerceIn(0f, 1f)

    ObsidianCard(
        highlightColor = if (tournament.status == "live") CrimsonAccent else ObsidianBorder,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tournament_card_${tournament.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                StatusPill(tournament.status.uppercase(), statusColor)
                StatusPill("${tournament.gameMode} • ${tournament.mode.uppercase()}", InfoCyan)
                if (isJoined) StatusPill("JOINED", EmeraldSuccess)
            }
            Text(
                text = Formatters.fmtRel(tournament.matchTime),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }

        Spacer(Modifier.height(10.dp))
        Text(
            text = tournament.title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "${tournament.map} • ${Formatters.fmtDate(tournament.matchTime)}",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatTile(
                label = "PRIZE POOL",
                value = Formatters.inr(tournament.totalPrize),
                accent = AmberGoldBright,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                label = "PER KILL",
                value = Formatters.inr(tournament.perKillBonus),
                accent = EmeraldSuccess,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                label = "ENTRY",
                value = if (tournament.entryFee <= 0) "FREE" else Formatters.inr(tournament.entryFee),
                accent = if (tournament.entryFee <= 0) EmeraldSuccess else TextPrimary,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Slots: ${tournament.filledSlots}/${tournament.maxSlots}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = tournament.placementSummary,
                style = MaterialTheme.typography.labelSmall,
                color = AmberGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { fillRatio },
            color = if (fillRatio >= 0.9f) CrimsonAccent else AmberGold,
            trackColor = ObsidianSurface,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
        )
    }
}
