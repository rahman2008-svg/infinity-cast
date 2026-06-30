package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.viewmodel.CastViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun SplashOnboardingScreen(
    viewModel: CastViewModel,
    onOnboardingComplete: () -> Unit
) {
    var step by remember { mutableStateOf(1) } // 1: Splash, 2: Terms/Privacy, 3: Permissions
    var showTermsDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current

    // Gradient background matching Vibrant Palette theme
    val isDark = isSystemInDarkTheme()
    val bgGradient = Brush.verticalGradient(
        colors = if (isDark) {
            listOf(
                Color(0xFF0F111A),
                Color(0xFF171821),
                Color(0xFF1A1435)
            )
        } else {
            listOf(
                Color(0xFFFBFCFF),
                Color(0xFFF1EEFF),
                Color(0xFFE8DEF8)
            )
        }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgGradient)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        when (step) {
            1 -> {
                // Animated Splash Screen
                SplashScreenContent(
                    onTimeout = {
                        if (viewModel.prefs.termsAccepted) {
                            step = 3 // go straight to permissions check
                        } else {
                            step = 2
                        }
                    }
                )
            }
            2 -> {
                // Terms of Use and Privacy Policy Consent Screen
                TermsScreenContent(
                    onAccept = {
                        viewModel.prefs.termsAccepted = true
                        step = 3
                    },
                    onViewTerms = { showTermsDialog = true },
                    onViewPrivacy = { showPrivacyDialog = true }
                )
            }
            3 -> {
                // Explanatory Permission Request Screen
                PermissionRequestScreen(
                    onPermissionsConfigured = {
                        onOnboardingComplete()
                    }
                )
            }
        }

        // Terms Dialog
        if (showTermsDialog) {
            LegalDialog(
                title = "Terms of Use",
                content = """
                    Welcome to Infinity Cast ("the Application"). By installing or using our application, you agree to these Terms.
                    
                    1. Functional Purpose
                    Infinity Cast allows you to scan your local network for compatible smart screens, TVs, or receivers and mirror or cast photos, videos, and music files.
                    
                    2. Usage Boundaries
                    - You must not use the application to infringe upon copyrighted broadcast materials.
                    - The screen casting utilizes Android MediaProjection. You must authorize this on your device for it to function correctly.
                    
                    3. Network and Device Access
                    Infinity Cast operates purely locally. It initiates local mDNS socket connections to cast content directly from your device storage to your Smart TV. No files are uploaded to cloud servers.
                    
                    Thank you for choosing Infinity Cast!
                """.trimIndent(),
                onDismiss = { showTermsDialog = false }
            )
        }

        // Privacy Policy Dialog
        if (showPrivacyDialog) {
            LegalDialog(
                title = "Privacy Policy",
                content = """
                    Privacy is central to our core product architecture.
                    
                    1. Absolute Local Processing
                    Infinity Cast is an offline-first app. Your local video files, images, music, and browser history are parsed directly on your physical Android device. We DO NOT operate remote data databases or collect your media streams.
                    
                    2. Network Permissions
                    - Local Network Access is used solely to discover Chromecast and Smart TV devices via mDNS.
                    - Nearby Devices permission is used on Android 12+ to seek devices over nearby wireless discovery channels.
                    
                    3. No Analytics Tracking
                    We do not track, log, or sell your web browser history when casting from our browser module. Your web navigation belongs entirely to you.
                """.trimIndent(),
                onDismiss = { showPrivacyDialog = false }
            )
        }
    }
}

@Composable
fun SplashScreenContent(onTimeout: () -> Unit) {
    var startAnimation by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.4f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "LogoScale"
    )
    val opacity by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "LogoOpacity"
    )

    LaunchedEffect(Unit) {
        startAnimation = true
        delay(2500)
        onTimeout()
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(150.dp)
                .clip(RoundedCornerShape(32.dp))
                .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(32.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(12.dp)
                .testTag("splash_logo_container"),
            contentAlignment = Alignment.Center
        ) {
            // Attempt to load the generated custom logo asset
            AsyncImage(
                model = "/app/src/main/res/drawable/infinity_logo.jpg",
                contentDescription = "Infinity Cast Logo",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "INFINITY CAST",
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onBackground,
            letterSpacing = 4.sp,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Premium Smart Screen Hub",
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 2.sp,
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(modifier = Modifier.height(100.dp))

        CircularProgressIndicator(
            color = Color(0xFF06B6D4),
            strokeWidth = 3.dp,
            modifier = Modifier.size(28.dp)
        )
    }
}

@Composable
fun TermsScreenContent(
    onAccept: () -> Unit,
    onViewTerms: () -> Unit,
    onViewPrivacy: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(40.dp))
            Icon(
                imageVector = Icons.Default.Gavel,
                contentDescription = "Consent Icon",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(72.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Welcome to Infinity Cast",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Before stepping into our cinematic wireless casting network, please review our terms of operation. We respect your privacy deeply.",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Terms option card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onViewTerms() }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Terms of Use", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onViewPrivacy() }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color(0xFF10B981))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Privacy Policy", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "By tapping 'Agree & Continue', you acknowledge and accept our terms and privacy guidelines.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Button(
                onClick = onAccept,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("agree_continue_button")
            ) {
                Text("Agree & Continue", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onPrimary)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun PermissionRequestScreen(
    onPermissionsConfigured: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(30.dp))
            Icon(
                imageVector = Icons.Default.CastConnected,
                contentDescription = "Permission Setup",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(64.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Configure Casting Scope",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Infinity Cast operates using your device's core wireless systems. We need these access channels:",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )

            PermissionExplanatoryCard(
                imageVector = Icons.Outlined.Bluetooth,
                color = Color(0xFF3B82F6),
                title = "Nearby Devices",
                desc = "Required to scan and hand-shake with Roku and Bluetooth smart displays around you."
            )

            PermissionExplanatoryCard(
                imageVector = Icons.Outlined.SettingsInputAntenna,
                color = Color(0xFFF59E0B),
                title = "Local Network & Multicast",
                desc = "Used to establish direct mDNS sockets to slide content to Chromecast and Smart TVs."
            )

            PermissionExplanatoryCard(
                imageVector = Icons.Outlined.PhotoLibrary,
                color = Color(0xFF10B981),
                title = "Photos & Videos Gallery",
                desc = "Grants local streaming layout permissions to fetch your home files and cast them on the big screen."
            )

            PermissionExplanatoryCard(
                imageVector = Icons.Outlined.ScreenShare,
                color = Color(0xFFEC4899),
                title = "Screen Capture & Audio",
                desc = "Required strictly during active 'Screen Mirroring' sessions to transmit real-time frames."
            )
        }

        Button(
            onClick = onPermissionsConfigured,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("grant_permissions_button")
        ) {
            Text("Grant & Connect Hub", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onPrimary)
        }
    }
}

@Composable
fun PermissionExplanatoryCard(
    imageVector: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    title: String,
    desc: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(color.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(desc, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f), fontSize = 12.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = 2.dp))
            }
        }
    }
}

@Composable
fun LegalDialog(
    title: String,
    content: String,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .heightIn(max = 400.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = content,
                        fontSize = 13.sp,
                        color = Color(0xFF94A3B8),
                        lineHeight = 20.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06B6D4)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("I Understand", color = Color.White)
                }
            }
        }
    }
}
