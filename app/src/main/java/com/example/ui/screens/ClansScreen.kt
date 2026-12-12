package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.EsportsConstants
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.FireEdgeXViewModel

@Composable
fun ClansScreen(
    viewModel: FireEdgeXViewModel,
    onOpenClanDetail: (String) -> Unit
) {
    val clans by viewModel.clans.collectAsStateWithLifecycle()
    val allMembers by viewModel.allClanMembers.collectAsStateWithLifecycle()
    val squads by viewModel.squads.collectAsStateWithLifecycle()

    var tab by remember { mutableStateOf(0) } // 0=Clans, 1=Squads
    var showCreateClan by remember { mutableStateOf(false) }
    var showCreateSquad by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    label = { Text("Clans (${clans.size})") },
                    modifier = Modifier.testTag("clans_tab")
                )
                FilterChip(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    label = { Text("My Squads (${squads.size})") },
                    modifier = Modifier.testTag("squads_tab")
                )
            }
        }

        if (tab == 0) {
            item {
                SectionHeader(
                    title = "Esports Clans",
                    subtitle = "Level up together and compete in guild wars",
                    actionLabel = "+ Create Clan",
                    onAction = { showCreateClan = true }
                )
            }
            items(clans, key = { it.id }) { clan ->
                val count = allMembers.count { it.clanId == clan.id }
                val lvl = EsportsConstants.clanLevel(clan.xp)
                val xpPct = EsportsConstants.clanXpPercent(clan.xp)

                ObsidianCard(
                    onClick = { onOpenClanDetail(clan.id) },
                    modifier = Modifier.fillMaxWidth().testTag("clan_card_${clan.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            StatusPill("[${clan.tag}]", AmberGold)
                            StatusPill("LVL $lvl", InfoCyan)
                        }
                        Text("$count/${clan.maxMembers} members", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(clan.name, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text(clan.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${clan.totalWins}W / ${clan.totalMatches}M", style = MaterialTheme.typography.labelSmall, color = EmeraldSuccess)
                        Text("${clan.xp} XP", style = MaterialTheme.typography.labelSmall, color = AmberGold)
                    }
                    Spacer(Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { xpPct },
                        color = AmberGold,
                        trackColor = ObsidianSurface,
                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(50))
                    )
                }
            }
        } else {
            item {
                SectionHeader(
                    title = "Tournament Squads",
                    subtitle = "Save 4-player Free Fire rosters for quick squad registration",
                    actionLabel = "+ New Squad",
                    onAction = { showCreateSquad = true }
                )
            }
            if (squads.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.Groups,
                        title = "No Saved Squads",
                        subtitle = "Create a squad roster with your teammates' IGNs.",
                        actionLabel = "Create Squad",
                        onAction = { showCreateSquad = true }
                    )
                }
            } else {
                items(squads, key = { it.id }) { sq ->
                    ObsidianCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Shield, contentDescription = null, tint = AmberGold)
                            Text(sq.name, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        }
                        Spacer(Modifier.height(8.dp))
                        sq.memberIgns.forEachIndexed { idx, ign ->
                            Text("Player ${idx + 1}: $ign", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }

    if (showCreateClan) {
        CreateClanDialog(
            onDismiss = { showCreateClan = false },
            onCreate = { name, tag, desc, maxM ->
                viewModel.createClan(name, tag, desc, maxM, isPublic = true)
                showCreateClan = false
            }
        )
    }

    if (showCreateSquad) {
        CreateSquadDialog(
            onDismiss = { showCreateSquad = false },
            onCreate = { name, igns ->
                viewModel.createSquad(name, igns)
                showCreateSquad = false
            }
        )
    }
}

@Composable
private fun CreateClanDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var maxMembers by remember { mutableStateOf(25) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text("Create Clan", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Clan Name") }, singleLine = true)
                OutlinedTextField(value = tag, onValueChange = { tag = it.take(5) }, label = { Text("Tag (2-5 chars)") }, singleLine = true)
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EsportsConstants.CLAN_MAX_MEMBER_OPTIONS.forEach { cap ->
                        FilterChip(selected = maxMembers == cap, onClick = { maxMembers = cap }, label = { Text("$cap") })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, tag, desc, maxMembers) },
                colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianBg)
            ) { Text("Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun CreateSquadDialog(
    onDismiss: () -> Unit,
    onCreate: (String, List<String>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var p1 by remember { mutableStateOf("") }
    var p2 by remember { mutableStateOf("") }
    var p3 by remember { mutableStateOf("") }
    var p4 by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text("Create Squad Roster", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Squad Name") }, singleLine = true)
                OutlinedTextField(value = p1, onValueChange = { p1 = it }, label = { Text("IGL / Player 1 IGN") }, singleLine = true)
                OutlinedTextField(value = p2, onValueChange = { p2 = it }, label = { Text("Player 2 IGN") }, singleLine = true)
                OutlinedTextField(value = p3, onValueChange = { p3 = it }, label = { Text("Player 3 IGN") }, singleLine = true)
                OutlinedTextField(value = p4, onValueChange = { p4 = it }, label = { Text("Player 4 IGN") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, listOf(p1, p2, p3, p4)) },
                colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianBg)
            ) { Text("Save Squad") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
