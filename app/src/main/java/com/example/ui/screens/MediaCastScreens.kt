package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.MediaCategory
import com.example.model.MediaItem
import com.example.viewmodel.CastViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaCastScreen(
    viewModel: CastViewModel,
    categoryType: String, // "video", "photo", "music"
    onBack: () -> Unit
) {
    val selectedDevice by viewModel.selectedDevice.collectAsState()
    val videos by viewModel.videos.collectAsState()
    val photos by viewModel.photos.collectAsState()
    val music by viewModel.music.collectAsState()
    val isLoading by viewModel.isLoadingMedia.collectAsState()
    val activeCastItem by viewModel.activeCastItem.collectAsState()

    var activeFolderFilter by remember { mutableStateOf("All") }
    var activeViewerPhoto by remember { mutableStateOf<MediaItem?>(null) }

    val pageBg = Brush.verticalGradient(
        colors = listOf(Color(0xFF0F172A), Color(0xFF020617))
    )

    // Slideshow automation state
    var isSlideshowActive by remember { mutableStateOf(false) }
    var slideshowDelaySeconds by remember { mutableStateOf(3) }
    var photoZoomScale by remember { mutableStateOf(100f) } // 100% to 200% zoom simulated on cast

    // Automatic Slideshow loop
    LaunchedEffect(isSlideshowActive, activeViewerPhoto, photos) {
        if (isSlideshowActive && activeViewerPhoto != null && photos.isNotEmpty()) {
            while (isSlideshowActive) {
                delay(slideshowDelaySeconds * 1000L)
                val currentIndex = photos.indexOfFirst { it.path == activeViewerPhoto?.path }
                if (currentIndex != -1) {
                    val nextIndex = (currentIndex + 1) % photos.size
                    val nextPhoto = photos[nextIndex]
                    activeViewerPhoto = nextPhoto
                    viewModel.castItem(nextPhoto)
                }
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
                title = {
                    Text(
                        text = when (categoryType) {
                            "video" -> "Cast Video Gallery"
                            "photo" -> "Cast Photo Viewer"
                            "music" -> "Cast Music Jukebox"
                            else -> "Media Cast"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.loadLocalMedia() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh Media", tint = Color(0xFF38BDF8))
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

                // Connection warning alert
                if (selectedDevice == null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF06B6D4).copy(alpha = 0.1f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFF06B6D4))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Note: Connect a Smart TV from the Home dashboard to enable immediate screen casting.", color = Color(0xFF94A3B8), fontSize = 11.sp, lineHeight = 15.sp)
                        }
                    }
                }

                // Folder filters Row
                val folderList = when (categoryType) {
                    "video" -> listOf("All", "Nature", "Camera", "Cosmos")
                    "photo" -> listOf("All", "DCIM", "Aesthetics", "Nature", "Design")
                    "music" -> listOf("All", "Chill", "Ambient", "Zen", "Music")
                    else -> listOf("All")
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    folderList.forEach { folder ->
                        val isSelected = activeFolderFilter == folder
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isSelected) Color(0xFF06B6D4) else Color(0xFF1E293B))
                                .clickable { activeFolderFilter = folder }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(folder, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Core media selector list/grid depending on mode
                if (isLoading) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF06B6D4))
                    }
                } else {
                    when (categoryType) {
                        "video" -> {
                            val filteredVideos = videos.filter { activeFolderFilter == "All" || it.folder == activeFolderFilter }
                            VideoGrid(
                                list = filteredVideos,
                                onSelectVideo = {
                                    viewModel.castItem(it)
                                }
                            )
                        }
                        "photo" -> {
                            val filteredPhotos = photos.filter { activeFolderFilter == "All" || it.folder == activeFolderFilter }
                            PhotoGrid(
                                list = filteredPhotos,
                                onSelectPhoto = {
                                    activeViewerPhoto = it
                                    photoZoomScale = 100f
                                    viewModel.castItem(it)
                                }
                            )
                        }
                        "music" -> {
                            val filteredMusic = music.filter { activeFolderFilter == "All" || it.folder == activeFolderFilter }
                            MusicList(
                                list = filteredMusic,
                                activeCastItem = activeCastItem,
                                onSelectMusic = {
                                    viewModel.castItem(it)
                                }
                            )
                        }
                    }
                }
            }

            // Photo Cast active floating presenter overlay
            if (categoryType == "photo" && activeViewerPhoto != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.92f))
                        .clickable { /* absorb click */ }
                        .padding(top = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Presenter Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { activeViewerPhoto = null }) {
                                Icon(Icons.Default.Close, contentDescription = "Exit Presentation", tint = Color.White)
                            }
                            Text(
                                text = "SCREEN CAST PRESENTER",
                                color = Color(0xFF10B981),
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                                letterSpacing = 1.5.sp
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Slide Show", color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(end = 4.dp))
                                Switch(
                                    checked = isSlideshowActive,
                                    onCheckedChange = { isSlideshowActive = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color(0xFF10B981),
                                        checkedTrackColor = Color(0xFF10B981).copy(alpha = 0.3f)
                                    ),
                                    modifier = Modifier.scale(0.7f)
                                )
                            }
                        }

                        // Photo container
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = activeViewerPhoto!!.path,
                                contentDescription = activeViewerPhoto!!.title,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .fillMaxWidth()
                                    .heightIn(max = 350.dp),
                                contentScale = ContentScale.Fit
                            )

                            // Simulated Zoom indicator HUD
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp)
                                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                    .padding(6.dp)
                            ) {
                                Text("TV Scale: ${photoZoomScale.toInt()}%", color = Color.White, fontSize = 10.sp)
                            }
                        }

                        // Presenter control suite
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF0F172A))
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(activeViewerPhoto!!.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Folder: ${activeViewerPhoto!!.folder} • Size: ${activeViewerPhoto!!.size}", color = Color(0xFF64748B), fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))

                            Spacer(modifier = Modifier.height(14.dp))

                            // Zoom slider bar
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.ZoomOut, contentDescription = null, tint = Color(0xFF64748B))
                                Slider(
                                    value = photoZoomScale,
                                    onValueChange = { photoZoomScale = it },
                                    valueRange = 100f..200f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = Color(0xFF10B981),
                                        activeTrackColor = Color(0xFF10B981)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 10.dp)
                                )
                                Icon(Icons.Default.ZoomIn, contentDescription = null, tint = Color(0xFF10B981))
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Prev, Next, Play buttons row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        val currentIndex = photos.indexOfFirst { it.path == activeViewerPhoto?.path }
                                        if (currentIndex != -1 && photos.isNotEmpty()) {
                                            val prevIndex = if (currentIndex - 1 < 0) photos.size - 1 else currentIndex - 1
                                            activeViewerPhoto = photos[prevIndex]
                                            viewModel.castItem(photos[prevIndex])
                                        }
                                    },
                                    modifier = Modifier.background(Color(0xFF1E293B), CircleShape)
                                ) {
                                    Icon(Icons.Default.NavigateBefore, contentDescription = "Previous Picture", tint = Color.White)
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF334155))
                                        .clickable { isSlideshowActive = !isSlideshowActive }
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        if (isSlideshowActive) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        if (isSlideshowActive) "Slideshow Paused" else "Slide Interval (${slideshowDelaySeconds}s)",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        val currentIndex = photos.indexOfFirst { it.path == activeViewerPhoto?.path }
                                        if (currentIndex != -1 && photos.isNotEmpty()) {
                                            val nextIndex = (currentIndex + 1) % photos.size
                                            activeViewerPhoto = photos[nextIndex]
                                            viewModel.castItem(photos[nextIndex])
                                        }
                                    },
                                    modifier = Modifier.background(Color(0xFF1E293B), CircleShape)
                                ) {
                                    Icon(Icons.Default.NavigateNext, contentDescription = "Next Picture", tint = Color.White)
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
fun VideoGrid(
    list: List<MediaItem>,
    onSelectVideo: (MediaItem) -> Unit
) {
    if (list.isEmpty()) {
        EmptyGalleryState(desc = "No video files found in selected folder.")
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(list) { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectVideo(item) }
                        .testTag("video_item_${item.id}")
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .background(Color(0xFF334155)),
                            contentAlignment = Alignment.Center
                        ) {
                            // Video Icon representation
                            Icon(Icons.Default.PlayCircle, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(36.dp))
                            
                            // Duration tag in bottom right
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(6.dp)
                                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(item.duration ?: "00:00", color = Color.White, fontSize = 9.sp)
                            }
                        }
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = item.title,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${item.folder} • ${item.size}",
                                color = Color(0xFF64748B),
                                fontSize = 10.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PhotoGrid(
    list: List<MediaItem>,
    onSelectPhoto: (MediaItem) -> Unit
) {
    if (list.isEmpty()) {
        EmptyGalleryState(desc = "No image files found in selected folder.")
    } else {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(list) { item ->
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, Color(0xFF334155).copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                        .clickable { onSelectPhoto(item) }
                        .testTag("photo_item_${item.id}")
                ) {
                    AsyncImage(
                        model = item.path,
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
    }
}

@Composable
fun MusicList(
    list: List<MediaItem>,
    activeCastItem: MediaItem?,
    onSelectMusic: (MediaItem) -> Unit
) {
    if (list.isEmpty()) {
        EmptyGalleryState(desc = "No music files found in selected folder.")
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(list) { item ->
                val isPlayingCurrent = activeCastItem?.path == item.path
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isPlayingCurrent) Color(0xFF1E1B4B) else Color(0xFF1E293B))
                        .border(1.dp, if (isPlayingCurrent) Color(0xFF8B5CF6) else Color.Transparent, RoundedCornerShape(12.dp))
                        .clickable { onSelectMusic(item) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Music notes visualizer bar or disc
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    if (isPlayingCurrent) Color(0xFF8B5CF6).copy(alpha = 0.2f) else Color(0xFF334155),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlayingCurrent) Icons.Default.Audiotrack else Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = if (isPlayingCurrent) Color(0xFF8B5CF6) else Color.White
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {
                            Text(
                                text = item.title,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${item.folder} • ${item.size}",
                                color = Color(0xFF64748B),
                                fontSize = 10.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = item.duration ?: "00:00",
                        color = Color(0xFF64748B),
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyGalleryState(desc: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.CloudQueue, contentDescription = null, tint = Color(0xFF475569), modifier = Modifier.size(56.dp))
        Spacer(modifier = Modifier.height(14.dp))
        Text("Gallery Empty", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Text(desc, color = Color(0xFF64748B), fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
    }
}
