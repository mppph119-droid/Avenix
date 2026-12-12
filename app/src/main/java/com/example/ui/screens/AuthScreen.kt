package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.DoubleArrow
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*
import com.example.ui.viewmodel.FireEdgeXViewModel
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    viewModel: FireEdgeXViewModel,
    onAuthenticated: () -> Unit
) {
    var selectedLanguage by remember { mutableStateOf("English") }
    var languageMenuExpanded by remember { mutableStateOf(false) }
    val copy = remember(selectedLanguage) { authCopyForLanguage(selectedLanguage) }

    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var ffIgn by remember { mutableStateOf("") }
    var ffUid by remember { mutableStateOf("") }
    var referralCode by remember { mutableStateOf("") }

    var showForgotDialog by remember { mutableStateOf(false) }
    var showGoogleChooser by remember { mutableStateOf(false) }
    var policyTopic by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val emailFocusRequester = remember { FocusRequester() }

    val infiniteTransition = rememberInfiniteTransition(label = "auth_cta_shimmer")
    val shimmerShift by infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_shift"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07090E))
    ) {
        // Full-bleed epic gaming hero backdrop
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.hero_arena_bg_1796949082346),
                contentDescription = "Avenix Esports Arena Hero",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Left warm amber-gold atmospheric highlight & right neon-purple rim glow
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                AmberGold.copy(alpha = 0.24f),
                                Color.Transparent,
                                PurpleNeon.copy(alpha = 0.28f)
                            )
                        )
                    )
            )
            // Bottom fade into deep obsidian canvas
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0x8807090E),
                                0.38f to Color(0x3307090E),
                                0.78f to Color(0xCC07090E),
                                1.0f to Color(0xFF07090E)
                            )
                        )
                    )
            )
        }

        // Scrollable Auth Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top-right Language selector pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Box {
                    Surface(
                        onClick = { languageMenuExpanded = true },
                        color = Color(0xB8141824),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color(0x4DFFFFFF)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("language_selector_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Language,
                                contentDescription = "Language",
                                tint = TextPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = selectedLanguage,
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary,
                                fontSize = 13.sp
                            )
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = "Select Language",
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = languageMenuExpanded,
                        onDismissRequest = { languageMenuExpanded = false },
                        containerColor = Color(0xFF171B26)
                    ) {
                        listOf("English", "हिन्दी", "বাংলা").forEach { lang ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = lang,
                                        color = if (lang == selectedLanguage) NeonYellow else TextPrimary,
                                        fontWeight = if (lang == selectedLanguage) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    selectedLanguage = lang
                                    languageMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(26.dp))

            // Hero Crown Emblem + AVENIX Metallic Branding
            AvenixCrownLogo(modifier = Modifier.size(104.dp))

            Text(
                text = "AVENIX",
                style = TextStyle(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 42.sp,
                    letterSpacing = 3.sp,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFFFFF), Color(0xFFE3E7F0), Color(0xFF9EA6B8))
                    )
                ),
                modifier = Modifier.offset(y = (-6).dp)
            )
            Text(
                text = "ESPORTS TOURNAMENTS",
                style = TextStyle(
                    fontFamily = RajdhaniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic,
                    fontSize = 13.sp,
                    letterSpacing = 3.2.sp,
                    color = TextPrimary
                ),
                modifier = Modifier.offset(y = (-6).dp)
            )

            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.5.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, NeonYellow.copy(alpha = 0.9f))
                            )
                        )
                )
                Text(
                    text = "PLAY. COMPETE. DOMINATE.",
                    style = TextStyle(
                        fontFamily = RajdhaniFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        fontSize = 12.sp,
                        letterSpacing = 1.6.sp,
                        color = TextPrimary
                    )
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.5.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(NeonYellow.copy(alpha = 0.9f), Color.Transparent)
                            )
                        )
                )
            }

            Spacer(Modifier.height(14.dp))

            // Glowing Gold-Bordered Dark Glass Auth Card
            val cardShape = RoundedCornerShape(24.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .shadow(
                        elevation = 20.dp,
                        shape = cardShape,
                        ambientColor = NeonYellow.copy(alpha = 0.25f * glowPulse),
                        spotColor = AmberGold.copy(alpha = 0.35f * glowPulse)
                    )
                    .clip(cardShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xEB131620), Color(0xF50B0D14))
                        )
                    )
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                NeonYellow.copy(alpha = 0.85f),
                                AmberGold.copy(alpha = 0.35f),
                                PurpleNeon.copy(alpha = 0.45f),
                                NeonYellow.copy(alpha = 0.65f)
                            )
                        ),
                        shape = cardShape
                    )
                    .padding(16.dp)
            ) {
                // Segmented Log In / Sign Up Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF1A1E2A))
                        .border(1.dp, Color(0xFF2B3144), RoundedCornerShape(18.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AuthModeTab(
                        selected = !isSignUp,
                        label = copy.logIn,
                        icon = Icons.Filled.Person,
                        tag = "auth_signin_tab",
                        modifier = Modifier.weight(1f),
                        onClick = { isSignUp = false }
                    )
                    AuthModeTab(
                        selected = isSignUp,
                        label = copy.signUp,
                        icon = Icons.Filled.PersonAdd,
                        tag = "auth_signup_tab",
                        modifier = Modifier.weight(1f),
                        onClick = { isSignUp = true }
                    )
                }

                Spacer(Modifier.height(14.dp))

                AuthFieldBox(
                    value = email,
                    onValueChange = { email = it },
                    label = copy.emailLabel,
                    placeholder = copy.emailPlaceholder,
                    leadingIcon = Icons.Outlined.Email,
                    keyboardType = KeyboardType.Email,
                    focusRequester = emailFocusRequester,
                    testTagName = "auth_email_input"
                )

                Spacer(Modifier.height(10.dp))

                AuthFieldBox(
                    value = password,
                    onValueChange = { password = it },
                    label = copy.passwordLabel,
                    placeholder = copy.passwordPlaceholder,
                    leadingIcon = Icons.Filled.Lock,
                    isPassword = true,
                    keyboardType = KeyboardType.Password,
                    testTagName = "auth_password_input"
                )

                AnimatedVisibility(visible = isSignUp) {
                    Column(
                        modifier = Modifier.padding(top = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AuthFieldBox(
                            value = username,
                            onValueChange = { username = it },
                            label = "Arena Username",
                            placeholder = "Choose your gamer username",
                            leadingIcon = Icons.Filled.Badge,
                            testTagName = "auth_username_input"
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AuthFieldBox(
                                value = ffIgn,
                                onValueChange = { ffIgn = it },
                                label = "Free Fire IGN",
                                placeholder = "In-game name",
                                leadingIcon = Icons.Filled.SportsEsports,
                                modifier = Modifier.weight(1f),
                                testTagName = "auth_ign_input"
                            )
                            AuthFieldBox(
                                value = ffUid,
                                onValueChange = { ffUid = it },
                                label = "FF UID",
                                placeholder = "Player UID",
                                leadingIcon = Icons.Filled.Tag,
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.weight(1f),
                                testTagName = "auth_uid_input"
                            )
                        }
                        AuthFieldBox(
                            value = referralCode,
                            onValueChange = { referralCode = it },
                            label = "Referral Code (Optional)",
                            placeholder = "Enter invite code",
                            leadingIcon = Icons.Filled.CardGiftcard,
                            testTagName = "auth_referral_input"
                        )
                    }
                }

                // Forgot Password link
                if (!isSignUp) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Text(
                            text = copy.forgotPassword,
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonYellow,
                            fontSize = 13.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showForgotDialog = true }
                                .minimumInteractiveComponentSize()
                                .padding(horizontal = 6.dp, vertical = 10.dp)
                                .testTag("forgot_password_btn")
                        )
                    }
                } else {
                    Spacer(Modifier.height(14.dp))
                }

                // Animated Primary Neon Gold Continue Button
                val ctaInteraction = remember { MutableInteractionSource() }
                val ctaPressed by ctaInteraction.collectIsPressedAsState()
                val ctaScale by animateFloatAsState(
                    targetValue = if (ctaPressed) 0.97f else 1f,
                    label = "cta_scale"
                )
                val ctaBrush = Brush.linearGradient(
                    colors = listOf(
                        NeonYellow,
                        Color(0xFFFFE566),
                        AmberGoldBright,
                        NeonYellow
                    ),
                    start = Offset(shimmerShift * 500f - 180f, 0f),
                    end = Offset(shimmerShift * 500f + 220f, 120f)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .scale(ctaScale)
                        .shadow(
                            elevation = (10 + 6 * glowPulse).dp,
                            shape = RoundedCornerShape(28.dp),
                            ambientColor = NeonYellow.copy(alpha = 0.65f),
                            spotColor = NeonYellow.copy(alpha = 0.75f)
                        )
                        .clip(RoundedCornerShape(28.dp))
                        .background(ctaBrush)
                        .clickable(
                            interactionSource = ctaInteraction,
                            indication = ripple(color = Color(0xFF0A0D14))
                        ) {
                            if (isSignUp) {
                                viewModel.signUp(
                                    email = email,
                                    password = password,
                                    username = username,
                                    ffIgn = ffIgn,
                                    ffUid = ffUid,
                                    referralCode = referralCode,
                                    onDone = onAuthenticated
                                )
                            } else {
                                viewModel.signIn(email, password, onAuthenticated)
                            }
                        }
                        .testTag("auth_submit_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RocketLaunch,
                            contentDescription = null,
                            tint = Color(0xFF090C12),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (isSignUp) copy.createAccountBtn else copy.continueBtn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = Color(0xFF090C12)
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // OR Divider
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFF282E3E))
                Text(
                    text = copy.orLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFF282E3E))
            }

            Spacer(Modifier.height(12.dp))

            // Continue with Google (Gold + Purple gradient outline)
            Surface(
                onClick = { showGoogleChooser = true },
                color = Color(0xFF0D1018),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(
                    width = 1.4.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(NeonYellow, AmberGold, PurpleNeon)
                    )
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .height(52.dp)
                    .testTag("continue_google_button")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            GoogleGIcon(modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = copy.continueGoogle,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Continue with Email (NO Continue with Apple)
            Surface(
                onClick = {
                    isSignUp = false
                    coroutineScope.launch {
                        scrollState.animateScrollTo(0)
                        emailFocusRequester.requestFocus()
                    }
                },
                color = Color(0xFF0D1018),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, Color(0xFF343B4E)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .height(52.dp)
                    .testTag("continue_email_button")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Email,
                            contentDescription = "Email",
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = copy.continueEmail,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Terms & Conditions and Privacy Policy clickable notice
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = copy.termsPrefix,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    fontSize = 11.sp
                )
                Text(
                    text = copy.termsLink,
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonYellow,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .clickable { policyTopic = "Terms" }
                        .padding(vertical = 4.dp)
                        .testTag("terms_link")
                )
                Text(
                    text = copy.andWord,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    fontSize = 11.sp
                )
                Text(
                    text = copy.privacyLink,
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonYellow,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .clickable { policyTopic = "Privacy" }
                        .padding(vertical = 4.dp)
                        .testTag("privacy_link")
                )
            }

            Spacer(Modifier.height(10.dp))

            // Bottom Tournament Arena Promo Banner
            Surface(
                onClick = { showGoogleChooser = true },
                color = Color(0xFF0E1119),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            NeonYellow.copy(alpha = 0.75f),
                            Color(0xFF3E3422),
                            AmberGold.copy(alpha = 0.45f)
                        )
                    )
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("auth_promo_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = "Tournament Trophy",
                        tint = NeonYellow,
                        modifier = Modifier.size(30.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = TextPrimary, fontWeight = FontWeight.SemiBold)) {
                                    append(copy.bannerTitleLead)
                                }
                                withStyle(SpanStyle(color = NeonYellow, fontWeight = FontWeight.Bold)) {
                                    append(copy.bannerTitleHighlight)
                                }
                            },
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "›  ${copy.bannerSub}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.DoubleArrow,
                        contentDescription = "Enter Arena",
                        tint = Color(0xFF7D8599),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
        }

        // Bottom-left and bottom-right diagonal neon-yellow corner accents
        CornerDiagonalAccents(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .align(Alignment.BottomCenter)
        )
    }

    if (showForgotDialog) {
        ForgotPasswordDialog(
            initialEmail = email,
            onDismiss = { showForgotDialog = false },
            onSubmit = { resetEmail, newPass ->
                viewModel.resetPassword(resetEmail, newPass) {
                    email = resetEmail
                    password = newPass
                    showForgotDialog = false
                }
            }
        )
    }

    if (showGoogleChooser) {
        GoogleAccountChooserDialog(
            onDismiss = { showGoogleChooser = false },
            onSelectGoogleAccount = { gEmail, gName ->
                showGoogleChooser = false
                viewModel.signInWithGoogle(gEmail, gName, onAuthenticated)
            },
            onQuickSwitchRole = { userId ->
                showGoogleChooser = false
                viewModel.quickSwitchAccount(userId, onAuthenticated)
            }
        )
    }

    policyTopic?.let { topic ->
        AuthPolicyDialog(topic = topic, onDismiss = { policyTopic = null })
    }
}

@Composable
private fun AuthModeTab(
    selected: Boolean,
    label: String,
    icon: ImageVector,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val contentColor by animateColorAsState(
        targetValue = if (selected) Color(0xFF0A0D14) else Color(0xFFD0D5E2),
        label = "tab_content_color"
    )
    val bgModifier = if (selected) {
        Modifier.background(
            brush = Brush.horizontalGradient(colors = listOf(NeonYellow, AmberGoldBright)),
            shape = RoundedCornerShape(15.dp)
        )
    } else {
        Modifier.background(Color.Transparent, RoundedCornerShape(15.dp))
    }

    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(15.dp))
            .then(bgModifier)
            .clickable(onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                color = contentColor,
                textAlign = TextAlign.Center
            )
        }
    }
}
