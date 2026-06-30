package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.CastDevice
import com.example.model.DeviceType
import com.example.viewmodel.CastViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: CastViewModel,
    onNavigateToSection: (String) -> Unit
) {
    val selectedDevice by viewModel.selectedDevice.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val activeCastItem by viewModel.activeCastItem.collectAsState()
    val playbackStatus by viewModel.playbackStatus.collectAsState()
    val playbackProgress by viewModel.playbackProgress.collectAsState()
    val elapsedTime by viewModel.elapsedTime.collectAsState()
    val volume by viewModel.castVolume.collectAsState()
    val isPremium by viewModel.simulationMode.collectAsState() // use simulation or a premium check
    val premiumUnlocked = viewModel.prefs.isPremium

    var showDeviceSheet by remember { mutableStateOf(false) }
    var showActivePlaybackOverlay by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
                title = {
                    Column {
                        Text(
                            text = "Infinity Cast",
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            letterSpacing = (-0.5).sp
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(
                                        if (selectedDevice != null) Color(0xFF10B981) else Color(0xFFEF4444),
                                        CircleShape
                                    )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (selectedDevice != null) "Connected" else "Disconnected",
                                color = if (selectedDevice != null) Color(0xFF10B981) else Color(0xFF64748B),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                },
                actions = {
                    // TV Select connection pill button
                    val connectionColor = if (selectedDevice != null) Color(0xFF10B981) else Color(0xFF625AFF)
                    Row(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(connectionColor.copy(alpha = 0.15f))
                            .border(1.dp, connectionColor.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                            .clickable { showDeviceSheet = true }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (selectedDevice != null) Icons.Default.CastConnected else Icons.Default.Cast,
                            contentDescription = "Device List",
                            tint = connectionColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = selectedDevice?.name ?: "No TV Connected",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 110.dp)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                // Promotional Premium card banner
                PremiumPromoBanner(
                    unlocked = premiumUnlocked,
                    onClick = { onNavigateToSection("Premium") }
                )

                // Subtitle/Status Banner
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Cast Studio Features",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    if (selectedDevice != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(Color(0xFF10B981), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Streaming Ready",
                                color = Color(0xFF10B981),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    } else {
                        Text(
                            "Connect TV to stream",
                            color = Color(0xFF64748B),
                            fontSize = 11.sp
                        )
                    }
                }

                // Grid list of features (2-column grid)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .weight(1f)
                        .padding(bottom = if (activeCastItem != null) 90.dp else 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                        HeroMirrorCard(
                            onClick = { onNavigateToSection("Mirror") }
                        )
                    }
                    item {
                        FeatureCard(
                            icon = Icons.Default.Movie,
                            title = "Cast Video",
                            lightColor = Color(0xFFE11D48),
                            darkColor = Color(0xFFFDA4AF),
                            lightBg = Color(0xFFFFE4E6),
                            darkBg = Color(0xFFE11D48).copy(alpha = 0.2f),
                            tag = "video",
                            onClick = { onNavigateToSection("CastVideo") }
                        )
                    }
                    item {
                        FeatureCard(
                            icon = Icons.Default.Image,
                            title = "Cast Photos",
                            lightColor = Color(0xFFD97706),
                            darkColor = Color(0xFFFCD34D),
                            lightBg = Color(0xFFFEF3C7),
                            darkBg = Color(0xFFD97706).copy(alpha = 0.2f),
                            tag = "photo",
                            onClick = { onNavigateToSection("CastPhoto") }
                        )
                    }
                    item {
                        FeatureCard(
                            icon = Icons.Default.MusicNote,
                            title = "Cast Music",
                            lightColor = Color(0xFF4F46E5),
                            darkColor = Color(0xFFA5B4FC),
                            lightBg = Color(0xFFE0E7FF),
                            darkBg = Color(0xFF4F46E5).copy(alpha = 0.2f),
                            tag = "music",
                            onClick = { onNavigateToSection("CastMusic") }
                        )
                    }
                    item {
                        FeatureCard(
                            icon = Icons.Default.Language,
                            title = "Web Cast",
                            lightColor = Color(0xFF059669),
                            darkColor = Color(0xFF6EE7B7),
                            lightBg = Color(0xFFD1FAE5),
                            darkBg = Color(0xFF059669).copy(alpha = 0.2f),
                            tag = "web",
                            onClick = { onNavigateToSection("WebBrowser") }
                        )
                    }
                    item {
                        FeatureCard(
                            icon = Icons.Default.FolderOpen,
                            title = "Local Files",
                            lightColor = Color(0xFF0891B2),
                            darkColor = Color(0xFF67E8F9),
                            lightBg = Color(0xFFCFFAFE),
                            darkBg = Color(0xFF0891B2).copy(alpha = 0.2f),
                            tag = "files",
                            onClick = { onNavigateToSection("LocalFiles") }
                        )
                    }
                    item {
                        FeatureCard(
                            icon = Icons.Default.Gamepad,
                            title = "Game Mode",
                            lightColor = Color(0xFF7C3AED),
                            darkColor = Color(0xFFC7D2FE),
                            lightBg = Color(0xFFEDE9FE),
                            darkBg = Color(0xFF7C3AED).copy(alpha = 0.2f),
                            tag = "game",
                            onClick = { onNavigateToSection("Mirror") } // navigates to Mirror but directs Game toggle
                        )
                    }
                    item {
                        FeatureCard(
                            icon = Icons.Default.SettingsRemote,
                            title = "TV Remote",
                            lightColor = Color(0xFF0284C7),
                            darkColor = Color(0xFF7DD3FC),
                            lightBg = Color(0xFFE0F2FE),
                            darkBg = Color(0xFF0284C7).copy(alpha = 0.2f),
                            tag = "remote",
                            onClick = { onNavigateToSection("TvRemote") }
                        )
                    }
                    item {
                        FeatureCard(
                            icon = Icons.Default.Settings,
                            title = "Settings",
                            lightColor = Color(0xFF475569),
                            darkColor = Color(0xFFCBD5E1),
                            lightBg = Color(0xFFF1F5F9),
                            darkBg = Color(0xFF475569).copy(alpha = 0.2f),
                            tag = "settings",
                            onClick = { onNavigateToSection("Settings") }
                        )
                    }
                }
            }

            // Bottom Casting active controller ribbon
            if (activeCastItem != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(12.dp)
                ) {
                    CastingRibbon(
                        item = activeCastItem!!,
                        status = playbackStatus,
                        progress = playbackProgress,
                        elapsedTime = elapsedTime,
                        viewModel = viewModel,
                        onClick = { showActivePlaybackOverlay = true }
                    )
                }
            }
        }

        // Device Connection Manager sheet dialog
        if (showDeviceSheet) {
            DeviceDiscoveryDialog(
                viewModel = viewModel,
                onDismiss = { showDeviceSheet = false }
            )
        }

        // Comprehensive active casting details modal
        if (showActivePlaybackOverlay && activeCastItem != null) {
            CastingOverlayDialog(
                viewModel = viewModel,
                item = activeCastItem!!,
                status = playbackStatus,
                progress = playbackProgress,
                elapsed = elapsedTime,
                volume = volume,
                onDismiss = { showActivePlaybackOverlay = false }
            )
        }
    }
}

@Composable
fun PremiumPromoBanner(
    unlocked: Boolean,
    onClick: () -> Unit
) {
    val cardGradient = if (unlocked) {
        Brush.horizontalGradient(listOf(Color(0xFF10B981), Color(0xFF047857)))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFFD97706), Color(0xFFD97706).copy(alpha = 0.8f), Color(0xFFEC4899)))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .clickable { onClick() }
            .testTag("premium_promo_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(cardGradient)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Stars,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (unlocked) "INFINITY CAST PRO ACTIVE" else "UPGRADE TO INFINITY PRO",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    }
                    Text(
                        text = if (unlocked) "Enjoy unlimited 4K Cast and ultra low latency screen mirroring." else "Unlock lag-free Screen Mirroring, Ad-Free casting & TV remote control models.",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                
                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (unlocked) "Active" else "Upgrade",
                        color = Color(0xFFD97706),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun HeroMirrorCard(
    onClick: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val bgCardColor = if (isDark) Color(0xFF2A1B54) else Color(0xFFE8DEF8)
    val textAndAccentColor = if (isDark) Color(0xFFE8DEF8) else Color(0xFF21005D)
    val circleBgColor = if (isDark) Color(0xFF170E3B) else Color(0xFF21005D)
    val iconColor = Color.White

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("feature_card_mirror"),
        shape = RoundedCornerShape(40.dp), // 2.5rem in the HTML
        colors = CardDefaults.cardColors(containerColor = bgCardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp) // w-14 h-14
                    .background(circleBgColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ScreenShare,
                    contentDescription = "Screen Mirroring",
                    tint = iconColor,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Screen Mirroring",
                color = textAndAccentColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Share your phone screen live",
                color = textAndAccentColor.copy(alpha = 0.7f),
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
fun FeatureCard(
    icon: ImageVector,
    title: String,
    lightColor: Color,
    darkColor: Color,
    lightBg: Color,
    darkBg: Color,
    tag: String,
    onClick: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val cardBg = if (isDark) MaterialTheme.colorScheme.surface else Color.White
    val borderCol = if (isDark) MaterialTheme.colorScheme.outline else Color(0xFFF1F5F9)
    val textColor = if (isDark) MaterialTheme.colorScheme.onSurface else Color(0xFF1B1B1F)
    
    val iconBgColor = if (isDark) darkBg else lightBg
    val iconTint = if (isDark) darkColor else lightColor

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(116.dp)
            .clip(RoundedCornerShape(24.dp)) // rounded-3xl in HTML
            .border(1.dp, borderCol, RoundedCornerShape(24.dp))
            .clickable { onClick() }
            .testTag("feature_card_$tag"),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp) // w-12 h-12 in HTML
                    .background(iconBgColor, RoundedCornerShape(16.dp)), // rounded-2xl in HTML
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                color = textColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun CastingRibbon(
    item: com.example.model.MediaItem,
    status: String,
    progress: Float,
    elapsedTime: String,
    viewModel: CastViewModel,
    onClick: () -> Unit
) {
    val durationText = item.duration ?: "--:--"
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .border(1.dp, Color(0xFF06B6D4).copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .testTag("casting_ribbon"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Linear progress line indicator
            LinearProgressIndicator(
                progress = progress,
                color = Color(0xFF06B6D4),
                trackColor = Color(0xFF334155),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFF334155), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (item.category) {
                                com.example.model.MediaCategory.VIDEO -> Icons.Default.Movie
                                com.example.model.MediaCategory.PHOTO -> Icons.Default.Image
                                com.example.model.MediaCategory.MUSIC -> Icons.Default.MusicNote
                                com.example.model.MediaCategory.FILE -> Icons.Default.InsertDriveFile
                            },
                            contentDescription = null,
                            tint = Color(0xFF38BDF8)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = item.title,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (item.category == com.example.model.MediaCategory.PHOTO) "Casting Picture" else "$elapsedTime / $durationText • Casting",
                            color = Color(0xFF94A3B8),
                            fontSize = 10.sp
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            if (status == "PLAYING") viewModel.pause() else viewModel.play()
                        }
                    ) {
                        Icon(
                            imageVector = if (status == "PLAYING") Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = { viewModel.stopCasting() }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Stop Cast",
                            tint = Color(0xFFEF4444)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DeviceDiscoveryDialog(
    viewModel: CastViewModel,
    onDismiss: () -> Unit
) {
    val devices by viewModel.discoveredDevices.collectAsState()
    val selectedDevice by viewModel.selectedDevice.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val isSimulationMode by viewModel.simulationMode.collectAsState()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Connect Smart Screen", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Scan Wi-Fi for compatible TVs", color = Color(0xFF64748B), fontSize = 11.sp)
                    }

                    if (isScanning) {
                        CircularProgressIndicator(
                            color = Color(0xFF06B6D4),
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        IconButton(onClick = { viewModel.startDeviceScan() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh Devices", tint = Color(0xFF38BDF8))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Virtual Simulation mode Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF1E293B))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ConnectedTv, contentDescription = null, tint = Color(0xFFEC4899), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Virtual TV Simulator", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Mock local devices for sandbox demo", color = Color(0xFF94A3B8), fontSize = 9.sp)
                        }
                    }
                    Switch(
                        checked = isSimulationMode,
                        onCheckedChange = { viewModel.toggleSimulationMode(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFFEC4899),
                            checkedTrackColor = Color(0xFFEC4899).copy(alpha = 0.3f)
                        ),
                        modifier = Modifier.scale(0.8f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Devices list
                Text("Discovered Devices (${devices.size})", color = Color(0xFF94A3B8), fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))

                if (devices.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF475569), modifier = Modifier.size(42.dp))
                        Text("No devices found", color = Color(0xFF64748B), fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
                        Text("Check if your TV is on the same Wi-Fi", color = Color(0xFF475569), fontSize = 11.sp, textAlign = TextAlign.Center)
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 240.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        devices.forEach { device ->
                            val isCurrent = selectedDevice?.id == device.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isCurrent) Color(0xFF1E1B4B) else Color(0xFF1E293B))
                                    .border(
                                        1.dp,
                                        if (isCurrent) Color(0xFF8B5CF6) else Color.Transparent,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        viewModel.selectDevice(if (isCurrent) null else device)
                                        onDismiss()
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = when (device.type) {
                                            DeviceType.CHROMECAST -> Icons.Default.Cast
                                            DeviceType.ROKU -> Icons.Default.Tv
                                            DeviceType.FIRE_TV -> Icons.Default.Tv
                                            DeviceType.SAMSUNG -> Icons.Default.ConnectedTv
                                            else -> Icons.Default.Tv
                                        },
                                        contentDescription = null,
                                        tint = if (isCurrent) Color(0xFF10B981) else Color(0xFF94A3B8)
                                    )

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column {
                                        Text(device.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("${device.type.displayName} • ${device.ipAddress}", color = Color(0xFF64748B), fontSize = 10.sp)
                                    }
                                }

                                if (isCurrent) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFF10B981).copy(alpha = 0.15f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("Active", color = Color(0xFF10B981), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) {
                        Text("Close", color = Color(0xFF64748B))
                    }
                }
            }
        }
    }
}

@Composable
fun CastingOverlayDialog(
    viewModel: CastViewModel,
    item: com.example.model.MediaItem,
    status: String,
    progress: Float,
    elapsed: String,
    volume: Int,
    onDismiss: () -> Unit
) {
    val durationText = item.duration ?: "--:--"

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF090D16)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top header bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CastConnected, contentDescription = null, tint = Color(0xFF06B6D4), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Casting Display", color = Color(0xFF06B6D4), fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Minimize", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Cinematic media preview holder
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF1E293B)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (item.category) {
                            com.example.model.MediaCategory.VIDEO -> Icons.Default.Movie
                            com.example.model.MediaCategory.PHOTO -> Icons.Default.Image
                            com.example.model.MediaCategory.MUSIC -> Icons.Default.MusicNote
                            com.example.model.MediaCategory.FILE -> Icons.Default.InsertDriveFile
                        },
                        contentDescription = null,
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(56.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Titles
                Text(
                    text = item.title,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Streaming in Full HD to ${viewModel.selectedDevice.value?.name ?: "TV"}",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Seeking slider track
                if (item.category == com.example.model.MediaCategory.VIDEO || item.category == com.example.model.MediaCategory.MUSIC) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Slider(
                            value = progress,
                            onValueChange = { viewModel.seekTo(it) },
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF06B6D4),
                                activeTrackColor = Color(0xFF06B6D4),
                                inactiveTrackColor = Color(0xFF334155)
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(elapsed, color = Color(0xFF64748B), fontSize = 11.sp)
                            Text(durationText, color = Color(0xFF64748B), fontSize = 11.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Playback controllers row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.seekTo((progress - 0.05f).coerceAtLeast(0f)) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Replay10, contentDescription = "Rewind 10s", tint = Color.White, modifier = Modifier.size(28.dp))
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(Color(0xFF06B6D4), CircleShape)
                            .clickable {
                                if (status == "PLAYING") viewModel.pause() else viewModel.play()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (status == "PLAYING") Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    IconButton(
                        onClick = { viewModel.seekTo((progress + 0.05f).coerceAtMost(1f)) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Forward10, contentDescription = "Forward 10s", tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Volume slider
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.VolumeDown, contentDescription = null, tint = Color(0xFF64748B))
                    Slider(
                        value = volume.toFloat(),
                        onValueChange = { viewModel.setVolume(it.toInt()) },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFF38BDF8),
                            activeTrackColor = Color(0xFF38BDF8),
                            inactiveTrackColor = Color(0xFF1E293B)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 10.dp)
                    )
                    Icon(Icons.Default.VolumeUp, contentDescription = null, tint = Color(0xFF38BDF8))
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Stop Cast button
                Button(
                    onClick = {
                        viewModel.stopCasting()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444).copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .border(1.dp, Color(0xFFEF4444), RoundedCornerShape(12.dp))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CastConnected, contentDescription = null, tint = Color(0xFFEF4444))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Disconnect Cast Stream", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
