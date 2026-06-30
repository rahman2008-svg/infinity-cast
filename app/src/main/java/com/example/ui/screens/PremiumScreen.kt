package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.CastViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumScreen(
    viewModel: CastViewModel,
    onBack: () -> Unit
) {
    var discountTimeMinutes by remember { mutableStateOf(14) }
    var discountTimeSeconds by remember { mutableStateOf(59) }
    var showPurchaseSuccess by remember { mutableStateOf(false) }

    val premiumUnlocked = viewModel.prefs.isPremium

    val pageBg = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF1E1B4B), // Indigo 950
            Color(0xFF030712), // Black
            Color(0xFF311042)  // Deep Violet
        )
    )

    // Countdown Timer loop
    LaunchedEffect(Unit) {
        while (discountTimeMinutes > 0 || discountTimeSeconds > 0) {
            delay(1000)
            if (discountTimeSeconds > 0) {
                discountTimeSeconds--
            } else {
                if (discountTimeMinutes > 0) {
                    discountTimeMinutes--
                    discountTimeSeconds = 59
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1E1B4B),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                ),
                title = { Text("Infinity Pro Hub", fontWeight = FontWeight.Black, fontSize = 18.sp, letterSpacing = 1.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(pageBg)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // Premium visual crown badge
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(
                            Brush.sweepGradient(listOf(Color(0xFFF59E0B), Color(0xFFEC4899), Color(0xFFF59E0B))),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(74.dp)
                            .background(Color(0xFF1E1B4B), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Stars, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(42.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("INFINITY CAST PREMIUM", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                Text("Unlock the Cinematic Smart Screen Suite", color = Color(0xFF38BDF8), fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 4.dp))

                Spacer(modifier = Modifier.height(24.dp))

                // Benefits breakdown card
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF030712).copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        PremiumBenefitItem(
                            icon = Icons.Default.Hd,
                            color = Color(0xFF06B6D4),
                            title = "Unlimited 4K Casting Resolution",
                            desc = "Stream local home movies and web videos in crystal-clear full resolutions without pixel compressions."
                        )

                        PremiumBenefitItem(
                            icon = Icons.Default.FlashOn,
                            color = Color(0xFF10B981),
                            title = "Lag-Free 60 FPS Mirroring",
                            desc = "Decreases screen capture transfer latency to ~15ms. Optimized for fast gameplay and slide decks."
                        )

                        PremiumBenefitItem(
                            icon = Icons.Default.Block,
                            color = Color(0xFFEF4444),
                            title = "Zero Ad Interruptions",
                            desc = "Say goodbye to interstitial popup ads. Enjoy clean navigation grids across all dashboard sections."
                        )

                        PremiumBenefitItem(
                            icon = Icons.Default.SettingsRemote,
                            color = Color(0xFF8B5CF6),
                            title = "Advanced TV Remote models",
                            desc = "Unlocks brand-specific tactile keypad overlays and numeric code triggers for your smart TV."
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                if (premiumUnlocked) {
                    // Already premium active HUD
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF10B981).copy(alpha = 0.1f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFF10B981), RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Verified, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(36.dp))
                            Text("PRO ACTIVATED SUCCESSFULLY", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
                            Text("You now have full unrestricted access to mirroring, web sniffers, and TV remote controller grids.", color = Color(0xFF94A3B8), fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                } else {
                    // Deal pressure Timer
                    val timerStr = String.format("%02dm %02ds", discountTimeMinutes, discountTimeSeconds)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFEF4444).copy(alpha = 0.1f))
                            .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.HourglassBottom, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Limited Promo: 80% Discount expires in $timerStr!",
                            color = Color(0xFFFCA5A5),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Purchase choice cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PurchaseOptionCard(
                            title = "Monthly Trial",
                            price = "$1.99 / mo",
                            badge = "Flexible",
                            selected = false,
                            modifier = Modifier.weight(1f)
                        )

                        PurchaseOptionCard(
                            title = "Lifetime Premium",
                            price = "$9.99 (Once)",
                            badge = "Best Deal - 80% OFF",
                            selected = true,
                            modifier = Modifier.weight(1.2f)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Instant sandbox Checkout Button
                    Button(
                        onClick = {
                            viewModel.unlockPremiumSimulated()
                            showPurchaseSuccess = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("premium_checkout_button")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CreditCard, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Simulate Sandbox Checkout", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                        }
                    }

                    Text("This is a mock sandbox purchase simulation. Safe to click.", color = Color(0xFF475569), fontSize = 10.sp, modifier = Modifier.padding(top = 6.dp))
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // Success Popup Dialogue
        if (showPurchaseSuccess) {
            AlertDialog(
                onDismissRequest = { showPurchaseSuccess = false },
                containerColor = Color(0xFF0F172A),
                titleContentColor = Color.White,
                textContentColor = Color(0xFF94A3B8),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Infinity Cast Pro Unlocked!", fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Text("Welcome to the premium tier! The application sandbox now has full premium status enabled. Ad banners are hidden, low-latency screen projection telemetry is configured, and remote controls are unlocked.")
                },
                confirmButton = {
                    Button(
                        onClick = { showPurchaseSuccess = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                    ) {
                        Text("Awesome!", color = Color.White)
                    }
                }
            )
        }
    }
}

@Composable
fun PremiumBenefitItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    title: String,
    desc: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(color.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(desc, color = Color(0xFF94A3B8), fontSize = 11.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

@Composable
fun PurchaseOptionCard(
    title: String,
    price: String,
    badge: String,
    selected: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (selected) Color(0xFF2E1065) else Color(0xFF1E293B)
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .border(
                1.dp,
                if (selected) Color(0xFFF59E0B) else Color(0xFF334155),
                RoundedCornerShape(14.dp)
            )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (selected) Color(0xFFF59E0B) else Color(0xFF334155))
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Text(badge, color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(price, color = if (selected) Color(0xFFF59E0B) else Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp, modifier = Modifier.padding(top = 2.dp))
        }
    }
}
