package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

data class AuthUiCopy(
    val logIn: String,
    val signUp: String,
    val emailLabel: String,
    val emailPlaceholder: String,
    val passwordLabel: String,
    val passwordPlaceholder: String,
    val forgotPassword: String,
    val continueBtn: String,
    val createAccountBtn: String,
    val orLabel: String,
    val continueGoogle: String,
    val continueEmail: String,
    val termsPrefix: String,
    val termsLink: String,
    val andWord: String,
    val privacyLink: String,
    val bannerTitleLead: String,
    val bannerTitleHighlight: String,
    val bannerSub: String
)

fun authCopyForLanguage(language: String): AuthUiCopy = when (language) {
    "हिन्दी" -> AuthUiCopy(
        logIn = "लॉग इन",
        signUp = "साइन अप",
        emailLabel = "ईमेल पता",
        emailPlaceholder = "अपना ईमेल पता दर्ज करें",
        passwordLabel = "पासवर्ड",
        passwordPlaceholder = "अपना पासवर्ड दर्ज करें",
        forgotPassword = "पासवर्ड भूल गए?",
        continueBtn = "जारी रखें",
        createAccountBtn = "खाता बनाएं",
        orLabel = "या",
        continueGoogle = "Google से जारी रखें",
        continueEmail = "ईमेल से जारी रखें",
        termsPrefix = "जारी रखकर, आप हमारी ",
        termsLink = "नियम एवं शर्तें",
        andWord = " और ",
        privacyLink = "गोपनीयता नीति",
        bannerTitleLead = "सर्वश्रेष्ठ Free Fire टूर्नामेंट में जुड़ें ",
        bannerTitleHighlight = "Arena!",
        bannerSub = "प्रतिस्पर्धा करें • जीतें • पुरस्कार पाएं"
    )
    "বাংলা" -> AuthUiCopy(
        logIn = "লগ ইন",
        signUp = "সাইন আপ",
        emailLabel = "ইমেইল ঠিকানা",
        emailPlaceholder = "আপনার ইমেইল ঠিকানা লিখুন",
        passwordLabel = "পাসওয়ার্ড",
        passwordPlaceholder = "আপনার পাসওয়ার্ড লিখুন",
        forgotPassword = "পাসওয়ার্ড ভুলে গেছেন?",
        continueBtn = "চালিয়ে যান",
        createAccountBtn = "অ্যাকাউন্ট তৈরি করুন",
        orLabel = "অথবা",
        continueGoogle = "Google দিয়ে চালিয়ে যান",
        continueEmail = "ইমেইল দিয়ে চালিয়ে যান",
        termsPrefix = "চালিয়ে গেলে, আপনি আমাদের ",
        termsLink = "শর্তাবলী",
        andWord = " এবং ",
        privacyLink = "গোপনীয়তা নীতি",
        bannerTitleLead = "সেরা Free Fire টুর্নামেন্টে যোগ দিন ",
        bannerTitleHighlight = "Arena!",
        bannerSub = "প্রতিযোগিতা • জয় • পুরস্কার অর্জন"
    )
    else -> AuthUiCopy(
        logIn = "Log In",
        signUp = "Sign Up",
        emailLabel = "Email Address",
        emailPlaceholder = "Enter your email address",
        passwordLabel = "Password",
        passwordPlaceholder = "Enter your password",
        forgotPassword = "Forgot Password?",
        continueBtn = "Continue",
        createAccountBtn = "Continue",
        orLabel = "OR",
        continueGoogle = "Continue with Google",
        continueEmail = "Continue with Email",
        termsPrefix = "By continuing, you agree to our ",
        termsLink = "Terms & Conditions",
        andWord = " and ",
        privacyLink = "Privacy Policy",
        bannerTitleLead = "Join the Ultimate Free Fire Tournament ",
        bannerTitleHighlight = "Arena!",
        bannerSub = "Compete • Win • Earn Rewards"
    )
}

@Composable
fun AvenixCrownLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Ambient golden aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NeonYellow.copy(alpha = 0.28f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.55f),
                radius = w * 0.62f
            ),
            radius = w * 0.62f,
            center = Offset(w * 0.5f, h * 0.55f)
        )

        val goldBrush = Brush.verticalGradient(
            colors = listOf(Color(0xFFFFEA70), NeonYellow, AmberGoldDeep)
        )

        // Crown on top
        val crownPath = Path().apply {
            moveTo(w * 0.34f, h * 0.25f)
            lineTo(w * 0.31f, h * 0.08f)
            lineTo(w * 0.43f, h * 0.16f)
            lineTo(w * 0.50f, h * 0.03f)
            lineTo(w * 0.57f, h * 0.16f)
            lineTo(w * 0.69f, h * 0.08f)
            lineTo(w * 0.66f, h * 0.25f)
            close()
        }
        drawPath(crownPath, brush = goldBrush)
        drawPath(
            crownPath,
            color = Color(0xFFFFF7C2),
            style = Stroke(width = 1.5f, join = StrokeJoin.Round)
        )

        // Geometric sharp "A" outer emblem
        val leftWing = Path().apply {
            moveTo(w * 0.50f, h * 0.24f)
            lineTo(w * 0.17f, h * 0.88f)
            lineTo(w * 0.31f, h * 0.88f)
            lineTo(w * 0.50f, h * 0.48f)
            lineTo(w * 0.55f, h * 0.36f)
            close()
        }
        val rightWing = Path().apply {
            moveTo(w * 0.52f, h * 0.24f)
            lineTo(w * 0.83f, h * 0.88f)
            lineTo(w * 0.68f, h * 0.88f)
            lineTo(w * 0.50f, h * 0.49f)
            close()
        }
        val crossSlash = Path().apply {
            moveTo(w * 0.32f, h * 0.72f)
            lineTo(w * 0.66f, h * 0.56f)
            lineTo(w * 0.62f, h * 0.70f)
            lineTo(w * 0.27f, h * 0.83f)
            close()
        }

        drawPath(leftWing, brush = goldBrush)
        drawPath(rightWing, brush = goldBrush)
        drawPath(crossSlash, brush = Brush.horizontalGradient(listOf(AmberGold, Color(0xFFFFF199))))

        // Sharp inner highlight edge
        drawPath(
            leftWing,
            color = Color(0xFFFFF4B8).copy(alpha = 0.65f),
            style = Stroke(width = 1.8f, join = StrokeJoin.Miter)
        )
        drawPath(
            rightWing,
            color = Color(0xFFFFF4B8).copy(alpha = 0.55f),
            style = Stroke(width = 1.8f, join = StrokeJoin.Miter)
        )
    }
}

@Composable
fun GoogleGIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.22f
        val inset = strokeWidth / 2f
        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
        val topLeft = Offset(inset, inset)

        // Red top-left arc
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = -145f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Yellow left arc
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 140f,
            sweepAngle = 75f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Green bottom arc
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 40f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Blue right-bottom arc
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -5f,
            sweepAngle = 55f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Blue center horizontal bar
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.50f, size.height * 0.50f),
            end = Offset(size.width * 0.94f, size.height * 0.50f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Butt
        )
    }
}

@Composable
fun CornerDiagonalAccents(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val leftSlash1 = Path().apply {
            moveTo(0f, h * 0.72f)
            lineTo(w * 0.14f, h)
            lineTo(w * 0.06f, h)
            lineTo(0f, h * 0.87f)
            close()
        }
        val leftSlash2 = Path().apply {
            moveTo(0f, h * 0.62f)
            lineTo(w * 0.06f, h * 0.74f)
            lineTo(w * 0.03f, h * 0.75f)
            lineTo(0f, h * 0.69f)
            close()
        }
        val rightSlash1 = Path().apply {
            moveTo(w, h * 0.72f)
            lineTo(w * 0.86f, h)
            lineTo(w * 0.94f, h)
            lineTo(w, h * 0.87f)
            close()
        }
        val rightSlash2 = Path().apply {
            moveTo(w, h * 0.62f)
            lineTo(w * 0.94f, h * 0.74f)
            lineTo(w * 0.97f, h * 0.75f)
            lineTo(w, h * 0.69f)
            close()
        }

        val slashBrush = Brush.verticalGradient(
            colors = listOf(AmberGold.copy(alpha = 0.75f), NeonYellow)
        )
        drawPath(leftSlash1, brush = slashBrush)
        drawPath(leftSlash2, color = NeonYellow.copy(alpha = 0.8f))
        drawPath(rightSlash1, brush = slashBrush)
        drawPath(rightSlash2, color = NeonYellow.copy(alpha = 0.8f))
    }
}

@Composable
fun AuthFieldBox(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: ImageVector,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    focusRequester: FocusRequester? = null,
    testTagName: String = ""
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF141823))
            .border(1.dp, Color(0xFF30374A), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = leadingIcon,
            contentDescription = label,
            tint = Color(0xFFD6DAE6),
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(10.dp))
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(28.dp)
                .background(Color(0xFF2D3344))
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFB5BCCB),
                fontSize = 11.sp
            )
            Spacer(Modifier.height(2.dp))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = InterFontFamily,
                    fontSize = 14.sp,
                    color = TextPrimary,
                    fontWeight = FontWeight.Medium
                ),
                cursorBrush = SolidColor(NeonYellow),
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                visualTransformation = if (isPassword && !passwordVisible) {
                    PasswordVisualTransformation()
                } else {
                    VisualTransformation.None
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                    .then(if (testTagName.isNotEmpty()) Modifier.testTag(testTagName) else Modifier),
                decorationBox = { innerTextField ->
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF6B7388),
                            fontSize = 14.sp
                        )
                    }
                    innerTextField()
                }
            )
        }
        if (isPassword) {
            IconButton(
                onClick = { passwordVisible = !passwordVisible },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("toggle_password_visibility")
            ) {
                Icon(
                    imageVector = if (passwordVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
                    tint = Color(0xFFAEB5C6),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun ForgotPasswordDialog(
    initialEmail: String,
    onDismiss: () -> Unit,
    onSubmit: (email: String, newPassword: String) -> Unit
) {
    var email by remember { mutableStateOf(initialEmail) }
    var newPassword by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF151923),
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = { Text("Reset Password", style = MaterialTheme.typography.headlineMedium, color = NeonYellow) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Enter your registered email and choose a new password (min 6 characters).",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("reset_email_input")
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("New Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("reset_password_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(email, newPassword) },
                colors = ButtonDefaults.buttonColors(containerColor = NeonYellow, contentColor = ObsidianBg),
                modifier = Modifier.testTag("reset_password_confirm")
            ) {
                Text("Update Password", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
fun GoogleAccountChooserDialog(
    onDismiss: () -> Unit,
    onSelectGoogleAccount: (email: String, displayName: String) -> Unit,
    onQuickSwitchRole: (userId: String) -> Unit
) {
    var customGoogleEmail by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF141823),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    GoogleGIcon(modifier = Modifier.size(20.dp))
                }
                Column {
                    Text("Choose a Google Account", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Text("to continue to Avenix Arena", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GoogleAccountRow(
                    title = "mppph119@gmail.com",
                    subtitle = "Google Account • Instant Sign-In",
                    icon = Icons.Filled.CheckCircle,
                    accent = NeonYellow,
                    tag = "google_pick_primary",
                    onClick = { onSelectGoogleAccount("mppph119@gmail.com", "AvenixPlayer") }
                )
                GoogleAccountRow(
                    title = "player@fireedgex.gg",
                    subtitle = "Player Demo Account • ₹2,450 Wallet",
                    icon = Icons.Filled.SportsEsports,
                    accent = EmeraldSuccess,
                    tag = "google_pick_player",
                    onClick = { onQuickSwitchRole("u_player") }
                )
                GoogleAccountRow(
                    title = "staff@fireedgex.gg",
                    subtitle = "Tournament Host / Staff Account",
                    icon = Icons.Filled.Security,
                    accent = InfoCyan,
                    tag = "google_pick_staff",
                    onClick = { onQuickSwitchRole("u_staff") }
                )
                GoogleAccountRow(
                    title = "admin@fireedgex.gg",
                    subtitle = "Operations Admin Account",
                    icon = Icons.Filled.AdminPanelSettings,
                    accent = PurpleNeon,
                    tag = "google_pick_admin",
                    onClick = { onQuickSwitchRole("u_admin") }
                )
                HorizontalDivider(color = ObsidianBorder, modifier = Modifier.padding(vertical = 4.dp))
                OutlinedTextField(
                    value = customGoogleEmail,
                    onValueChange = { customGoogleEmail = it },
                    label = { Text("Or enter another Google email") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("google_custom_email_input")
                )
            }
        },
        confirmButton = {
            if (customGoogleEmail.isNotBlank()) {
                Button(
                    onClick = { onSelectGoogleAccount(customGoogleEmail.trim(), customGoogleEmail.substringBefore("@")) },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonYellow, contentColor = ObsidianBg),
                    modifier = Modifier.testTag("google_custom_submit")
                ) {
                    Text("Continue", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun GoogleAccountRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color(0xFF1C2230),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
        }
    }
}

@Composable
fun AuthPolicyDialog(
    topic: String,
    onDismiss: () -> Unit
) {
    val body = if (topic == "Terms") {
        "• Players must register with a valid Free Fire UID and IGN.\n" +
            "• Teaming, hacking, emulator bypass, or modified APKs result in instant disqualification and prize forfeiture.\n" +
            "• Room ID & Password unlock 15 minutes prior to match start; report disputes with screenshot proof within 30 minutes.\n" +
            "• Winnings are credited to your Arena wallet upon verification."
    } else {
        "• We store only your Arena account profile, Free Fire UID/IGN, match participation logs, and wallet ledger.\n" +
            "• Payment and KYC verification entries are protected and used strictly for payout compliance.\n" +
            "• You may update your Free Fire profile or sign out at any time from your Profile tab."
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF151923),
        title = {
            Text(
                if (topic == "Terms") "Terms & Conditions" else "Privacy Policy",
                style = MaterialTheme.typography.headlineMedium,
                color = NeonYellow
            )
        },
        text = { Text(body, style = MaterialTheme.typography.bodyMedium, color = TextPrimary) },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = NeonYellow, contentColor = ObsidianBg)
            ) {
                Text("Got It", fontWeight = FontWeight.Bold)
            }
        }
    )
}
