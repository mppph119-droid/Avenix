package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.EsportsConstants
import com.example.data.model.Formatters
import com.example.ui.components.ObsidianCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.*
import com.example.ui.viewmodel.FireEdgeXViewModel

@Composable
fun AdminScreen(
    viewModel: FireEdgeXViewModel,
    onBack: () -> Unit
) {
    val tournaments by viewModel.tournaments.collectAsStateWithLifecycle()
    val deposits by viewModel.allDeposits.collectAsStateWithLifecycle()
    val withdrawals by viewModel.allWithdrawals.collectAsStateWithLifecycle()
    val kycs by viewModel.allKyc.collectAsStateWithLifecycle()
    val pvps by viewModel.pvpChallenges.collectAsStateWithLifecycle()
    val orders by viewModel.allStoreOrders.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    var section by remember { mutableStateOf(0) } // 0=Tournaments, 1=Finance/KYC, 2=PvP Disputes, 3=Store, 4=Settings
    var showCreateTournament by remember { mutableStateOf(false) }
    var roomTargetTid by remember { mutableStateOf<String?>(null) }
    var showCreateListing by remember { mutableStateOf(false) }

    var broadcastTitle by remember { mutableStateOf("") }
    var broadcastBody by remember { mutableStateOf("") }

    Scaffold(
        containerColor = ObsidianBg,
        topBar = { SubScreenTopBar(title = "Staff & Admin Operations", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).background(ObsidianBg),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        0 to "Tournaments",
                        1 to "Finance & KYC",
                        2 to "PvP Disputes",
                        3 to "FF Store",
                        4 to "Controls"
                    ).forEach { (idx, label) ->
                        FilterChip(
                            selected = section == idx,
                            onClick = { section = idx },
                            label = { Text(label) },
                            modifier = Modifier.testTag("admin_tab_$idx")
                        )
                    }
                }
            }

            when (section) {
                0 -> {
                    item {
                        SectionHeader(
                            title = "Tournament Control",
                            subtitle = "Host rooms, settle payouts, or refund",
                            actionLabel = "+ Host Match",
                            onAction = { showCreateTournament = true }
                        )
                    }
                    items(tournaments, key = { it.id }) { t ->
                        ObsidianCard(modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(t.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary, modifier = Modifier.weight(1f))
                                StatusPill(t.status.uppercase(), if (t.status == "live") CrimsonAccent else AmberGold)
                            }
                            Text("${t.gameMode} • ${t.map} • ${t.filledSlots}/${t.maxSlots} slots", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Spacer(Modifier.height(8.dp))
                            if (t.status == "upcoming" || t.status == "live") {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(onClick = { roomTargetTid = t.id }, modifier = Modifier.weight(1f)) {
                                        Text("Broadcast Room")
                                    }
                                    Button(
                                        onClick = { viewModel.adminCompleteTournament(t.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = ObsidianBg),
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Settle") }
                                    OutlinedButton(onClick = { viewModel.adminCancelTournament(t.id) }) {
                                        Text("Refund", color = CrimsonAccent)
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    item { SectionHeader(title = "Pending Deposits", subtitle = "${deposits.count { it.status == "pending" }} awaiting verification") }
                    items(deposits, key = { it.id }) { d ->
                        ObsidianCard(modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("${d.username} • ${Formatters.inr(d.baseAmount)}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text("UTR: ${d.transactionId}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                }
                                StatusPill(d.status.uppercase(), if (d.status == "approved") EmeraldSuccess else if (d.status == "rejected") DangerRed else WarmWarning)
                            }
                            if (d.status == "pending") {
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { viewModel.adminReviewDeposit(d.id, true) },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = ObsidianBg),
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Approve") }
                                    OutlinedButton(onClick = { viewModel.adminReviewDeposit(d.id, false) }, modifier = Modifier.weight(1f)) {
                                        Text("Reject", color = CrimsonAccent)
                                    }
                                }
                            }
                        }
                    }

                    item { SectionHeader(title = "Pending Withdrawals", subtitle = "${withdrawals.count { it.status == "pending" }} queued") }
                    items(withdrawals, key = { it.id }) { w ->
                        ObsidianCard(modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("${w.username} • ${Formatters.inr(w.amount)}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text("${w.method.uppercase()} -> ${w.destinationLabel}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                }
                                StatusPill(w.status.uppercase(), if (w.status == "approved") EmeraldSuccess else if (w.status == "rejected") DangerRed else WarmWarning)
                            }
                            if (w.status == "pending") {
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { viewModel.adminReviewWithdrawal(w.id, true) },
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = ObsidianBg),
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Approve") }
                                    OutlinedButton(onClick = { viewModel.adminReviewWithdrawal(w.id, false) }, modifier = Modifier.weight(1f)) {
                                        Text("Reject & Refund", color = CrimsonAccent)
                                    }
                                }
                            }
                        }
                    }

                    item { SectionHeader(title = "KYC Submissions", subtitle = "${kycs.count { it.status == "pending" }} pending") }
                    items(kycs, key = { it.id }) { k ->
                        ObsidianCard(modifier = Modifier.fillMaxWidth()) {
                            Text("${k.username} • ${k.fullName}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Aadhaar ****${k.aadhaarLast4} • PAN ${k.panNo}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            if (k.status == "pending") {
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { viewModel.adminReviewKyc(k.id, true) }, modifier = Modifier.weight(1f)) { Text("Approve") }
                                    OutlinedButton(onClick = { viewModel.adminReviewKyc(k.id, false) }, modifier = Modifier.weight(1f)) { Text("Reject") }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item { SectionHeader(title = "PvP Disputes", subtitle = "Award winners for contested lobbies") }
                    val activePvps = pvps.filter { it.disputed || it.status == "submitted" }
                    items(activePvps, key = { it.id }) { p ->
                        ObsidianCard(highlightColor = DangerRed, modifier = Modifier.fillMaxWidth()) {
                            Text(p.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text("${p.challengerIgn} vs ${p.opponentIgn ?: "-"} • Prize ${Formatters.inr(p.prizeAmount)}", style = MaterialTheme.typography.bodyMedium, color = AmberGold)
                            p.disputeReason?.let { Text("Reason: $it", style = MaterialTheme.typography.bodyMedium, color = DangerRed) }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { viewModel.adminResolvePvp(p.id, p.challengerId, "Admin awarded challenger") },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Award ${p.challengerIgn}") }
                                p.opponentId?.let { oppId ->
                                    OutlinedButton(
                                        onClick = { viewModel.adminResolvePvp(p.id, oppId, "Admin awarded opponent") },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Award ${p.opponentIgn}") }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    item {
                        SectionHeader(
                            title = "FF Store Orders & Listings",
                            subtitle = "Deliver sold IDs or add new listings",
                            actionLabel = "+ Add Listing",
                            onAction = { showCreateListing = true }
                        )
                    }
                    items(orders, key = { it.id }) { o ->
                        ObsidianCard(modifier = Modifier.fillMaxWidth()) {
                            Text("${o.listingTitle} (${o.buyerName})", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Paid ${Formatters.inr(o.pricePaid)} • Status: ${o.status.uppercase()}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            if (o.status == "pending") {
                                Spacer(Modifier.height(8.dp))
                                Button(
                                    onClick = { viewModel.adminDeliverOrder(o.id, "Login credentials sent to verified email & inbox.") },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = ObsidianBg)
                                ) { Text("Mark Delivered") }
                            }
                        }
                    }
                }

                4 -> {
                    item {
                        ObsidianCard {
                            Text("Platform Kill Switches", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Spacer(Modifier.height(8.dp))
                            SwitchRow("Maintenance Mode", settings.maintenanceMode) {
                                viewModel.adminUpdateSettings(settings.copy(maintenanceMode = it, killSwitchMessage = "Scheduled server maintenance in progress."))
                            }
                            SwitchRow("Block Match Joins", settings.blockJoins) {
                                viewModel.adminUpdateSettings(settings.copy(blockJoins = it))
                            }
                            SwitchRow("Block Deposits", settings.blockDeposits) {
                                viewModel.adminUpdateSettings(settings.copy(blockDeposits = it))
                            }
                            SwitchRow("Block Withdrawals", settings.blockWithdrawals) {
                                viewModel.adminUpdateSettings(settings.copy(blockWithdrawals = it))
                            }
                            SwitchRow("PvP Arena Enabled", settings.pvpEnabled) {
                                viewModel.adminUpdateSettings(settings.copy(pvpEnabled = it))
                            }
                        }
                    }
                    item {
                        ObsidianCard {
                            Text("Send Global Broadcast", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(value = broadcastTitle, onValueChange = { broadcastTitle = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(value = broadcastBody, onValueChange = { broadcastBody = it }, label = { Text("Message") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    viewModel.adminSendBroadcast(broadcastTitle, broadcastBody)
                                    broadcastTitle = ""
                                    broadcastBody = ""
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianBg),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Broadcast Notification") }
                        }
                    }
                }
            }
        }
    }

    if (showCreateTournament) {
        HostTournamentDialog(
            onDismiss = { showCreateTournament = false },
            onCreate = { title, gm, mode, map, fee, prize, killBonus, slots ->
                viewModel.adminCreateTournament(title, gm, mode, map, fee, prize, killBonus, slots, 30)
                showCreateTournament = false
            }
        )
    }

    if (roomTargetTid != null) {
        BroadcastRoomDialog(
            onDismiss = { roomTargetTid = null },
            onSend = { rId, rPass ->
                viewModel.adminBroadcastRoom(roomTargetTid!!, rId, rPass)
                roomTargetTid = null
            }
        )
    }

    if (showCreateListing) {
        CreateListingDialog(
            onDismiss = { showCreateListing = false },
            onCreate = { title, price, lvl, rank, guns ->
                viewModel.adminCreateListing(title, price, lvl, rank, "India", "Google", guns)
                showCreateListing = false
            }
        )
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun HostTournamentDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String, Double, Double, Double, Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var gameMode by remember { mutableStateOf("BR") }
    var mode by remember { mutableStateOf("solo") }
    var map by remember { mutableStateOf(EsportsConstants.PVP_MAPS.first()) }
    var fee by remember { mutableStateOf("30") }
    var prize by remember { mutableStateOf("1000") }
    var killBonus by remember { mutableStateOf("15") }
    var slots by remember { mutableStateOf("48") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text("Host New Tournament", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("BR", "CS", "Lone Wolf").forEach { gm ->
                        FilterChip(selected = gameMode == gm, onClick = { gameMode = gm }, label = { Text(gm) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("solo", "duo", "squad").forEach { m ->
                        FilterChip(selected = mode == m, onClick = { mode = m }, label = { Text(m.uppercase()) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = fee, onValueChange = { fee = it.filter { c -> c.isDigit() } }, label = { Text("Entry ₹") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = prize, onValueChange = { prize = it.filter { c -> c.isDigit() } }, label = { Text("Prize ₹") }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = killBonus, onValueChange = { killBonus = it.filter { c -> c.isDigit() } }, label = { Text("Per Kill ₹") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = slots, onValueChange = { slots = it.filter { c -> c.isDigit() } }, label = { Text("Slots") }, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCreate(
                        title, gameMode, mode, map,
                        fee.toDoubleOrNull() ?: 0.0,
                        prize.toDoubleOrNull() ?: 500.0,
                        killBonus.toDoubleOrNull() ?: 10.0,
                        slots.toIntOrNull() ?: 48
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianBg)
            ) { Text("Publish") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun BroadcastRoomDialog(onDismiss: () -> Unit, onSend: (String, String) -> Unit) {
    var roomId by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text("Broadcast Room Credentials", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = roomId, onValueChange = { roomId = it }, label = { Text("Room ID") }, singleLine = true)
                OutlinedTextField(value = pass, onValueChange = { pass = it }, label = { Text("Room Password") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = { onSend(roomId, pass) },
                colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianBg)
            ) { Text("Reveal & Notify") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun CreateListingDialog(onDismiss: () -> Unit, onCreate: (String, Double, Int, String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("999") }
    var level by remember { mutableStateOf("65") }
    var rank by remember { mutableStateOf("Heroic") }
    var guns by remember { mutableStateOf("AK47 Draco, Cobra MP40") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text("Add FF ID Store Listing", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // TODO: Integrate Firebase AI Logic / Gemini vision analysis for auto-filling fields from uploaded screenshots.
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Listing Title") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = price, onValueChange = { price = it.filter { c -> c.isDigit() } }, label = { Text("Price ₹") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = level, onValueChange = { level = it.filter { c -> c.isDigit() } }, label = { Text("Level") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = rank, onValueChange = { rank = it }, label = { Text("Rank") }, singleLine = true)
                OutlinedTextField(value = guns, onValueChange = { guns = it }, label = { Text("Evo Guns (comma separated)") })
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(title, price.toDoubleOrNull() ?: 999.0, level.toIntOrNull() ?: 60, rank, guns) },
                colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianBg)
            ) { Text("Publish") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
