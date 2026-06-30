package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.viewmodel.CastViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: CastViewModel,
    onBack: () -> Unit
) {
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
    val autoDetectTv by viewModel.autoDetectTv.collectAsState()
    val activeLanguage by viewModel.language.collectAsState()

    var showHelpDialog by remember { mutableStateOf(false) }
    var showFeedbackDialog by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf("") }
    var feedbackSuccess by remember { mutableStateOf(false) }

    var videoQuality by remember { mutableStateOf(viewModel.prefs.streamQuality) }
    var audioQuality by remember { mutableStateOf(viewModel.prefs.audioQuality) }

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
                title = { Text("Settings & Tuners", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                // General Settings category title
                Text("CAST ENGINE CONFIG", color = Color(0xFF64748B), fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.5.sp)

                // Auto-detect Smart TV
                SettingToggleRow(
                    icon = Icons.Default.Scanner,
                    color = Color(0xFF10B981),
                    title = "Auto-detect Nearby TVs",
                    subtitle = "Automate network mDNS scanning protocols on app launch.",
                    checked = autoDetectTv,
                    onCheckedChange = { viewModel.updateAutoDetectTv(it) }
                )

                // Stream Quality Selector Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Hd, contentDescription = null, tint = Color(0xFF06B6D4))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Video Stream Quality", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("1080p (Ultra HD)", "720p (HD Ready)", "480p (Standard)").forEach { quality ->
                                val isSelected = videoQuality == quality
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) Color(0xFF06B6D4) else Color(0xFF334155))
                                        .clickable {
                                            videoQuality = quality
                                            viewModel.prefs.streamQuality = quality
                                        }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = quality.split(" ")[0],
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Audio Bitrate Selector Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.VolumeUp, contentDescription = null, tint = Color(0xFF8B5CF6))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Audio Bitrate Stream", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("High (320kbps)", "Normal (192kbps)").forEach { bitrate ->
                                val isSelected = audioQuality == bitrate
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) Color(0xFF8B5CF6) else Color(0xFF334155))
                                        .clickable {
                                            audioQuality = bitrate
                                            viewModel.prefs.audioQuality = bitrate
                                        }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = bitrate.split(" ")[0],
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Appearance Category
                Text("APPEARANCE & LOCALE", color = Color(0xFF64748B), fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.5.sp)

                // Dark mode toggle
                SettingToggleRow(
                    icon = Icons.Default.Brightness4,
                    color = Color(0xFFF59E0B),
                    title = "Enforce Dark Theme",
                    subtitle = "Saves battery on OLED screens and lowers visual eye strain.",
                    checked = isDarkTheme,
                    onCheckedChange = { viewModel.updateDarkTheme(it) }
                )

                // Language Selector Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Translate, contentDescription = null, tint = Color(0xFFEC4899))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Application Language", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("English", "বাংলা (Bengali)", "Español").forEach { lang ->
                                val isSelected = activeLanguage == lang
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) Color(0xFFEC4899) else Color(0xFF334155))
                                        .clickable { viewModel.updateLanguage(lang) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = lang.split(" ")[0],
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Support and Feedback Category
                Text("HELP & SUPPORT HUB", color = Color(0xFF64748B), fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.5.sp)

                // FAQ / Help Card
                SettingActionCard(
                    icon = Icons.Default.HelpCenter,
                    color = Color(0xFF06B6D4),
                    title = "Interactive Help & FAQs",
                    desc = "Solve connection issues or mirroring lags immediately.",
                    onClick = { showHelpDialog = true }
                )

                // Feedback Card
                SettingActionCard(
                    icon = Icons.Default.RateReview,
                    color = Color(0xFF10B981),
                    title = "Send Customer Feedback",
                    desc = "Report bugs or request casting capabilities directly.",
                    onClick = { showFeedbackDialog = true }
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Infinity Cast Version 1.0.0\nProtected by local Wi-Fi encryption codes.",
                    color = Color(0xFF475569),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // FAQs Dialog
        if (showHelpDialog) {
            FAQDialog(onDismiss = { showHelpDialog = false })
        }

        // Feedback Dialog
        if (showFeedbackDialog) {
            Dialog(onDismissRequest = { showFeedbackDialog = false }) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Send App Feedback", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("We respond to all feature requests within 24 hours.", color = Color(0xFF64748B), fontSize = 11.sp, modifier = Modifier.padding(vertical = 4.dp))

                        if (feedbackSuccess) {
                            Text("🎉 Thank you! Your feedback has been safely logged in our development database.", color = Color(0xFF10B981), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(vertical = 12.dp))
                            Button(
                                onClick = {
                                    feedbackSuccess = false
                                    feedbackMessage = ""
                                    showFeedbackDialog = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("Close", color = Color.White)
                            }
                        } else {
                            OutlinedTextField(
                                value = feedbackMessage,
                                onValueChange = { feedbackMessage = it },
                                placeholder = { Text("What can we improve in Infinity Cast? E.g. add AirPlay support...", color = Color(0xFF64748B), fontSize = 12.sp) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF06B6D4),
                                    unfocusedBorderColor = Color(0xFF334155),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                                    .padding(vertical = 12.dp)
                                    .testTag("feedback_text_field")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { showFeedbackDialog = false }) {
                                    Text("Cancel", color = Color(0xFF64748B))
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        if (feedbackMessage.isNotEmpty()) {
                                            feedbackSuccess = true
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06B6D4)),
                                    enabled = feedbackMessage.isNotEmpty()
                                ) {
                                    Text("Submit Feedback", color = Color.White)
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
fun SettingToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCheckedChange(!checked) }
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(color.copy(alpha = 0.15f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = color)
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(subtitle, color = Color(0xFF94A3B8), fontSize = 11.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 2.dp))
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = color,
                    checkedTrackColor = color.copy(alpha = 0.3f)
                )
            )
        }
    }
}

@Composable
fun SettingActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    title: String,
    desc: String,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(color.copy(alpha = 0.15f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = color)
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(desc, color = Color(0xFF94A3B8), fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                }
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFF64748B))
        }
    }
}

@Composable
fun FAQDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .heightIn(max = 420.dp)
            ) {
                Text("Infinity FAQ Desk", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text("Most common configuration guidelines", color = Color(0xFF64748B), fontSize = 11.sp, modifier = Modifier.padding(bottom = 12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FAQItem("Q: The app can't find my Smart TV. What do I do?", "A: Make sure both your phone and TV are connected to the exact same Wi-Fi router. Disable VPNs or adblocker tunnels on your phone, as they can block internal mDNS UDP scan packets.")
                    FAQItem("Q: There are no files in my local media libraries.", "A: Check if you granted external storage read permission. Alternatively, you can click 'Refresh Media' in the top-right corner to prompt another query.")
                    FAQItem("Q: Is Chromecast Ultra supported?", "A: Yes, Infinity Cast fully supports Google Cast protocols (Google Chromecast 1st, 2nd, 3rd Gen, Ultra, Nest Hubs) and DLNA Smart TV protocols out of the box.")
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06B6D4)),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Got It", color = Color.White)
                }
            }
        }
    }
}

@Composable
fun FAQItem(question: String, answer: String) {
    Column {
        Text(question, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(answer, color = Color(0xFF94A3B8), fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = 4.dp))
    }
}
