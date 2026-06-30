package com.example.ui.screens

import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.MediaCategory
import com.example.model.MediaItem
import com.example.model.WebBookmark
import com.example.viewmodel.CastViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserCastScreen(
    viewModel: CastViewModel,
    onBack: () -> Unit
) {
    val bookmarks by viewModel.bookmarks.collectAsState()
    val detectedVideo by viewModel.detectedWebVideo.collectAsState()
    val selectedDevice by viewModel.selectedDevice.collectAsState()

    var currentUrl by remember { mutableStateOf("https://archive.org/details/movies") }
    var inputUrl by remember { mutableStateOf("") }
    var isBrowserActive by remember { mutableStateOf(false) }

    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    val keyboardController = LocalSoftwareKeyboardController.current

    val pageBg = Brush.verticalGradient(colors = listOf(Color(0xFF0F172A), Color(0xFF020617)))

    // Function to trigger clean loading of web page
    val loadWebPage: (String) -> Unit = { targetUrl ->
        val formattedUrl = when {
            targetUrl.startsWith("http://") || targetUrl.startsWith("https://") -> targetUrl
            targetUrl.contains(".") -> "https://$targetUrl"
            else -> "https://www.google.com/search?q=$targetUrl"
        }
        inputUrl = formattedUrl
        currentUrl = formattedUrl
        isBrowserActive = true
        webViewInstance?.loadUrl(formattedUrl)
        viewModel.clearDetectedWebVideo()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0F172A),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                ),
                title = { Text("Web Browser Cast", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = {
                        if (isBrowserActive) {
                            if (webViewInstance?.canGoBack() == true) {
                                webViewInstance?.goBack()
                            } else {
                                isBrowserActive = false
                                viewModel.clearDetectedWebVideo()
                            }
                        } else {
                            onBack()
                        }
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (isBrowserActive) {
                        IconButton(onClick = {
                            webViewInstance?.reload()
                            viewModel.clearDetectedWebVideo()
                        }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reload Web", tint = Color.White)
                        }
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
            Column(modifier = Modifier.fillMaxSize()) {

                // Interactive URL address bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E293B))
                        .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF64748B), modifier = Modifier.size(18.dp))
                    
                    TextField(
                        value = inputUrl,
                        onValueChange = { inputUrl = it },
                        placeholder = { Text("Enter URL or search Google", color = Color(0xFF64748B), fontSize = 13.sp) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Search
                        ),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                loadWebPage(inputUrl)
                                keyboardController?.hide()
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("browser_address_input")
                    )

                    if (inputUrl.isNotEmpty()) {
                        IconButton(onClick = { inputUrl = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color(0xFF64748B), modifier = Modifier.size(16.dp))
                        }
                    }
                }

                // Browser Panel or Quick Launch Bookmarks
                if (!isBrowserActive) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = "QUICK START WEB PORTALS",
                            color = Color(0xFF64748B),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.5.sp,
                            modifier = Modifier.padding(top = 10.dp, bottom = 12.dp)
                        )

                        // 2-column Grid of bookmarks
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            bookmarks.chunked(2).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowItems.forEach { bookmark ->
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { loadWebPage(bookmark.url) }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .background(Color(0xFF06B6D4).copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = when (bookmark.name) {
                                                            "YouTube" -> Icons.Default.PlayCircle
                                                            "Vimeo Showcase" -> Icons.Default.VideoLibrary
                                                            "Twitch Gaming" -> Icons.Default.Gamepad
                                                            else -> Icons.Default.Language
                                                        },
                                                        contentDescription = null,
                                                        tint = Color(0xFF06B6D4)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column {
                                                    Text(bookmark.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text(bookmark.url.replace("https://", ""), color = Color(0xFF64748B), fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                            }
                                        }
                                    }
                                    // spacer if odd
                                    if (rowItems.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        // Cast browser instruction banner
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("💡 Smart Video Detector", color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Simply open any movie or streaming page above and hit play. Our background web sniffer will capture the video feed URL and display a casting prompt to project the stream directly to your TV without screen lags.", color = Color(0xFF94A3B8), fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }
                } else {
                    // Active Android WebView container
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        AndroidView(
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.mediaPlaybackRequiresUserGesture = false
                                    webViewClient = object : WebViewClient() {
                                        override fun onPageFinished(view: WebView?, url: String?) {
                                            super.onPageFinished(view, url)
                                            url?.let {
                                                inputUrl = it
                                                currentUrl = it
                                            }
                                        }

                                        // Sniff network resources for streamable file patterns
                                        override fun onLoadResource(view: WebView?, url: String?) {
                                            super.onLoadResource(view, url)
                                            url?.let {
                                                if (it.contains(".mp4") || it.contains(".m3u8") || it.contains("googlevideo.com/videoplayback") || it.contains("vimeo.com/video") || it.contains("embed")) {
                                                    viewModel.detectWebVideo(it)
                                                }
                                            }
                                        }
                                    }
                                    loadUrl(currentUrl)
                                    webViewInstance = this
                                }
                            },
                            update = {
                                webViewInstance = it
                            },
                            modifier = Modifier.fillMaxSize().testTag("active_webview")
                        )
                    }
                }
            }

            // Glowing Floating Video Found dialog alert bar
            if (isBrowserActive && detectedVideo != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .testTag("video_detector_hud")
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF10B981)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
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
                                        .background(Color.White.copy(alpha = 0.2f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.SlowMotionVideo, contentDescription = null, tint = Color.White)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Video Detected!", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Detected stream ready to cast.", color = Color.White.copy(alpha = 0.9f), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Button(
                                    onClick = {
                                        if (selectedDevice == null) {
                                            // auto open device dialog or warn
                                            viewModel.detectWebVideo(detectedVideo!!) // log warning internally
                                        }
                                        val mediaTitle = "Web Stream (Detected)"
                                        val castItem = MediaItem(
                                            id = "web_${detectedVideo.hashCode()}",
                                            title = mediaTitle,
                                            path = detectedVideo!!,
                                            folder = "Web Browser",
                                            duration = "Online Stream",
                                            size = "Dynamic Stream",
                                            mimeType = "video/*",
                                            category = MediaCategory.VIDEO
                                        )
                                        viewModel.castItem(castItem)
                                        viewModel.clearDetectedWebVideo()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Cast, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Cast Now", color = Color(0xFF10B981), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                IconButton(onClick = { viewModel.clearDetectedWebVideo() }) {
                                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
