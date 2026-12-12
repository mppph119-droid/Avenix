package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ClanRole
import com.example.data.model.EsportsConstants
import com.example.data.model.Formatters
import com.example.ui.components.ObsidianCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.*
import com.example.ui.viewmodel.FireEdgeXViewModel

@Composable
fun ClanDetailScreen(
    clanId: String,
    viewModel: FireEdgeXViewModel,
    onBack: () -> Unit
) {
    val clan by viewModel.observeClan(clanId).collectAsStateWithLifecycle(initialValue = null)
    val members by viewModel.observeClanMembers(clanId).collectAsStateWithLifecycle(initialValue = emptyList())
    val messages by viewModel.observeClanMessages(clanId).collectAsStateWithLifecycle(initialValue = emptyList())
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    var chatInput by remember { mutableStateOf("") }
    val myMember = remember(members, currentUser) { members.find { it.userId == currentUser?.id } }

    Scaffold(
        containerColor = ObsidianBg,
        topBar = {
            SubScreenTopBar(title = clan?.let { "[${it.tag}] ${it.name}" } ?: "Clan", onBack = onBack)
        }
    ) { padding ->
        val c = clan
        if (c == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AmberGold)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).background(ObsidianBg),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ObsidianCard(highlightColor = AmberGold) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill("[${c.tag}]", AmberGold)
                        StatusPill("LVL ${EsportsConstants.clanLevel(c.xp)}", InfoCyan)
                        StatusPill("${members.size}/${c.maxMembers}", TextSecondary)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(c.name, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Text(c.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Spacer(Modifier.height(10.dp))
                    if (myMember == null) {
                        Button(
                            onClick = { viewModel.joinClan(c.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianBg),
                            modifier = Modifier.fillMaxWidth().testTag("join_clan_button")
                        ) { Text("Join Clan") }
                    } else if (myMember.role != "leader") {
                        OutlinedButton(
                            onClick = { viewModel.leaveClan(c.id) },
                            modifier = Modifier.fillMaxWidth().testTag("leave_clan_button")
                        ) { Text("Leave Clan", color = CrimsonAccent) }
                    }
                }
            }

            item { SectionHeader(title = "Roster", subtitle = "${members.size} active players") }
            items(members, key = { it.id }) { m ->
                val roleColor = when (m.role) {
                    "leader" -> AmberGold
                    "co_leader" -> CrimsonAccent
                    else -> TextSecondary
                }
                val roleLabel = ClanRole.entries.find { it.code == m.role }?.label ?: "Member"
                ObsidianCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${m.username} (${m.ffIgn})", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            StatusPill(roleLabel, roleColor)
                        }
                        if (myMember?.role == "leader" && m.role != "leader") {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                TextButton(onClick = { viewModel.toggleClanCoLeader(c.id, m.userId) }) {
                                    Text(if (m.role == "co_leader") "Demote" else "Promote", color = AmberGold)
                                }
                                TextButton(onClick = { viewModel.kickClanMember(c.id, m.userId) }) {
                                    Text("Kick", color = CrimsonAccent)
                                }
                            }
                        }
                    }
                }
            }

            item { SectionHeader(title = "Clan Chat", subtitle = "Coordinate scrims & custom rooms") }
            items(messages, key = { it.id }) { msg ->
                ObsidianCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(msg.senderName, style = MaterialTheme.typography.labelLarge, color = AmberGold)
                        Text(Formatters.fmtRel(msg.createdAt), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(msg.body, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                }
            }

            if (myMember != null) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = chatInput,
                            onValueChange = { chatInput = it },
                            label = { Text("Message clan...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("clan_chat_input")
                        )
                        IconButton(
                            onClick = {
                                viewModel.sendClanMessage(c.id, chatInput)
                                chatInput = ""
                            },
                            modifier = Modifier.testTag("clan_chat_send")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = AmberGold)
                        }
                    }
                }
            }
        }
    }
}
