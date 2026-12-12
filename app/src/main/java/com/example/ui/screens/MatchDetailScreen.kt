package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Formatters
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.FireEdgeXViewModel

@Composable
fun MatchDetailScreen(
    tournamentId: String,
    viewModel: FireEdgeXViewModel,
    onBack: () -> Unit
) {
    val tournament by viewModel.observeTournament(tournamentId).collectAsStateWithLifecycle(initialValue = null)
    val participants by viewModel.observeParticipants(tournamentId).collectAsStateWithLifecycle(initialValue = emptyList())
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current

    val myPart = remember(participants, currentUser) {
        participants.find { it.userId == currentUser?.id }
    }

    var showResultDialog by remember { mutableStateOf(false) }
    var showDisputeDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ObsidianBg,
        topBar = {
            SubScreenTopBar(
                title = tournament?.title ?: "Match Lobby",
                onBack = onBack
            )
        }
    ) { padding ->
        val t = tournament
        if (t == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AmberGold)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(ObsidianBg),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                ObsidianCard(highlightColor = AmberGold) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill(t.status.uppercase(), if (t.status == "live") CrimsonAccent else AmberGold)
                        StatusPill("${t.gameMode} • ${t.mode.uppercase()}", InfoCyan)
                        StatusPill(t.map, TextSecondary)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(t.title, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text(t.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile("PRIZE POOL", Formatters.inr(t.totalPrize), AmberGoldBright, Modifier.weight(1f))
                        StatTile("PER KILL", Formatters.inr(t.perKillBonus), EmeraldSuccess, Modifier.weight(1f))
                        StatTile("ENTRY", if (t.entryFee <= 0) "FREE" else Formatters.inr(t.entryFee), TextPrimary, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Payout Breakdown: ${t.placementSummary}", style = MaterialTheme.typography.labelLarge, color = AmberGold)
                    Text("Match Time: ${Formatters.fmtDate(t.matchTime)} (${Formatters.fmtRel(t.matchTime)})", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }

            // Room ID & Password Section (participant-gated)
            item {
                ObsidianCard(
                    highlightColor = if (myPart != null && t.roomRevealed) EmeraldSuccess else ObsidianBorder
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = if (myPart != null && t.roomRevealed) Icons.Filled.LockOpen else Icons.Filled.Lock,
                            contentDescription = "Room Security",
                            tint = if (myPart != null && t.roomRevealed) EmeraldSuccess else AmberGold
                        )
                        Text("Custom Room Credentials", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    }
                    Spacer(Modifier.height(8.dp))
                    if (myPart == null) {
                        Text(
                            "Join this tournament to unlock Room ID & Password (${t.revealMinutes}m before match).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    } else if (!t.roomRevealed || t.roomId.isNullOrBlank()) {
                        Text(
                            "Slot #${myPart.teamNumber} Confirmed! Room ID & Password will reveal ${t.revealMinutes}m prior to start.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AmberGold
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Room ID: ${t.roomId}", style = MaterialTheme.typography.titleLarge, color = EmeraldSuccess)
                                Text("Password: ${t.roomPassword}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            }
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString("Room ID: ${t.roomId} | Pass: ${t.roomPassword}"))
                                },
                                modifier = Modifier.testTag("copy_room_button")
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Room", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Copy")
                            }
                        }
                    }
                }
            }

            // Primary Action CTA
            item {
                if (myPart == null && (t.status == "upcoming" || t.status == "live")) {
                    Button(
                        onClick = { viewModel.joinTournament(t.id) },
                        enabled = t.filledSlots < t.maxSlots,
                        colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianBg),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("join_tournament_button")
                    ) {
                        Text(
                            if (t.filledSlots >= t.maxSlots) "Lobby Full"
                            else if (t.entryFee <= 0) "Join Free Match"
                            else "Join Match • ${Formatters.inr(t.entryFee)}"
                        )
                    }
                } else if (myPart != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { showResultDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianBg),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("submit_match_result_button")
                        ) {
                            Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (myPart.resultSubmittedAt != null) "Update Proof" else "Submit Result")
                        }
                        OutlinedButton(
                            onClick = { showDisputeDialog = true },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("raise_dispute_button")
                        ) {
                            Icon(Icons.Filled.Flag, contentDescription = null, tint = CrimsonAccent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Dispute", color = CrimsonAccent)
                        }
                    }
                }
            }

            // Roster
            item {
                SectionHeader(
                    title = "Registered Roster",
                    subtitle = "${t.filledSlots}/${t.maxSlots} slots occupied"
                )
            }

            if (participants.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.Groups,
                        title = "Be the First to Join",
                        subtitle = "Book your slot now and lock in your team number."
                    )
                }
            } else {
                items(participants, key = { it.id }) { part ->
                    ObsidianCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Slot #${part.teamNumber} • ${part.ffIgn}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text("UID: ${part.ffUid}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                if (part.claimedKills != null) {
                                    Text(
                                        "Claimed: #${part.claimedPlacement} • ${part.claimedKills} kills",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InfoCyan
                                    )
                                }
                                if (part.disputeStatus == "open") {
                                    Text("Dispute Open: ${part.disputeReason}", style = MaterialTheme.typography.labelSmall, color = CrimsonAccent)
                                }
                            }
                            if (part.winningsEarned > 0) {
                                StatusPill("+${Formatters.inr(part.winningsEarned)}", EmeraldSuccess)
                            } else if (part.placement != null) {
                                StatusPill("#${part.placement} • ${part.killsConfirmed}K", AmberGold)
                            } else {
                                StatusPill("READY", TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showResultDialog && myPart != null) {
        SubmitResultDialog(
            onDismiss = { showResultDialog = false },
            onSubmit = { kills, placement, uri ->
                viewModel.submitTournamentResult(myPart.id, kills, placement, uri)
                showResultDialog = false
            }
        )
    }

    if (showDisputeDialog && myPart != null) {
        DisputeDialog(
            onDismiss = { showDisputeDialog = false },
            onSubmit = { reason ->
                viewModel.raiseTournamentDispute(myPart.id, reason)
                showDisputeDialog = false
            }
        )
    }
}

@Composable
private fun SubmitResultDialog(
    onDismiss: () -> Unit,
    onSubmit: (kills: Int, placement: Int, screenshotUri: String?) -> Unit
) {
    var kills by remember { mutableStateOf("3") }
    var placement by remember { mutableStateOf("1") }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        pickedUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text("Submit Match Result", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = placement,
                    onValueChange = { placement = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Final Placement (e.g. 1 for Booyah)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("result_placement_input")
                )
                OutlinedTextField(
                    value = kills,
                    onValueChange = { kills = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Confirmed Kills") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("result_kills_input")
                )
                OutlinedButton(
                    onClick = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth().testTag("pick_result_screenshot_button")
                ) {
                    Icon(Icons.Filled.Image, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (pickedUri != null) "Screenshot Attached" else "Attach End-Screen Screenshot")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmit(
                        kills.toIntOrNull() ?: 0,
                        placement.toIntOrNull() ?: 1,
                        pickedUri?.toString()
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianBg),
                modifier = Modifier.testTag("confirm_submit_result_button")
            ) {
                Text("Submit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun DisputeDialog(
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    var reason by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text("Raise Match Dispute", color = TextPrimary) },
        text = {
            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text("Describe issue (teaming, hacker, score mismatch)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth().testTag("dispute_reason_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(reason) },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonAccent, contentColor = TextPrimary),
                modifier = Modifier.testTag("confirm_dispute_button")
            ) {
                Text("Submit Dispute")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
