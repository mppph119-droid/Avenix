package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.PvpChallengeEntity
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.FireEdgeXViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PvpScreen(
    viewModel: FireEdgeXViewModel,
    onOpenPvpDetail: (String) -> Unit
) {
    val pvps by viewModel.pvpChallenges.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    var tab by remember { mutableStateOf(0) } // 0=Open, 1=My Matches, 2=All
    var showCreateDialog by remember { mutableStateOf(false) }

    val list = remember(pvps, tab, currentUser) {
        when (tab) {
            0 -> pvps.filter { it.status == "open" }
            1 -> pvps.filter { it.challengerId == currentUser?.id || it.opponentId == currentUser?.id }
            else -> pvps
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ObsidianCard(highlightColor = CrimsonAccent) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("1v1 • 2v2 • 4v4 PvP", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                            Text(
                                "Winner takes ${settings.pvpPayoutMultiplier}x stake instantly upon confirmation.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        Button(
                            onClick = { showCreateDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianBg),
                            modifier = Modifier.testTag("pvp_create_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Create")
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = tab == 0,
                        onClick = { tab = 0 },
                        label = { Text("Open Lobbies") },
                        modifier = Modifier.testTag("pvp_tab_open")
                    )
                    FilterChip(
                        selected = tab == 1,
                        onClick = { tab = 1 },
                        label = { Text("My Challenges") },
                        modifier = Modifier.testTag("pvp_tab_mine")
                    )
                    FilterChip(
                        selected = tab == 2,
                        onClick = { tab = 2 },
                        label = { Text("All") },
                        modifier = Modifier.testTag("pvp_tab_all")
                    )
                }
            }

            if (list.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.FlashOn,
                        title = "No PvP Challenges",
                        subtitle = "Create a custom 1v1 or squad challenge and set your stake.",
                        actionLabel = "Post Challenge",
                        onAction = { showCreateDialog = true }
                    )
                }
            } else {
                items(list, key = { it.id }) { pvp ->
                    PvpCard(pvp = pvp, onClick = { onOpenPvpDetail(pvp.id) })
                }
            }
        }
    }

    if (showCreateDialog) {
        CreatePvpDialog(
            multiplier = settings.pvpPayoutMultiplier,
            minBet = settings.pvpMinBet,
            maxBet = settings.pvpMaxBet,
            onDismiss = { showCreateDialog = false },
            onCreate = { title, type, map, stake, rules, desc, mins ->
                viewModel.createPvp(title, type, map, stake, rules, desc, mins)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun PvpCard(pvp: PvpChallengeEntity, onClick: () -> Unit) {
    val stage = computePvpStage(pvp.status, pvp.roomSetAt, pvp.disputed, pvp.scheduledAt)
    val notice = computeLifecycleNotice(
        status = pvp.status,
        scheduledAt = pvp.scheduledAt,
        roomSetAt = pvp.roomSetAt,
        roomDeadlineAt = pvp.roomDeadlineAt,
        cancelReason = pvp.cancelReason,
        opponentId = pvp.opponentId
    )
    val stageColor = when (stage) {
        PvpStage.WAITING -> WarmWarning
        PvpStage.FULL -> AmberGold
        PvpStage.ROOM -> InfoCyan
        PvpStage.LIVE -> EmeraldSuccess
        PvpStage.SUBMITTED -> AmberGoldBright
        PvpStage.COMPLETED -> EmeraldSuccess
        PvpStage.DISPUTED -> DangerRed
        else -> TextMuted
    }

    ObsidianCard(
        highlightColor = if (pvp.disputed) DangerRed else ObsidianBorder,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().testTag("pvp_card_${pvp.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusPill(pvp.matchType, CrimsonAccent)
                StatusPill(stage.label, stageColor)
            }
            Text(pvp.map, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }

        Spacer(Modifier.height(10.dp))
        Text(pvp.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        Text(
            text = if (pvp.opponentIgn != null) "${pvp.challengerIgn} vs ${pvp.opponentIgn}" else "Host: ${pvp.challengerIgn}",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatTile("STAKE", Formatters.inr(pvp.betAmount), TextPrimary, Modifier.weight(1f))
            StatTile("WIN PRIZE", Formatters.inr(pvp.prizeAmount), AmberGoldBright, Modifier.weight(1f))
        }

        if (pvp.rules.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Rules: ${pvp.rules.joinToString(" • ")}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
        if (notice != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = notice.text,
                style = MaterialTheme.typography.labelSmall,
                color = if (notice.isDanger) DangerRed else if (notice.isWarn) WarmWarning else InfoCyan
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreatePvpDialog(
    multiplier: Double,
    minBet: Double,
    maxBet: Double,
    onDismiss: () -> Unit,
    onCreate: (String, String, String, Double, List<String>, String, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var matchType by remember { mutableStateOf("1v1") }
    var selectedMap by remember { mutableStateOf(EsportsConstants.PVP_MAPS.first()) }
    var stakeText by remember { mutableStateOf("100") }
    var desc by remember { mutableStateOf("") }
    var selectedRules by remember { mutableStateOf(setOf("No Grenades", "No Character Skills")) }
    val stakeVal = stakeText.toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text("Create PvP Challenge", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Match Title (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("create_pvp_title")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("1v1", "2v2", "4v4").forEach { t ->
                        FilterChip(
                            selected = matchType == t,
                            onClick = { matchType = t },
                            label = { Text(t) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EsportsConstants.PVP_MAPS.forEach { m ->
                        FilterChip(
                            selected = selectedMap == m,
                            onClick = { selectedMap = m },
                            label = { Text(m) }
                        )
                    }
                }
                OutlinedTextField(
                    value = stakeText,
                    onValueChange = { stakeText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Stake ₹ (${minBet.toInt()} - ${maxBet.toInt()})") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("create_pvp_stake")
                )
                Text(
                    text = "Winner Payout (${multiplier}x): ${Formatters.inr(EsportsConstants.prizeFor(stakeVal, multiplier))}",
                    style = MaterialTheme.typography.labelLarge,
                    color = AmberGoldBright
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    EsportsConstants.RULE_PRESETS.take(6).forEach { rule ->
                        val active = selectedRules.contains(rule)
                        FilterChip(
                            selected = active,
                            onClick = {
                                selectedRules = if (active) selectedRules - rule else selectedRules + rule
                            },
                            label = { Text(rule, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Notes / Rounds") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCreate(title, matchType, selectedMap, stakeVal, selectedRules.toList(), desc, 15)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianBg),
                modifier = Modifier.testTag("confirm_create_pvp")
            ) {
                Text("Post Challenge")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
