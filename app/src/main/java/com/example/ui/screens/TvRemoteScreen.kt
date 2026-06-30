package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.os.Vibrator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DeviceType
import com.example.viewmodel.CastViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TvRemoteScreen(
    viewModel: CastViewModel,
    onBack: () -> Unit
) {
    val selectedDevice by viewModel.selectedDevice.collectAsState()
    val logs by viewModel.remoteLogs.collectAsState()

    var activeBrandProfile by remember { mutableStateOf("Samsung Smart TV") }
    val brands = listOf("Chromecast", "Roku", "Samsung TV", "LG TV", "Sony TV", "TCL TV")

    val context = LocalContext.current
    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator

    val pageBg = Brush.verticalGradient(
        colors = listOf(Color(0xFF0F172A), Color(0xFF020617))
    )

    // Helper to log key triggers and trigger short tactile click vibration
    val triggerKey: (String) -> Unit = { key ->
        viewModel.pressRemoteKey(key)
        try {
            vibrator?.vibrate(45) // 45ms haptic vibration
        } catch (e: Exception) {}
    }

    // Auto update brand profile based on connected device type
    LaunchedEffect(selectedDevice) {
        selectedDevice?.let {
            activeBrandProfile = when (it.type) {
                DeviceType.CHROMECAST -> "Chromecast"
                DeviceType.ROKU -> "Roku"
                DeviceType.SAMSUNG -> "Samsung TV"
                DeviceType.LG -> "LG TV"
                DeviceType.SONY -> "Sony TV"
                else -> "Samsung TV"
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0F172A),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                ),
                title = { Text("Smart TV Remote", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.clearRemoteLogs() }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Clear Logs", tint = Color(0xFF64748B))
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

                // TV Brand filter pill row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("TV Profile:", color = Color(0xFF64748B), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF06B6D4).copy(alpha = 0.15f))
                            .border(1.dp, Color(0xFF06B6D4).copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(activeBrandProfile, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    }
                }

                // Power & Source Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { triggerKey("KEY_POWER") },
                        modifier = Modifier
                            .size(56.dp)
                            .background(Color(0xFFEF4444).copy(alpha = 0.2f), CircleShape)
                            .border(1.dp, Color(0xFFEF4444), CircleShape)
                    ) {
                        Icon(Icons.Default.PowerSettingsNew, contentDescription = "TV Power", tint = Color(0xFFEF4444))
                    }

                    Text(
                        text = selectedDevice?.name ?: "SANDBOX REMOTE MODE",
                        color = Color(0xFF64748B),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )

                    IconButton(
                        onClick = { triggerKey("KEY_INPUT_SOURCE") },
                        modifier = Modifier
                            .size(56.dp)
                            .background(Color(0xFF1E293B), CircleShape)
                            .border(1.dp, Color(0xFF334155), CircleShape)
                    ) {
                        Icon(Icons.Default.Input, contentDescription = "Input Source", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // The Circular D-PAD Controller
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .background(Color(0xFF1E293B), CircleShape)
                        .border(1.dp, Color(0xFF334155), CircleShape)
                        .testTag("d_pad_container"),
                    contentAlignment = Alignment.Center
                ) {
                    // Up Button
                    IconButton(
                        onClick = { triggerKey("KEY_UP") },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 10.dp)
                    ) {
                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Up", tint = Color.White, modifier = Modifier.size(32.dp))
                    }

                    // Down Button
                    IconButton(
                        onClick = { triggerKey("KEY_DOWN") },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp)
                    ) {
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Down", tint = Color.White, modifier = Modifier.size(32.dp))
                    }

                    // Left Button
                    IconButton(
                        onClick = { triggerKey("KEY_LEFT") },
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 10.dp)
                    ) {
                        Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Left", tint = Color.White, modifier = Modifier.size(32.dp))
                    }

                    // Right Button
                    IconButton(
                        onClick = { triggerKey("KEY_RIGHT") },
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 10.dp)
                    ) {
                        Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Right", tint = Color.White, modifier = Modifier.size(32.dp))
                    }

                    // Central OK button
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(Color(0xFF06B6D4), CircleShape)
                            .clickable { triggerKey("KEY_OK") }
                            .testTag("remote_ok_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("OK", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Navigation helpers row (Back, Home, Menu)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    RemoteIconButton(icon = Icons.Default.ArrowBack, label = "Back", onClick = { triggerKey("KEY_BACK") })
                    RemoteIconButton(icon = Icons.Default.Home, label = "Home", onClick = { triggerKey("KEY_HOME") })
                    RemoteIconButton(icon = Icons.Default.Menu, label = "Menu", onClick = { triggerKey("KEY_MENU") })
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Volume & Channel rockers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    // Volume Control Panel Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.width(100.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = 12.dp)
                        ) {
                            IconButton(onClick = { triggerKey("KEY_VOLUME_UP") }) {
                                Icon(Icons.Default.Add, contentDescription = "Vol Up", tint = Color.White)
                            }
                            Text("VOL", color = Color(0xFF64748B), fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(vertical = 8.dp))
                            IconButton(onClick = { triggerKey("KEY_VOLUME_DOWN") }) {
                                Icon(Icons.Default.Remove, contentDescription = "Vol Down", tint = Color.White)
                            }
                        }
                    }

                    // Mute & Source actions column
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        IconButton(
                            onClick = { triggerKey("KEY_MUTE") },
                            modifier = Modifier
                                .size(56.dp)
                                .background(Color(0xFF1E293B), CircleShape)
                        ) {
                            Icon(Icons.Default.VolumeMute, contentDescription = "Mute", tint = Color.White)
                        }

                        IconButton(
                            onClick = { triggerKey("KEY_INFO") },
                            modifier = Modifier
                                .size(56.dp)
                                .background(Color(0xFF1E293B), CircleShape)
                        ) {
                            Icon(Icons.Default.Info, contentDescription = "Details", tint = Color.White)
                        }
                    }

                    // Channel Control Panel Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.width(100.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = 12.dp)
                        ) {
                            IconButton(onClick = { triggerKey("KEY_CHANNEL_UP") }) {
                                Icon(Icons.Default.KeyboardArrowUp, contentDescription = "CH Up", tint = Color.White)
                            }
                            Text("CH", color = Color(0xFF64748B), fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(vertical = 8.dp))
                            IconButton(onClick = { triggerKey("KEY_CHANNEL_DOWN") }) {
                                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "CH Down", tint = Color.White)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Developer / Live transmission Keylogs
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.Black),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("TRANSMISSION FEEDBACK Logs", color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.2.sp)
                            Text("TCP Port 8009", color = Color(0xFF64748B), fontSize = 9.sp)
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))

                        if (logs.isEmpty()) {
                            Text("No remote keys triggered yet. Press any remote key above to broadcast infrared command codes.", color = Color(0xFF475569), fontSize = 11.sp)
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                logs.take(5).forEach { log ->
                                    Text(log, color = Color(0xFF10B981), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RemoteIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(56.dp)
                .background(Color(0xFF1E293B), CircleShape)
        ) {
            Icon(icon, contentDescription = label, tint = Color.White)
        }
        Text(label, color = Color(0xFF64748B), fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
    }
}
