package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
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
import com.example.ui.components.ObsidianCard
import com.example.ui.components.StatTile
import com.example.ui.components.StatusPill
import com.example.ui.theme.*
import com.example.ui.viewmodel.FireEdgeXViewModel

@Composable
fun ProfileScreen(
    viewModel: FireEdgeXViewModel,
    onOpenSupport: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenAdmin: () -> Unit,
    onSignedOut: () -> Unit
) {
    val user by viewModel.currentUser.collectAsStateWithLifecycle()
    val kyc by viewModel.myKyc.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current

    var username by remember(user?.id) { mutableStateOf(user?.username ?: "") }
    var ffIgn by remember(user?.id) { mutableStateOf(user?.ffIgn ?: "") }
    var ffUid by remember(user?.id) { mutableStateOf(user?.ffUid ?: "") }
    var phone by remember(user?.id) { mutableStateOf(user?.phone ?: "") }

    var showKycDialog by remember { mutableStateOf(false) }
    var policyTopic by remember { mutableStateOf<String?>(null) }

    val u = user ?: return

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Player Identity & Stats
        item {
            ObsidianCard(highlightColor = AmberGold) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(u.username, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        Text("${u.ffIgn} • UID ${u.ffUid}", style = MaterialTheme.typography.bodyMedium, color = AmberGold)
                        Text(u.email, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    StatusPill(u.role, if (u.role == "USER") InfoCyan else CrimsonAccent)
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatTile("WINS", "${u.totalWins}", EmeraldSuccess, Modifier.weight(1f))
                    StatTile("KILLS", "${u.totalKills}", CrimsonAccent, Modifier.weight(1f))
                    StatTile("EARNED", Formatters.inr(u.totalEarnings), AmberGoldBright, Modifier.weight(1f))
                }
            }
        }

        // Staff / Admin Console Entry
        if (u.role == "ADMIN" || u.role == "SUPER_ADMIN" || u.role == "STAFF") {
            item {
                Button(
                    onClick = onOpenAdmin,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAccent, contentColor = TextPrimary),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("open_admin_console_button")
                ) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Open ${u.role} Operations Console")
                }
            }
        }

        // Edit Profile & Game ID
        item {
            ObsidianCard {
                Text("Game Profile Settings", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("profile_username_input")
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ffIgn,
                        onValueChange = { ffIgn = it },
                        label = { Text("Free Fire IGN") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("profile_ign_input")
                    )
                    OutlinedTextField(
                        value = ffUid,
                        onValueChange = { ffUid = it },
                        label = { Text("Free Fire UID") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("profile_uid_input")
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("profile_phone_input")
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { viewModel.updateProfile(username, ffIgn, ffUid, phone) },
                    colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianBg),
                    modifier = Modifier.fillMaxWidth().testTag("profile_save_button")
                ) { Text("Save Profile") }
            }
        }

        // KYC & Referrals
        item {
            ObsidianCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("KYC Verification", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Text(
                            "Status: ${(kyc?.status ?: u.kycStatus).uppercase()}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = when (kyc?.status ?: u.kycStatus) {
                                "approved" -> EmeraldSuccess
                                "pending" -> WarmWarning
                                "rejected" -> DangerRed
                                else -> TextSecondary
                            }
                        )
                    }
                    OutlinedButton(
                        onClick = { showKycDialog = true },
                        modifier = Modifier.testTag("open_kyc_button")
                    ) {
                        Text(if (u.kycStatus == "approved") "Verified" else "Submit KYC")
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = ObsidianBorder)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Referral Code: ${u.referralCode}", style = MaterialTheme.typography.titleMedium, color = AmberGold)
                        Text("Invite friends & both earn ₹25 bonus", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    TextButton(onClick = { clipboard.setText(AnnotatedString(u.referralCode)) }) {
                        Text("Copy", color = AmberGold)
                    }
                }
            }
        }

        // Support, Leaderboard & Demo Role Switcher
        item {
            ObsidianCard {
                Text("Community & Support", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onOpenSupport, modifier = Modifier.weight(1f).testTag("profile_support_btn")) {
                        Icon(Icons.Filled.SupportAgent, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Support Chat")
                    }
                    OutlinedButton(onClick = onOpenLeaderboard, modifier = Modifier.weight(1f).testTag("profile_leaderboard_btn")) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Leaderboard")
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = ObsidianBorder)
                Text("Switch Demo Role", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { viewModel.quickSwitchAccount("u_player") }, modifier = Modifier.weight(1f)) { Text("Player") }
                    OutlinedButton(onClick = { viewModel.quickSwitchAccount("u_staff") }, modifier = Modifier.weight(1f)) { Text("Staff") }
                    OutlinedButton(onClick = { viewModel.quickSwitchAccount("u_admin") }, modifier = Modifier.weight(1f)) { Text("Admin") }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = ObsidianBorder)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = { policyTopic = "Rules" }) { Text("Rules") }
                    TextButton(onClick = { policyTopic = "Terms" }) { Text("Terms") }
                    TextButton(onClick = { policyTopic = "Privacy" }) { Text("Privacy") }
                    TextButton(onClick = { policyTopic = "Refund" }) { Text("Refund") }
                }
                Spacer(Modifier.height(4.dp))
                OutlinedButton(
                    onClick = {
                        viewModel.signOut()
                        onSignedOut()
                    },
                    modifier = Modifier.fillMaxWidth().testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = CrimsonAccent)
                    Spacer(Modifier.width(6.dp))
                    Text("Sign Out", color = CrimsonAccent)
                }
            }
        }
    }

    if (showKycDialog) {
        KycDialog(
            onDismiss = { showKycDialog = false },
            onSubmit = { name, aadhaar, pan, docUri ->
                viewModel.submitKyc(name, aadhaar, pan, docUri)
                showKycDialog = false
            }
        )
    }

    if (policyTopic != null) {
        AlertDialog(
            onDismissRequest = { policyTopic = null },
            containerColor = ObsidianCard,
            title = { Text("FireEdgeX ${policyTopic}", color = TextPrimary) },
            text = {
                Text(
                    when (policyTopic) {
                        "Rules" -> "1. Emulators, scripts, and teaming in Solo matches result in instant disqualification and account suspension.\n2. Room ID & Password are revealed 15 minutes before start.\n3. Upload clear end-game screenshots for kill/placement verification."
                        "Refund" -> "Unfilled tournaments and cancelled PvP lobbies are automatically refunded 100% to your FireEdgeX wallet. Disputed results are reviewed by staff with screenshot evidence."
                        "Privacy" -> "FireEdgeX stores only your game IGN/UID, transaction ledger, and KYC verification details required for high-value withdrawals."
                        else -> "Participants must be 18+ and comply with regional skill-gaming regulations. Fair play is strictly enforced across all BR, CS, Lone Wolf, and PvP lobbies."
                    },
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { policyTopic = null }) { Text("Close", color = AmberGold) }
            }
        )
    }
}

@Composable
private fun KycDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String?) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var aadhaar4 by remember { mutableStateOf("") }
    var pan by remember { mutableStateOf("") }
    var docUri by remember { mutableStateOf<Uri?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        docUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianCard,
        title = { Text("Submit KYC Verification", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Legal Name") }, singleLine = true)
                OutlinedTextField(
                    value = aadhaar4,
                    onValueChange = { aadhaar4 = it.filter { c -> c.isDigit() }.take(4) },
                    label = { Text("Aadhaar Last 4 Digits") },
                    singleLine = true
                )
                OutlinedTextField(value = pan, onValueChange = { pan = it.uppercase().take(10) }, label = { Text("PAN Number (optional)") }, singleLine = true)
                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.UploadFile, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (docUri != null) "ID Document Attached" else "Attach ID Photo")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(fullName, aadhaar4, pan, docUri?.toString()) },
                colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianBg)
            ) { Text("Submit") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
