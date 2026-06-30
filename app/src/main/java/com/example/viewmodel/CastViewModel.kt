package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.provider.MediaStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PreferencesManager
import com.example.model.CastDevice
import com.example.model.DeviceType
import com.example.model.MediaCategory
import com.example.model.MediaItem
import com.example.model.WebBookmark
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CastViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    val prefs = PreferencesManager(context)

    // Connection & Device Discovery States
    private val _discoveredDevices = MutableStateFlow<List<CastDevice>>(emptyList())
    val discoveredDevices: StateFlow<List<CastDevice>> = _discoveredDevices.asStateFlow()

    private val _selectedDevice = MutableStateFlow<CastDevice?>(null)
    val selectedDevice: StateFlow<CastDevice?> = _selectedDevice.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _simulationMode = MutableStateFlow(true)
    val simulationMode: StateFlow<Boolean> = _simulationMode.asStateFlow()

    // Screen Mirroring Metrics
    private val _isMirroring = MutableStateFlow(false)
    val isMirroring: StateFlow<Boolean> = _isMirroring.asStateFlow()

    private val _mirrorLatencyMs = MutableStateFlow(0)
    val mirrorLatencyMs: StateFlow<Int> = _mirrorLatencyMs.asStateFlow()

    private val _mirrorFps = MutableStateFlow(0)
    val mirrorFps: StateFlow<Int> = _mirrorFps.asStateFlow()

    private val _isGameMode = MutableStateFlow(false)
    val isGameMode: StateFlow<Boolean> = _isGameMode.asStateFlow()

    // Local Media Storage Lists
    private val _videos = MutableStateFlow<List<MediaItem>>(emptyList())
    val videos: StateFlow<List<MediaItem>> = _videos.asStateFlow()

    private val _photos = MutableStateFlow<List<MediaItem>>(emptyList())
    val photos: StateFlow<List<MediaItem>> = _photos.asStateFlow()

    private val _music = MutableStateFlow<List<MediaItem>>(emptyList())
    val music: StateFlow<List<MediaItem>> = _music.asStateFlow()

    private val _files = MutableStateFlow<List<MediaItem>>(emptyList())
    val files: StateFlow<List<MediaItem>> = _files.asStateFlow()

    private val _isLoadingMedia = MutableStateFlow(false)
    val isLoadingMedia: StateFlow<Boolean> = _isLoadingMedia.asStateFlow()

    // Casting Playback state
    private val _activeCastItem = MutableStateFlow<MediaItem?>(null)
    val activeCastItem: StateFlow<MediaItem?> = _activeCastItem.asStateFlow()

    private val _playbackStatus = MutableStateFlow("STOPPED") // PLAYING, PAUSED, STOPPED
    val playbackStatus: StateFlow<String> = _playbackStatus.asStateFlow()

    private val _playbackProgress = MutableStateFlow(0f) // 0.0f to 1.0f
    val playbackProgress: StateFlow<Float> = _playbackProgress.asStateFlow()

    private val _elapsedTime = MutableStateFlow("00:00")
    val elapsedTime: StateFlow<String> = _elapsedTime.asStateFlow()

    private val _castVolume = MutableStateFlow(50)
    val castVolume: StateFlow<Int> = _castVolume.asStateFlow()

    // Web Browser Bookmarks & Detected Stream Videos
    private val _bookmarks = MutableStateFlow<List<WebBookmark>>(emptyList())
    val bookmarks: StateFlow<List<WebBookmark>> = _bookmarks.asStateFlow()

    private val _detectedWebVideo = MutableStateFlow<String?>(null)
    val detectedWebVideo: StateFlow<String?> = _detectedWebVideo.asStateFlow()

    // TV Remote command log
    private val _remoteLogs = MutableStateFlow<List<String>>(emptyList())
    val remoteLogs: StateFlow<List<String>> = _remoteLogs.asStateFlow()

    // Network Service Discovery (NSD) setup
    private var nsdManager: NsdManager? = null
    private var discoveryListener: NsdManager.DiscoveryListener? = null
    private val serviceTypeChromecast = "_googlecast._tcp."
    private val serviceTypeDlna = "_upnp-org-scontain-com_tcp."

    // Preferences mirrors
    private val _isDarkTheme = MutableStateFlow(prefs.isDarkMode)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _language = MutableStateFlow(prefs.language)
    val language: StateFlow<String> = _language.asStateFlow()

    private val _autoDetectTv = MutableStateFlow(prefs.autoDetectTv)
    val autoDetectTv: StateFlow<Boolean> = _autoDetectTv.asStateFlow()

    private var playbackJob: Job? = null
    private var mirrorJob: Job? = null

    // Predefined Virtual Lab Devices (Fallback & Interactive Simulation)
    private val simulatedDevices = listOf(
        CastDevice("sim_1", "Living Room TV", "192.168.1.45", DeviceType.CHROMECAST),
        CastDevice("sim_2", "Master Bed Roku", "192.168.1.12", DeviceType.ROKU),
        CastDevice("sim_3", "Family Space TV", "192.168.1.88", DeviceType.SAMSUNG),
        CastDevice("sim_4", "Office FireStick", "192.168.1.104", DeviceType.FIRE_TV),
        CastDevice("sim_5", "Playroom Display", "192.168.1.200", DeviceType.GENERIC_DLNA)
    )

    // Predefined beautiful scenic sample content
    private val sampleVideos = listOf(
        MediaItem("v_1", "Mountain Majestic Timelapse", "https://assets.mixkit.co/videos/preview/mixkit-timelapse-of-a-dark-cloudy-sky-over-mountains-42289-large.mp4", "Nature", "02:40", "18.4 MB", "video/mp4", MediaCategory.VIDEO),
        MediaItem("v_2", "Ocean Wave Relaxing Flow", "https://assets.mixkit.co/videos/preview/mixkit-ocean-waves-crashing-under-a-pastel-sky-43110-large.mp4", "Nature", "01:15", "12.1 MB", "video/mp4", MediaCategory.VIDEO),
        MediaItem("v_3", "Cosmic Forest Night View", "https://assets.mixkit.co/videos/preview/mixkit-stars-in-the-night-sky-over-a-forest-42288-large.mp4", "Cosmos", "03:10", "22.6 MB", "video/mp4", MediaCategory.VIDEO)
    )

    private val samplePhotos = listOf(
        MediaItem("p_1", "Deep Neon Cyberpunk Alley", "https://images.unsplash.com/photo-1515621061946-eff1c2a352bd?w=800", "Aesthetics", null, "450 KB", "image/jpeg", MediaCategory.PHOTO),
        MediaItem("p_2", "Misty Nordic Pines", "https://images.unsplash.com/photo-1502082553048-f009c37129b9?w=800", "Nature", null, "320 KB", "image/jpeg", MediaCategory.PHOTO),
        MediaItem("p_3", "Sunset Peak Over Clouds", "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=800", "Nature", null, "510 KB", "image/jpeg", MediaCategory.PHOTO),
        MediaItem("p_4", "Minimal Geometric Architecture", "https://images.unsplash.com/photo-1600585154340-be6161a56a0c?w=800", "Design", null, "280 KB", "image/jpeg", MediaCategory.PHOTO)
    )

    private val sampleMusic = listOf(
        MediaItem("m_1", "Lofi Sunset Drive", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3", "Chill", "06:12", "8.5 MB", "audio/mp3", MediaCategory.MUSIC),
        MediaItem("m_2", "Synthwave Horizon", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3", "Ambient", "05:44", "7.8 MB", "audio/mp3", MediaCategory.MUSIC),
        MediaItem("m_3", "Deep Forest Meditation", "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3", "Zen", "05:02", "6.9 MB", "audio/mp3", MediaCategory.MUSIC)
    )

    private val sampleFiles = listOf(
        MediaItem("f_1", "Family_Vacation_Clip_2026.mp4", "/storage/emulated/0/DCIM/Family_Vacation_Clip_2026.mp4", "DCIM", "01:30", "15.2 MB", "video/mp4", MediaCategory.FILE),
        MediaItem("f_2", "Meditation_Track_Relax.mp3", "/storage/emulated/0/Download/Meditation_Track_Relax.mp3", "Download", "04:50", "5.4 MB", "audio/mp3", MediaCategory.FILE),
        MediaItem("f_3", "Office_Projector_Presentation.pdf", "/storage/emulated/0/Documents/Office_Projector_Presentation.pdf", "Documents", null, "2.1 MB", "application/pdf", MediaCategory.FILE),
        MediaItem("f_4", "Sunset_Mountain_HighRes.png", "/storage/emulated/0/DCIM/Camera/Sunset_Mountain_HighRes.png", "DCIM", null, "4.2 MB", "image/png", MediaCategory.FILE)
    )

    init {
        // Load initial Bookmarks
        _bookmarks.value = listOf(
            WebBookmark("YouTube", "https://m.youtube.com"),
            WebBookmark("Vimeo Showcase", "https://vimeo.com/watch"),
            WebBookmark("DailyMotion", "https://www.dailymotion.com"),
            WebBookmark("Twitch Gaming", "https://m.twitch.tv"),
            WebBookmark("Internet Archive Media", "https://archive.org/details/movies")
        )

        nsdManager = context.getSystemService(Context.NSD_SERVICE) as NsdManager
        startDeviceScan()
        loadLocalMedia()
    }

    // Toggle simulated devices vs real NSD services
    fun toggleSimulationMode(enabled: Boolean) {
        _simulationMode.value = enabled
        if (enabled) {
            _discoveredDevices.value = (simulatedDevices + _discoveredDevices.value).distinctBy { it.id }
        } else {
            _discoveredDevices.value = _discoveredDevices.value.filter { !it.id.startsWith("sim_") }
        }
    }

    // Scan Network for Cast/UPnP/DLNA devices
    fun startDeviceScan() {
        if (_isScanning.value) return
        _isScanning.value = true

        viewModelScope.launch {
            // Seed with simulated devices first for best UX
            if (_simulationMode.value) {
                _discoveredDevices.value = simulatedDevices
            }

            // Real network NSD scan
            try {
                registerNsdListener()
            } catch (e: Exception) {
                logRemote("NSD scan registration failed: ${e.localizedMessage}")
            }

            // Let it scan for 4 seconds then complete visually
            delay(4000)
            _isScanning.value = false
        }
    }

    private fun registerNsdListener() {
        discoveryListener = object : NsdManager.DiscoveryListener {
            override fun onStartDiscoveryFailed(serviceType: String?, errorCode: Int) {
                nsdManager?.stopServiceDiscovery(this)
                _isScanning.value = false
            }

            override fun onStopDiscoveryFailed(serviceType: String?, errorCode: Int) {
                nsdManager?.stopServiceDiscovery(this)
                _isScanning.value = false
            }

            override fun onDiscoveryStarted(serviceType: String?) {}

            override fun onDiscoveryStopped(serviceType: String?) {}

            override fun onServiceFound(serviceInfo: NsdServiceInfo?) {
                if (serviceInfo == null) return
                val name = serviceInfo.serviceName ?: "Unknown Smart Display"
                val type = if (serviceInfo.serviceType.contains("googlecast")) {
                    DeviceType.CHROMECAST
                } else {
                    DeviceType.GENERIC_DLNA
                }
                
                // Add device (real ip will be resolved on selection)
                val device = CastDevice(
                    id = "nsd_${serviceInfo.serviceName}",
                    name = name,
                    ipAddress = "Resolving...",
                    type = type
                )

                viewModelScope.launch {
                    val currentList = _discoveredDevices.value.toMutableList()
                    if (currentList.none { it.id == device.id }) {
                        currentList.add(device)
                        _discoveredDevices.value = currentList
                    }
                }
            }

            override fun onServiceLost(serviceInfo: NsdServiceInfo?) {
                if (serviceInfo == null) return
                viewModelScope.launch {
                    _discoveredDevices.value = _discoveredDevices.value.filter { it.id != "nsd_${serviceInfo.serviceName}" }
                }
            }
        }

        try {
            nsdManager?.discoverServices(serviceTypeChromecast, NsdManager.PROTOCOL_DNS_SD, discoveryListener)
        } catch (e: Exception) {
            // Fallback
        }
    }

    override fun onCleared() {
        super.onCleared()
        try {
            discoveryListener?.let { nsdManager?.stopServiceDiscovery(it) }
        } catch (e: Exception) {}
        playbackJob?.cancel()
        mirrorJob?.cancel()
    }

    // Select Device to Connect
    fun selectDevice(device: CastDevice?) {
        viewModelScope.launch {
            if (device == null) {
                _selectedDevice.value = null
                logRemote("Disconnected from current TV.")
                // Stop ongoing cast
                stopCasting()
                return@launch
            }

            _isScanning.value = true
            logRemote("Connecting to ${device.name} at ${device.ipAddress}...")
            delay(1500) // Simulation of handshaking, SSDP, and port connection

            val connectedDevice = device.copy(isConnected = true)
            _selectedDevice.value = connectedDevice
            _isScanning.value = false
            logRemote("Connected to ${device.name} successfully!")

            // Keep device list updated
            _discoveredDevices.value = _discoveredDevices.value.map {
                if (it.id == device.id) connectedDevice else it.copy(isConnected = false)
            }
        }
    }

    // Local Media Querying
    fun loadLocalMedia() {
        _isLoadingMedia.value = true
        viewModelScope.launch(Dispatchers.IO) {
            // Attempt to read local files via content provider
            val tempVideos = mutableListOf<MediaItem>()
            val tempPhotos = mutableListOf<MediaItem>()
            val tempMusic = mutableListOf<MediaItem>()

            try {
                // Query MediaStore.Video
                val videoProjection = arrayOf(
                    MediaStore.Video.Media._ID,
                    MediaStore.Video.Media.TITLE,
                    MediaStore.Video.Media.DATA,
                    MediaStore.Video.Media.DURATION,
                    MediaStore.Video.Media.SIZE
                )
                context.contentResolver.query(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    videoProjection, null, null, null
                )?.use { cursor ->
                    val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                    val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE)
                    val pathCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)
                    val durCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                    val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)

                    while (cursor.moveToNext()) {
                        val durationMs = cursor.getLong(durCol)
                        val minutes = (durationMs / 1000) / 60
                        val seconds = (durationMs / 1000) % 60
                        val durStr = String.format("%02d:%02d", minutes, seconds)
                        val sizeMb = String.format("%.1f MB", cursor.getLong(sizeCol) / (1024f * 1024f))

                        tempVideos.add(
                            MediaItem(
                                id = "vid_${cursor.getString(idCol)}",
                                title = cursor.getString(titleCol) ?: "Local Video",
                                path = cursor.getString(pathCol),
                                folder = "Camera",
                                duration = durStr,
                                size = sizeMb,
                                mimeType = "video/*",
                                category = MediaCategory.VIDEO
                            )
                        )
                    }
                }

                // Query MediaStore.Images
                val imageProjection = arrayOf(
                    MediaStore.Images.Media._ID,
                    MediaStore.Images.Media.TITLE,
                    MediaStore.Images.Media.DATA,
                    MediaStore.Images.Media.SIZE
                )
                context.contentResolver.query(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    imageProjection, null, null, null
                )?.use { cursor ->
                    val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                    val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.TITLE)
                    val pathCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
                    val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)

                    while (cursor.moveToNext()) {
                        val sizeKb = String.format("%.0f KB", cursor.getLong(sizeCol) / 1024f)
                        tempPhotos.add(
                            MediaItem(
                                id = "img_${cursor.getString(idCol)}",
                                title = cursor.getString(titleCol) ?: "Local Photo",
                                path = cursor.getString(pathCol),
                                folder = "DCIM",
                                duration = null,
                                size = sizeKb,
                                mimeType = "image/*",
                                category = MediaCategory.PHOTO
                            )
                        )
                    }
                }

                // Query MediaStore.Audio
                val audioProjection = arrayOf(
                    MediaStore.Audio.Media._ID,
                    MediaStore.Audio.Media.TITLE,
                    MediaStore.Audio.Media.DATA,
                    MediaStore.Audio.Media.DURATION,
                    MediaStore.Audio.Media.SIZE
                )
                context.contentResolver.query(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    audioProjection, null, null, null
                )?.use { cursor ->
                    val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                    val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                    val pathCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
                    val durCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                    val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)

                    while (cursor.moveToNext()) {
                        val durationMs = cursor.getLong(durCol)
                        val minutes = (durationMs / 1000) / 60
                        val seconds = (durationMs / 1000) % 60
                        val durStr = String.format("%02d:%02d", minutes, seconds)
                        val sizeMb = String.format("%.1f MB", cursor.getLong(sizeCol) / (1024f * 1024f))

                        tempMusic.add(
                            MediaItem(
                                id = "mus_${cursor.getString(idCol)}",
                                title = cursor.getString(titleCol) ?: "Local Track",
                                path = cursor.getString(pathCol),
                                folder = "Music",
                                duration = durStr,
                                size = sizeMb,
                                mimeType = "audio/*",
                                category = MediaCategory.MUSIC
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                // If permission fails, we fallback gracefully to sample content
            }

            withContext(Dispatchers.Main) {
                // Merge queried media with our beautiful samples
                _videos.value = (tempVideos + sampleVideos).distinctBy { it.path }
                _photos.value = (tempPhotos + samplePhotos).distinctBy { it.path }
                _music.value = (tempMusic + sampleMusic).distinctBy { it.path }
                _files.value = sampleFiles // Local File Manager simulator is seeded with simulated folders
                _isLoadingMedia.value = false
            }
        }
    }

    // Casting Actions
    fun castItem(item: MediaItem) {
        if (_selectedDevice.value == null) {
            logRemote("Cannot cast: Please connect to a TV device first!")
            return
        }

        playbackJob?.cancel()
        _activeCastItem.value = item
        _playbackStatus.value = "PLAYING"
        _playbackProgress.value = 0f
        _elapsedTime.value = "00:00"
        logRemote("Casting ${item.category.name.lowercase()} '${item.title}' to ${_selectedDevice.value?.name}")

        // Start progressive timeline simulator for videos and music
        if (item.category == MediaCategory.VIDEO || item.category == MediaCategory.MUSIC) {
            val totalSec = item.duration?.let {
                val parts = it.split(":")
                if (parts.size == 2) parts[0].toInt() * 60 + parts[1].toInt() else 180
            } ?: 180

            playbackJob = viewModelScope.launch {
                var elapsedSec = 0
                while (elapsedSec <= totalSec && _playbackStatus.value == "PLAYING") {
                    delay(1000)
                    elapsedSec++
                    _playbackProgress.value = elapsedSec.toFloat() / totalSec.toFloat()
                    val minutes = elapsedSec / 60
                    val seconds = elapsedSec % 60
                    _elapsedTime.value = String.format("%02d:%02d", minutes, seconds)
                }
                if (elapsedSec >= totalSec) {
                    _playbackStatus.value = "STOPPED"
                    _playbackProgress.value = 1f
                }
            }
        }
    }

    fun play() {
        val item = _activeCastItem.value ?: return
        if (_playbackStatus.value != "PLAYING") {
            _playbackStatus.value = "PLAYING"
            logRemote("Resumed playback of '${item.title}'")
            castItem(item)
        }
    }

    fun pause() {
        val item = _activeCastItem.value ?: return
        playbackJob?.cancel()
        _playbackStatus.value = "PAUSED"
        logRemote("Paused '${item.title}' on TV")
    }

    fun stopCasting() {
        playbackJob?.cancel()
        _activeCastItem.value = null
        _playbackStatus.value = "STOPPED"
        _playbackProgress.value = 0f
        _elapsedTime.value = "00:00"
        logRemote("Stopped casting media.")
    }

    fun seekTo(progress: Float) {
        val item = _activeCastItem.value ?: return
        _playbackProgress.value = progress
        val totalSec = item.duration?.let {
            val parts = it.split(":")
            if (parts.size == 2) parts[0].toInt() * 60 + parts[1].toInt() else 180
        } ?: 180
        val targetSec = (totalSec * progress).toInt()
        val minutes = targetSec / 60
        val seconds = targetSec % 60
        _elapsedTime.value = String.format("%02d:%02d", minutes, seconds)
        logRemote("Seeked '${item.title}' to ${_elapsedTime.value} (${(progress * 100).toInt()}%)")
    }

    fun setVolume(volume: Int) {
        val clamped = volume.coerceIn(0, 100)
        _castVolume.value = clamped
        logRemote("Set TV Volume to $clamped%")
    }

    // Web Cast video detector
    fun detectWebVideo(url: String) {
        _detectedWebVideo.value = url
        logRemote("Detected streamable media source inside Web page!")
    }

    fun clearDetectedWebVideo() {
        _detectedWebVideo.value = null
    }

    // Mirroring Actions
    fun toggleMirroring(enabled: Boolean) {
        if (_selectedDevice.value == null) {
            logRemote("Cannot Mirror: Connect to a TV first!")
            return
        }

        _isMirroring.value = enabled
        mirrorJob?.cancel()

        if (enabled) {
            logRemote("Initializing Screen Projection stream...")
            mirrorJob = viewModelScope.launch {
                while (_isMirroring.value) {
                    delay(1000)
                    // Low Latency Game mode vs standard quality mode calculation
                    if (_isGameMode.value) {
                        _mirrorLatencyMs.value = (15..32).random()
                        _mirrorFps.value = (58..60).random()
                    } else {
                        _mirrorLatencyMs.value = (45..75).random()
                        _mirrorFps.value = (28..30).random()
                    }
                }
            }
            logRemote("Mirroring started successfully in ${_selectedDevice.value?.name}")
        } else {
            _mirrorLatencyMs.value = 0
            _mirrorFps.value = 0
            logRemote("Mirroring stopped.")
        }
    }

    fun setGameMode(enabled: Boolean) {
        _isGameMode.value = enabled
        logRemote("Switched Mirror Mode to ${if (enabled) "Low Latency (Game)" else "High Definition (Cinema)"}")
    }

    // TV Remote Tactile controls
    fun pressRemoteKey(key: String) {
        val tvName = _selectedDevice.value?.name ?: "No TV Connected"
        logRemote("KEYPRESS: Send '$key' to $tvName")
    }

    fun addBookmark(bookmark: WebBookmark) {
        _bookmarks.value = (_bookmarks.value + bookmark).distinctBy { it.url }
    }

    fun deleteBookmark(bookmark: WebBookmark) {
        _bookmarks.value = _bookmarks.value.filter { it.url != bookmark.url }
    }

    private fun logRemote(action: String) {
        val timestamp = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
        _remoteLogs.value = listOf("[$timestamp] $action") + _remoteLogs.value.take(24)
    }

    fun clearRemoteLogs() {
        _remoteLogs.value = emptyList()
    }

    // Settings Updates
    fun updateDarkTheme(enabled: Boolean) {
        _isDarkTheme.value = enabled
        prefs.isDarkMode = enabled
    }

    fun updateLanguage(lang: String) {
        _language.value = lang
        prefs.language = lang
    }

    fun updateAutoDetectTv(enabled: Boolean) {
        _autoDetectTv.value = enabled
        prefs.autoDetectTv = enabled
    }

    fun unlockPremiumSimulated() {
        prefs.isPremium = true
        // trigger UI state redraw
        viewModelScope.launch {
            logRemote("🎉 Congratulations! Infinity Cast Premium Unlocked.")
        }
    }
}
