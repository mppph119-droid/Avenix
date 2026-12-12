package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.data.model.computeLifecycleNotice
import com.example.data.model.computePvpStage
import com.example.ui.components.ObsidianCard
import com.example.ui.components.StatTile
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.*
import com.example.ui.viewmodel.FireEdgeXViewModel

@Composable
fun PvpDetailScreen(
    pvpId: String,
    viewModel: FireEdgeXViewModel,
    onBack: () -> Unit
) {
    val pvp by viewModel.observePvp(pvpId).collectAsStateWithLifecycle(initialValue = null)
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current

    var roomIdInput by remember { mutableStateOf("") }
    var roomPassInput by remember { mutableStateOf("") }
    var showDisputeDialog by remember { mutableStateOf(false) }
    var disputeReason by remember { mutableStateOf("") }
    var proofUri by remember { mutableStateOf<Uri?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        proofUri = uri
    }

    Scaffold(
        containerColor = ObsidianBg,
        topBar = { SubScreenTopBar(title = pvp?.title ?: "PvP Match", onBack = onBack) }
    ) { padding ->
        val m = pvp
        if (m == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AmberGold)
            }
            return@Scaffold
        }

        val uid = currentUser?.id
        val isChallenger = uid == m.challengerId
        val isOpponent = uid == m.opponentId
        val isParticipant = isChallenger || isOpponent
        val stage = computePvpStage(m.status, m.roomSetAt, m.disputed, m.scheduledAt)
        val notice = computeLifecycleNotice(m.status, m.scheduledAt, m.roomSetAt, m.roomDeadlineAt, m.cancelReason, m.opponentId)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(ObsidianBg),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                ObsidianCard(highlightColor = if (m.disputed) DangerRed else AmberGold) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill(m.matchType, CrimsonAccent)
                        StatusPill(stage.label, AmberGold)
                        StatusPill(m.map, InfoCyan)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(m.title, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    if (m.description.isNotBlank()) {
                        Text(m.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile("STAKE", Formatters.inr(m.betAmount), TextPrimary, Modifier.weight(1f))
                        StatTile("PRIZE POOL", Formatters.inr(m.prizeAmount), AmberGoldBright, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Challenger: ${m.challengerIgn}", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Text("Opponent: ${m.opponentIgn ?: "Waiting..."}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    if (m.rules.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Text("Rules: ${m.rules.joinToString(" • ")}", style = MaterialTheme.typography.labelSmall, color = AmberGold)
                    }
                    if (notice != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(notice.text, style = MaterialTheme.typography.labelLarge, color = if (notice.isDanger) DangerRed else WarmWarning)
                    }
                }
            }

            // Accept Open Challenge
            if (m.status == "open" && !isChallenger && uid != null) {
                item {
                    Button(
                        onClick = { viewModel.joinPvp(m.id) },
                        colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianBg),
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("accept_pvp_button")
                    ) {
                        Text("Accept Challenge • Stake ${Formatters.inr(m.betAmount)}")
                    }
                }
            }

            // Room Credentials Card
            if (isParticipant && (m.status == "accepted" || m.status == "submitted" || m.status == "resolved")) {
                item {
                    ObsidianCard(highlightColor = if (m.roomSetAt != null) EmeraldSuccess else ObsidianBorder) {
                        Text("Room Credentials", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Spacer(Modifier.height(8.dp))
                        if (m.roomId != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Room ID: ${m.roomId}", style = MaterialTheme.typography.titleLarge, color = EmeraldSuccess)
                                    Text("Password: ${m.roomPassword}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                }
                                OutlinedButton(onClick = {
                                    clipboard.setText(AnnotatedString("${m.roomId} / ${m.roomPassword}"))
                                }) {
                                    Text("Copy")
                                }
                            }
                        } else if (isChallenger) {
                            OutlinedTextField(
                                value = roomIdInput,
                                onValueChange = { roomIdInput = it },
                                label = { Text("Custom Room ID") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("pvp_room_id_input")
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = roomPassInput,
                                onValueChange = { roomPassInput = it },
                                label = { Text("Room Password") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("pvp_room_pass_input")
                            )
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = { viewModel.setPvpRoom(m.id, roomIdInput, roomPassInput) },
                                colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianBg),
                                modifier = Modifier.fillMaxWidth().testTag("pvp_set_room_button")
                            ) {
                                Text("Share Room Details")
                            }
                        } else {
                            Text("Waiting for ${m.challengerIgn} to publish Room ID & Password.", color = TextSecondary)
                        }
                    }
                }
            }

            // Result Submission & Confirmation
            if (isParticipant && (m.status == "accepted" || m.status == "submitted")) {
                item {
                    ObsidianCard {
                        Text("Match Result & Verification", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Spacer(Modifier.height(8.dp))
                        if (m.status == "accepted") {
                            OutlinedButton(
                                onClick = {
                                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.Image, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(if (proofUri != null) "Screenshot Ready" else "Attach Victory Screenshot")
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { viewModel.submitPvpResult(m.id, uid ?: "", proofUri?.toString()) },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = ObsidianBg),
                                    modifier = Modifier.weight(1f).testTag("pvp_claim_win_button")
                                ) {
                                    Text("I Won")
                                }
                                OutlinedButton(
                                    onClick = {
                                        val other = if (isChallenger) m.opponentId else m.challengerId
                                        if (other != null) viewModel.submitPvpResult(m.id, other, proofUri?.toString())
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Opponent Won")
                                }
                            }
                        } else if (m.status == "submitted") {
                            val claimedName = if (m.claimedWinnerId == m.challengerId) m.challengerIgn else m.opponentIgn
                            Text("Claimed Winner: $claimedName", style = MaterialTheme.typography.titleMedium, color = AmberGold)
                            Spacer(Modifier.height(8.dp))
                            if (m.claimedBy != uid && !m.disputed) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { viewModel.acceptPvpResult(m.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = ObsidianBg),
                                        modifier = Modifier.weight(1f).testTag("pvp_accept_result_button")
                                    ) {
                                        Text("Confirm Winner")
                                    }
                                    OutlinedButton(
                                        onClick = { showDisputeDialog = true },
                                        modifier = Modifier.weight(1f).testTag("pvp_dispute_button")
                                    ) {
                                        Text("Dispute", color = CrimsonAccent)
                                    }
                                }
                            } else if (m.disputed) {
                                Text("Dispute Active: ${m.disputeReason}", color = DangerRed)
                            } else {
                                Text("Waiting for opponent to confirm result.", color = TextSecondary)
                            }
                        }
                    }
                }
            }

            // Cancel & Refund button if open or not started
            if (isChallenger && (m.status == "open" || (m.status == "accepted" && m.roomSetAt == null))) {
                item {
                    OutlinedButton(
                        onClick = { viewModel.cancelPvp(m.id) },
                        modifier = Modifier.fillMaxWidth().testTag("pvp_cancel_button")
                    ) {
                        Text("Cancel Match & Refund", color = CrimsonAccent)
                    }
                }
            }

            if (m.status == "resolved") {
                item {
                    val winnerName = if (m.winnerId == m.challengerId) m.challengerIgn else m.opponentIgn
                    ObsidianCard(highlightColor = EmeraldSuccess) {
                        Text("Match Settled", style = MaterialTheme.typography.titleLarge, color = EmeraldSuccess)
                        Text("Winner: $winnerName • Prize: ${Formatters.inr(m.prizeAmount)}", color = TextPrimary)
                        m.adminNote?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = TextSecondary) }
                    }
                }
            }
        }
    }

    if (showDisputeDialog) {
        AlertDialog(
            onDismissRequest = { showDisputeDialog = false },
            containerColor = ObsidianCard,
            title = { Text("Dispute PvP Result", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = disputeReason,
                    onValueChange = { disputeReason = it },
                    label = { Text("Explain rule violation or false claim") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.raisePvpDispute(pvpId, disputeReason)
                        showDisputeDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAccent, contentColor = TextPrimary)
                ) {
                    Text("Submit Dispute")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDisputeDialog = false }) { Text("Cancel") }
            }
        )
    }
}
