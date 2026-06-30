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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MirrorScreen(
    viewModel: CastViewModel,
    onBack: () -> Unit
) {
    val selectedDevice by viewModel.selectedDevice.collectAsState()
    val isMirroring by viewModel.isMirroring.collectAsState()
    val latency by viewModel.mirrorLatencyMs.collectAsState()
    val fps by viewModel.mirrorFps.collectAsState()
    val isGameMode by viewModel.isGameMode.collectAsState()

    var showNsdTip by remember { mutableStateOf(false) }

    val pageBg = Brush.verticalGradient(
        colors = listOf(Color(0xFF0F172A), Color(0xFF020617))
    )

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0F172A),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                ),
                title = { Text("Screen Mirroring", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showNsdTip = true }) {
                        Icon(Icons.Default.HelpOutline, contentDescription = "Help")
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
                // TV Device connection alert if disconnected
                if (selectedDevice == null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEF4444).copy(alpha = 0.1f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 20.dp)
                            .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.TvOff, contentDescription = null, tint = Color(0xFFEF4444))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("No TV Connected", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Please tap the Cast icon in the top bar on the Home screen to connect to your Smart TV first.", color = Color(0xFFEF4444), fontSize = 11.sp, lineHeight = 15.sp)
                            }
                        }
                    }
                }

                // Interactive Mirror Core Circle
                Box(
                    modifier = Modifier
                        .padding(vertical = 24.dp)
                        .size(200.dp)
                        .background(
                            if (isMirroring) Color(0xFF06B6D4).copy(alpha = 0.1f) else Color(0xFF1E293B),
                            CircleShape
                        )
                        .border(
                            4.dp,
                            if (isMirroring) Brush.sweepGradient(listOf(Color(0xFF06B6D4), Color(0xFF8B5CF6), Color(0xFF06B6D4))) else Brush.linearGradient(listOf(Color(0xFF475569), Color(0xFF334155))),
                            CircleShape
                        )
                        .clip(CircleShape)
                        .clickable {
                            viewModel.toggleMirroring(!isMirroring)
                        }
                        .testTag("mirror_toggle_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = if (isMirroring) Icons.Default.PortableWifiOff else Icons.Default.ScreenShare,
                            contentDescription = null,
                            tint = if (isMirroring) Color(0xFF10B981) else Color.White,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (isMirroring) "STOP MIRROR" else "START MIRROR",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = if (isMirroring) "Streaming..." else "Tap to broadcast screen",
                            color = if (isMirroring) Color(0xFF10B981) else Color(0xFF64748B),
                            fontSize = 10.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }

                // Live Streaming Dashboard stats
                AnimatedVisibility(
                    visible = isMirroring,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 20.dp)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text("STREAM TELEMETRY", color = Color(0xFF38BDF8), fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.5.sp)
                            
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                StreamMetricItem(
                                    label = "Latency",
                                    value = "$latency ms",
                                    icon = Icons.Default.Speed,
                                    color = if (latency < 30) Color(0xFF10B981) else Color(0xFFF59E0B)
                                )
                                StreamMetricItem(
                                    label = "Framerate",
                                    value = "$fps FPS",
                                    icon = Icons.Default.Timer,
                                    color = Color(0xFF06B6D4)
                                )
                                StreamMetricItem(
                                    label = "Bandwidth",
                                    value = if (isGameMode) "4.2 Mbps" else "6.8 Mbps",
                                    icon = Icons.Default.NetworkCheck,
                                    color = Color(0xFFEC4899)
                                )
                            }
                        }
                    }
                }

                // Specialized LOW LATENCY GAME MODE switch
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isGameMode) Color(0xFF1E1B4B) else Color(0xFF1E293B)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                        .border(
                            1.dp,
                            if (isGameMode) Color(0xFF6366F1).copy(alpha = 0.5f) else Color.Transparent,
                            RoundedCornerShape(16.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.setGameMode(!isGameMode) }
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(
                                        if (isGameMode) Color(0xFF6366F1).copy(alpha = 0.2f) else Color(0xFF334155),
                                        RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.SportsEsports,
                                    contentDescription = null,
                                    tint = if (isGameMode) Color(0xFF818CF8) else Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Ultra-Low Latency Game Mode", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    if (isGameMode) {
                                        Box(
                                            modifier = Modifier
                                                .padding(start = 8.dp)
                                                .background(Color(0xFF818CF8).copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 5.dp, vertical = 2.dp)
                                        ) {
                                            Text("Active", color = Color(0xFF818CF8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Text("Minimizes buffering latency to ~15ms. Optimized for mobile gaming, real-time audio sync, and slide presentations.", color = Color(0xFF94A3B8), fontSize = 11.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 2.dp))
                            }
                        }

                        Switch(
                            checked = isGameMode,
                            onCheckedChange = { viewModel.setGameMode(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF818CF8),
                                checkedTrackColor = Color(0xFF818CF8).copy(alpha = 0.3f)
                            )
                        )
                    }
                }

                // Step guide card
                Text(
                    "HOW TO MIRROR YOUR PHONE",
                    color = Color(0xFF64748B),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                )

                GuideStepCard(num = "1", title = "Verify Local Network Match", desc = "Ensure your Android phone and Smart TV are connected to the exact same Wi-Fi SSID router.")
                GuideStepCard(num = "2", title = "Select TV Target", desc = "Tap the connection pill in the upper-right corner of the Home dashboard and choose your TV.")
                GuideStepCard(num = "3", title = "Accept Projection Dialog", desc = "Press 'START MIRROR' above. Android will present a secure system request for Screen Capture. Click 'Start Now' to authorize transmission.")
            }
        }

        // Help dialog
        if (showNsdTip) {
            AlertDialog(
                onDismissRequest = { showNsdTip = false },
                containerColor = Color(0xFF0F172A),
                titleContentColor = Color.White,
                textContentColor = Color(0xFF94A3B8),
                title = { Text("Screen Capture Security", fontWeight = FontWeight.Bold) },
                text = {
                    Text("Infinity Cast screen mirroring relies entirely on standard Google Android MediaProjection API. All raw screen frames are compiled locally on-device and pushed over safe, password-locked TCP Wi-Fi directly to your smart receiver. No analytical or session captures are stored outside your local network. You can stop mirror anytime from the notification drawer.")
                },
                confirmButton = {
                    TextButton(onClick = { showNsdTip = false }) {
                        Text("Okay", color = Color(0xFF06B6D4))
                    }
                }
            )
        }
    }
}

@Composable
fun StreamMetricItem(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(90.dp)
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
        Text(label, color = Color(0xFF64748B), fontSize = 10.sp, modifier = Modifier.padding(top = 1.dp))
    }
}

@Composable
fun GuideStepCard(num: String, title: String, desc: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(Color(0xFF06B6D4).copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(num, color = Color(0xFF38BDF8), fontWeight = FontWeight.Black, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(desc, color = Color(0xFF94A3B8), fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = 2.dp))
            }
        }
    }
}
