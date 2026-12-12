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
import com.example.data.model.TxnType
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.FireEdgeXViewModel

@Composable
fun WalletScreen(viewModel: FireEdgeXViewModel) {
    val user by viewModel.currentUser.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val txns by viewModel.transactions.collectAsStateWithLifecycle()
    val deposits by viewModel.myDeposits.collectAsStateWithLifecycle()
    val withdrawals by viewModel.myWithdrawals.collectAsStateWithLifecycle()

    var tab by remember { mutableStateOf(0) } // 0=Ledger, 1=Requests
    var promoInput by remember { mutableStateOf("") }
    var showDepositDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Balance Card
        item {
            ObsidianCard(highlightColor = AmberGold) {
                Text("ARENA WALLET", style = MaterialTheme.typography.labelSmall, color = AmberGold)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = Formatters.inr(user?.walletBalance ?: 0.0),
                    style = MaterialTheme.typography.displayLarge,
                    color = TextPrimary
                )
                if ((user?.wagerRequired ?: 0.0) > 0.0) {
                    Text(
                        text = "Playthrough remaining before withdrawal: ${Formatters.inr(user?.wagerRequired ?: 0.0)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmWarning
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { showDepositDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianBg),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("wallet_add_funds_button")
                    ) {
                        Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Funds")
                    }
                    OutlinedButton(
                        onClick = { showWithdrawDialog = true },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("wallet_withdraw_button")
                    ) {
                        Icon(Icons.Filled.NorthEast, contentDescription = null, tint = AmberGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Withdraw", color = AmberGold)
                    }
                }
            }
        }

        // Daily Streak & Promo Code
        item {
            ObsidianCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Daily Login Streak • Day ${user?.currentStreak ?: 1}",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "Claim ${Formatters.inr(settings.streakReward)} daily bonus (Best: ${user?.longestStreak ?: 1}d)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Button(
                        onClick = { viewModel.claimLoginStreak() },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = ObsidianBg),
                        modifier = Modifier.testTag("claim_streak_button")
                    ) {
                        Text("Claim")
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = ObsidianBorder)
                Text("Redeem Promo Code (try FIRE50)", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = promoInput,
                        onValueChange = { promoInput = it },
                        label = { Text("Promo Code") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("wallet_promo_input")
                    )
                    Button(
                        onClick = {
                            viewModel.redeemPromo(promoInput)
                            promoInput = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianBg),
                        modifier = Modifier.height(50.dp).testTag("wallet_promo_apply_button")
                    ) {
                        Text("Apply")
                    }
                }
            }
        }

        // Tabs: Ledger vs Requests
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    label = { Text("Transactions (${txns.size})") },
                    modifier = Modifier.testTag("wallet_tab_ledger")
                )
                FilterChip(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    label = { Text("Requests (${deposits.size + withdrawals.size})") },
                    modifier = Modifier.testTag("wallet_tab_requests")
                )
            }
        }

        if (tab == 0) {
            if (txns.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.ReceiptLong,
                        title = "No Transactions Yet",
                        subtitle = "Your deposits, tournament entries, and winnings appear here."
                    )
                }
            } else {
                items(txns, key = { it.id }) { tx ->
                    val positive = tx.amount >= 0
                    val label = TxnType.entries.find { it.code == tx.type }?.label ?: tx.type.uppercase()
                    ObsidianCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tx.note, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text("$label • ${Formatters.fmtDate(tx.createdAt)}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = (if (positive) "+" else "") + Formatters.inr(tx.amount),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (positive) EmeraldSuccess else CrimsonAccent
                                )
                                Text("Bal: ${Formatters.inr(tx.balanceAfter)}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                        }
                    }
                }
            }
        } else {
            items(deposits, key = { it.id }) { dep ->
                val color = when (dep.status) {
                    "approved" -> EmeraldSuccess
                    "rejected" -> DangerRed
                    else -> WarmWarning
                }
                ObsidianCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Deposit ${Formatters.inr(dep.baseAmount)}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("UTR: ${dep.transactionId} • ${Formatters.fmtDate(dep.createdAt)}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                        StatusPill(dep.status.uppercase(), color)
                    }
                }
            }
            items(withdrawals, key = { it.id }) { wd ->
                val color = when (wd.status) {
                    "approved" -> EmeraldSuccess
                    "rejected" -> DangerRed
                    else -> WarmWarning
                }
                ObsidianCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Withdraw ${Formatters.inr(wd.amount)}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("${wd.method.uppercase()} -> ${wd.destinationLabel}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            wd.giftCardCode?.let { Text("Code: $it", style = MaterialTheme.typography.labelLarge, color = AmberGold) }
                        }
                        StatusPill(wd.status.uppercase(), color)
                    }
                }
            }
        }
    }

    if (showDepositDialog) {
        DepositDialog(
            upiId = settings.upiId,
            payeeName = settings.upiPayeeName,
            cashbackPct = settings.depositCashbackPercent,
            minDeposit = settings.minDeposit,
            maxDeposit = settings.maxDeposit,
            onDismiss = { showDepositDialog = false },
            onSubmit = { amt, utr, uri ->
                viewModel.submitDeposit(amt, utr, uri)
                showDepositDialog = false
            }
        )
    }

    if (showWithdrawDialog) {
        WithdrawDialog(
            minWd = settings.withdrawalMin,
            maxWd = settings.withdrawalMax,
            kycThreshold = settings.kycThreshold,
            onDismiss = { showWithdrawDialog = false },
            onSubmit = { amt, method, dest ->
                viewModel.submitWithdrawal(amt, method, dest)
                showWithdrawDialog = false
            }
        )
    }
}

@Composable
private fun DepositDialog(
    upiId: String,
    payeeName: String,
    cashbackPct: Double,
    minDeposit: Double,
    maxDeposit: Double,
    onDismiss: () -> Unit,
    onSubmit: (Double, String, String?) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var amount by remember { mutableStateOf("100") }
    var utr by remember { mutableStateOf("") }
    var screenshotUri by remember { mutableStateOf<Uri?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        screenshotUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text("Add Funds via UPI (+${cashbackPct.toInt()}% Bonus)", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(color = ObsidianSurface, shape = MaterialTheme.shapes.medium) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(payeeName, style = MaterialTheme.typography.labelLarge, color = AmberGold)
                            Text(upiId, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        }
                        TextButton(onClick = { clipboard.setText(AnnotatedString(upiId)) }) {
                            Text("Copy UPI", color = AmberGold)
                        }
                    }
                }
                // TODO: Replace manual UTR verification with live payment gateway webhook reconciliation when deployed.
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { c -> c.isDigit() } },
                    label = { Text("Amount ₹ (${minDeposit.toInt()} - ${maxDeposit.toInt()})") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("deposit_amount_input")
                )
                OutlinedTextField(
                    value = utr,
                    onValueChange = { utr = it },
                    label = { Text("UPI UTR / Reference Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("deposit_utr_input")
                )
                OutlinedButton(
                    onClick = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Image, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (screenshotUri != null) "Payment Proof Attached" else "Attach Payment Screenshot")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(amount.toDoubleOrNull() ?: 0.0, utr, screenshotUri?.toString()) },
                colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianBg),
                modifier = Modifier.testTag("confirm_deposit_button")
            ) { Text("Submit Request") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun WithdrawDialog(
    minWd: Double,
    maxWd: Double,
    kycThreshold: Double,
    onDismiss: () -> Unit,
    onSubmit: (Double, String, String) -> Unit
) {
    var amount by remember { mutableStateOf("100") }
    var method by remember { mutableStateOf("upi") }
    var destination by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text("Withdraw Winnings", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Min ${Formatters.inr(minWd)} • Max ${Formatters.inr(maxWd)}. KYC required at ${Formatters.inr(kycThreshold)}+.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("upi" to "UPI", "bank" to "Bank", "gift_card" to "Play Code").forEach { (k, label) ->
                        FilterChip(selected = method == k, onClick = { method = k }, label = { Text(label) })
                    }
                }
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { c -> c.isDigit() } },
                    label = { Text("Amount ₹") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("withdraw_amount_input")
                )
                OutlinedTextField(
                    value = destination,
                    onValueChange = { destination = it },
                    label = {
                        Text(
                            when (method) {
                                "bank" -> "Account No / IFSC"
                                "gift_card" -> "Email for Redeem Code"
                                else -> "UPI ID (e.g. name@okaxis)"
                            }
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("withdraw_dest_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(amount.toDoubleOrNull() ?: 0.0, method, destination) },
                colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianBg),
                modifier = Modifier.testTag("confirm_withdraw_button")
            ) { Text("Request Payout") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
