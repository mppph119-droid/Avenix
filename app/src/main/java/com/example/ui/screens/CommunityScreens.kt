package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Formatters
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ObsidianCard
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.*
import com.example.ui.viewmodel.FireEdgeXViewModel

@Composable
fun LeaderboardScreen(
    viewModel: FireEdgeXViewModel,
    onBack: () -> Unit
) {
    val profiles by viewModel.allProfiles.collectAsStateWithLifecycle()
    val sorted = remember(profiles) { profiles.sortedByDescending { it.totalEarnings } }

    Scaffold(
        containerColor = ObsidianBg,
        topBar = { SubScreenTopBar(title = "Global Leaderboard", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).background(ObsidianBg),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(sorted, key = { _, p -> p.id }) { idx, p ->
                val rankColor = when (idx) {
                    0 -> AmberGoldBright
                    1 -> InfoCyan
                    2 -> CrimsonSoft
                    else -> TextSecondary
                }
                ObsidianCard(highlightColor = if (idx == 0) AmberGold else ObsidianBorder) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("#${idx + 1}", style = MaterialTheme.typography.headlineMedium, color = rankColor)
                            Column {
                                Text(p.username, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                Text("${p.ffIgn} • ${p.totalWins} Wins • ${p.totalKills} Kills", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                        }
                        Text(Formatters.inr(p.totalEarnings), style = MaterialTheme.typography.titleLarge, color = EmeraldSuccess)
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    viewModel: FireEdgeXViewModel,
    onBack: () -> Unit
) {
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = ObsidianBg,
        topBar = {
            SubScreenTopBar(
                title = "Notifications",
                onBack = onBack,
                actions = {
                    TextButton(
                        onClick = { viewModel.markNotificationsRead() },
                        modifier = Modifier.testTag("mark_all_read_button")
                    ) {
                        Text("Mark all read", color = AmberGold)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).background(ObsidianBg),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (notifications.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.Notifications,
                        title = "All Caught Up",
                        subtitle = "Match room announcements, payouts, and promo alerts appear here."
                    )
                }
            } else {
                items(notifications, key = { it.id }) { n ->
                    ObsidianCard(highlightColor = if (!n.read) AmberGold else ObsidianBorder) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(n.type.uppercase(), if (!n.read) AmberGold else TextMuted)
                            Text(Formatters.fmtRel(n.createdAt), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(n.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(n.body, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
fun SupportScreen(
    viewModel: FireEdgeXViewModel,
    onBack: () -> Unit
) {
    val messages by viewModel.mySupportMessages.collectAsStateWithLifecycle()
    var input by remember { mutableStateOf("") }

    Scaffold(
        containerColor = ObsidianBg,
        topBar = { SubScreenTopBar(title = "Player Support", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).background(ObsidianBg)
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    val isAdmin = msg.senderRole == "admin"
                    ObsidianCard(highlightColor = if (isAdmin) AmberGold else ObsidianBorder) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(msg.senderName, style = MaterialTheme.typography.labelLarge, color = if (isAdmin) AmberGold else InfoCyan)
                            Text(Formatters.fmtRel(msg.createdAt), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(msg.body, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianSurface)
                    .navigationBarsPadding()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("Ask support...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("support_message_input")
                )
                IconButton(
                    onClick = {
                        viewModel.sendSupportMessage(input)
                        input = ""
                    },
                    modifier = Modifier.testTag("support_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = AmberGold)
                }
            }
        }
    }
}
