package com.example.ui

import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.speech.tts.TextToSpeech
import androidx.compose.ui.platform.LocalContext
import com.example.data.BlockedLog
import com.example.data.CustomBlockedWord
import com.example.data.HistoryItem
import java.text.SimpleDateFormat
import java.util.*

// Brand Specific Colors
val GhostDarkBackground = Color(0xFF211D29)
val GhostTopBarBackground = Color(0xFF1A1622)
val GhostBoxBackground = Color(0xFF2A2433)
val GhostBorderColor = Color(0xFF3B3546)
val GhostTextPurple = Color(0xFFD4B4FF)
val GhostNeonPurple = Color(0xFFBB86FC)
val GhostNeonCyan = Color(0xFF03DAC6)
val GhostAccentBlue = Color(0xFF4862B8)
val GhostAccentGreen = Color(0xFF00B96B)
val GhostAccentPurple = Color(0xFF7A00FF)
val GhostAlertRed = Color(0xFFFF2B2B)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserMainScreen(
    viewModel: BrowserViewModel,
    modifier: Modifier = Modifier
) {
    val isSplashVisible by viewModel.isSplashVisible.collectAsStateWithLifecycle()
    val isWebViewOpen by viewModel.isWebViewOpen.collectAsStateWithLifecycle()
    val isBlockedWarningOpen by viewModel.isBlockedWarningOpen.collectAsStateWithLifecycle()
    val currentWebUrl by viewModel.currentWebUrl.collectAsStateWithLifecycle()
    val isWebPageLoading by viewModel.isWebPageLoading.collectAsStateWithLifecycle()
    val webProgress by viewModel.webProgress.collectAsStateWithLifecycle()
    val webTitle by viewModel.webTitle.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()

    var webViewInstance by remember { mutableStateOf<WebView?>(null) }

    var isMenuExpanded by remember { mutableStateOf(false) }
    var showQrScannerDialog by remember { mutableStateOf(false) }
    var qrInputText by remember { mutableStateOf("https://google.com") }
    var showAddHomeDialog by remember { mutableStateOf(false) }
    var newHomeTitle by remember { mutableStateOf("") }
    var newHomeUrl by remember { mutableStateOf("") }
    var newHomeSymbol by remember { mutableStateOf("🌐") }
    var showTextSizeDialog by remember { mutableStateOf(false) }
    var showMarkAdDialog by remember { mutableStateOf(false) }
    var customAdSelector by remember { mutableStateOf("") }
    var showClearDataDialog by remember { mutableStateOf(false) }
    var showAiAssistantDialog by remember { mutableStateOf(false) }
    var aiInputMessage by remember { mutableStateOf("") }

    val chatHistory by viewModel.chatHistory.collectAsStateWithLifecycle()
    val isAiGenerating by viewModel.isAiGenerating.collectAsStateWithLifecycle()
    val webTextZoom by viewModel.webTextZoom.collectAsStateWithLifecycle()
    val shortcuts by viewModel.shortcuts.collectAsStateWithLifecycle()

    val context = LocalContext.current
    var ttsInstance by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        val tts = TextToSpeech(context) { _ -> }
        tts.language = java.util.Locale.getDefault()
        ttsInstance = tts
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GhostDarkBackground)
    ) {
        // Core Layout when Splash is dismissed
        Column(modifier = Modifier.fillMaxSize()) {
            // Header Top Bar (only if WebView or Warning is NOT full-screening)
            if (!isWebViewOpen && !isBlockedWarningOpen) {
                TopBar(viewModel = viewModel)
            }

            // Main Frame (fill weight)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (isWebViewOpen) {
                    // Integrated safe browser WebView with internal controls
                    BackHandler(enabled = true) {
                        if (webViewInstance?.canGoBack() == true) {
                            webViewInstance?.goBack()
                        } else {
                            viewModel.closeWebView()
                        }
                    }

                    Column(modifier = Modifier.fillMaxSize()) {
                        // Embedded Browser Top Nav Header
                        Surface(
                            color = GhostTopBarBackground,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = {
                                    if (webViewInstance?.canGoBack() == true) {
                                        webViewInstance?.goBack()
                                    } else {
                                        viewModel.closeWebView()
                                    }
                                }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = Color.White
                                    )
                                }

                                IconButton(onClick = {
                                    if (webViewInstance?.canGoForward() == true) {
                                        webViewInstance?.goForward()
                                    }
                                }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Forward",
                                        tint = if (webViewInstance?.canGoForward() == true) Color.White else Color.Gray
                                    )
                                }

                                IconButton(onClick = {
                                    webViewInstance?.reload()
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Refresh",
                                        tint = Color.White
                                    )
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                // Active URL bar in WebView mode
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = GhostBoxBackground),
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 14.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        Text(
                                            text = currentWebUrl,
                                            color = Color.LightGray,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                IconButton(onClick = { viewModel.closeWebView() }) {
                                    Icon(
                                        imageVector = Icons.Default.Home,
                                        contentDescription = "Exit to home",
                                        tint = GhostNeonPurple
                                    )
                                }
                            }
                        }

                        // Web Loader linear progress indicator
                        if (isWebPageLoading) {
                            LinearProgressIndicator(
                                progress = { webProgress / 100f },
                                modifier = Modifier.fillMaxWidth(),
                                color = GhostNeonPurple,
                                trackColor = GhostDarkBackground,
                            )
                        } else {
                            HorizontalDivider(color = GhostBorderColor, thickness = 1.dp)
                        }

                        // WebView Frame
                        Box(modifier = Modifier.weight(1f)) {
                            AndroidView(
                                factory = { context ->
                                    WebView(context).apply {
                                        settings.apply {
                                            javaScriptEnabled = true
                                            domStorageEnabled = true
                                            builtInZoomControls = true
                                            displayZoomControls = false
                                            useWideViewPort = true
                                            loadWithOverviewMode = true
                                        }
                                        webViewClient = object : android.webkit.WebViewClient() {
                                            override fun shouldOverrideUrlLoading(
                                                view: android.webkit.WebView?,
                                                request: android.webkit.WebResourceRequest?
                                            ): Boolean {
                                                val url = request?.url?.toString()
                                                if (url != null) {
                                                    val isUrlAllowed = viewModel.checkUrlBeforeLoading(url)
                                                    if (!isUrlAllowed) {
                                                        return true // BLOCKED/INTERCEPTED!
                                                    }
                                                }
                                                return false
                                            }

                                            @Deprecated("Deprecated in Java")
                                            override fun shouldOverrideUrlLoading(
                                                view: android.webkit.WebView?,
                                                url: String?
                                            ): Boolean {
                                                if (url != null) {
                                                    val isUrlAllowed = viewModel.checkUrlBeforeLoading(url)
                                                    if (!isUrlAllowed) {
                                                        return true // BLOCKED/INTERCEPTED!
                                                    }
                                                }
                                                return false
                                            }

                                            override fun onPageStarted(
                                                view: android.webkit.WebView?,
                                                url: String?,
                                                favicon: android.graphics.Bitmap?
                                            ) {
                                                super.onPageStarted(view, url, favicon)
                                                viewModel.setWebViewLoadingState(true, 15)
                                            }

                                            override fun onPageFinished(
                                                view: android.webkit.WebView?,
                                                url: String?
                                            ) {
                                                super.onPageFinished(view, url)
                                                viewModel.setWebViewLoadingState(false)
                                                if (url != null && view != null) {
                                                    val title = view.title ?: "Safe Web Site"
                                                    viewModel.setWebPageTitle(title)
                                                    viewModel.saveHistoryItem(title, url)
                                                }
                                            }
                                        }
                                        webChromeClient = object : android.webkit.WebChromeClient() {
                                            override fun onProgressChanged(
                                                view: android.webkit.WebView?,
                                                newProgress: Int
                                            ) {
                                                super.onProgressChanged(view, newProgress)
                                                viewModel.setWebViewLoadingState(true, newProgress)
                                            }

                                            override fun onReceivedTitle(
                                                view: WebView?,
                                                title: String?
                                            ) {
                                                super.onReceivedTitle(view, title)
                                                if (title != null) {
                                                    viewModel.setWebPageTitle(title)
                                                }
                                            }
                                        }
                                        webViewInstance = this
                                        loadUrl(currentWebUrl)
                                    }
                                },
                                update = { webView ->
                                    webView.settings.textZoom = webTextZoom
                                    if (webView.url != currentWebUrl && currentWebUrl.isNotEmpty()) {
                                        val isUrlAllowed = viewModel.checkUrlBeforeLoading(currentWebUrl)
                                        if (isUrlAllowed) {
                                            webView.loadUrl(currentWebUrl)
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                } else if (isBlockedWarningOpen) {
                    // Safe Shield block Warning banner
                    WarningOverlay(viewModel = viewModel)
                } else {
                    // Central tab selector
                    when (currentTab) {
                        0 -> HomeScreen(viewModel = viewModel)
                        1 -> SafeShieldScreen(viewModel = viewModel)
                        2 -> FocusScreen(viewModel = viewModel)
                        3 -> SettingsScreen(viewModel = viewModel)
                        4 -> HistoryScreen(viewModel = viewModel)
                    }
                }
            }

            // Bottom Navigation (only if WebView or Warning is NOT active)
            if (!isWebViewOpen && !isBlockedWarningOpen) {
                BottomBar(viewModel = viewModel, currentTab = currentTab)
            }
        }

        // Overlay Splash Screen on Launch
        if (isSplashVisible) {
            SplashOverlay()
        }

        // Floating menu button & Overlays when Splash is dismissed
        if (!isSplashVisible) {
            // Semi-transparent backdrop when menu is open
            if (isMenuExpanded) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f))
                        .clickable { isMenuExpanded = false }
                )
            }

            // Circular floating menu button matching requested style exactly
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        end = 20.dp,
                        bottom = if (isWebViewOpen || isBlockedWarningOpen) 20.dp else 100.dp
                    ),
                contentAlignment = Alignment.BottomEnd
            ) {
                Box(
                    modifier = Modifier
                        .size(55.dp)
                        .clip(CircleShape)
                        .background(GhostAccentPurple)
                        .clickable {
                            isMenuExpanded = !isMenuExpanded
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "☰",
                        color = Color.White,
                        fontSize = 28.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Sliding Menu Drawer
            AnimatedVisibility(
                visible = isMenuExpanded,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it }),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Surface(
                    color = Color(0xFF1D1B22), // Matching #1d1b22 exactly
                    shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .clickable(enabled = true, onClick = {}) // block clicks propagating
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Slider Handle
                        Box(
                            modifier = Modifier
                                .width(40.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color.Gray.copy(alpha = 0.5f))
                        )
                        Spacer(modifier = Modifier.height(24.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                            // Row 1
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                val itemActions1 = listOf(
                                    Triple("📷", "Scan QR") { showQrScannerDialog = true },
                                    Triple("➕", "Add Home") { showAddHomeDialog = true },
                                    Triple("🔊", "Read") {
                                        val textToSpeak = if (isWebViewOpen) {
                                            "Now reading: $webTitle. Website address is: $currentWebUrl."
                                        } else {
                                            "Welcome to GhostM Browser, developed by Sigma. Your safety sandbox is online and fully secured by AI Safe Shield."
                                        }
                                        ttsInstance?.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, null)
                                    },
                                    Triple("🤖", "AI") { showAiAssistantDialog = true },
                                    Triple("🔄", "Rotate") {
                                        val activity = context as? android.app.Activity
                                        if (activity != null) {
                                            activity.requestedOrientation = if (activity.requestedOrientation == android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE) {
                                                android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                                            } else {
                                                android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                                            }
                                        }
                                    }
                                )
                                itemActions1.forEach { act ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    isMenuExpanded = false
                                                    act.third()
                                                },
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(text = act.first, fontSize = 25.sp)
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(text = act.second, fontSize = 12.sp, color = Color.White)
                                        }
                                    }
                                }
                            }

                            // Row 2
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                val isAdBlockOn = viewModel.isFakeAdsBlockEnabled.value
                                val itemActions2 = listOf(
                                    Triple("🚫", if (isAdBlockOn) "AdBlock: ON" else "AdBlock: OFF") {
                                        viewModel.toggleFakeAdsBlock(!isAdBlockOn)
                                    },
                                    Triple("📜", "History") { viewModel.selectTab(4) },
                                    Triple("✏", "Mark Ad") { showMarkAdDialog = true },
                                    Triple("🔠", "Text Size") { showTextSizeDialog = true },
                                    Triple("🗑", "Clear Data") { showClearDataDialog = true },
                                    Triple("⚙", "Settings") { viewModel.selectTab(3) }
                                )
                                itemActions2.forEach { act ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    isMenuExpanded = false
                                                    act.third()
                                                },
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(text = act.first, fontSize = 25.sp)
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = act.second,
                                                fontSize = 12.sp,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Action Dialogs & Sheets
        if (showQrScannerDialog) {
            AlertDialog(
                onDismissRequest = { showQrScannerDialog = false },
                containerColor = Color(0xFF131118),
                textContentColor = Color.White,
                title = { Text("📷 Scan QR web link", fontWeight = FontWeight.Bold, color = GhostNeonPurple) },
                text = {
                    Column {
                        Text("Simulating safe secure scanning viewfinder:", fontSize = 13.sp, color = Color.LightGray)
                        Spacer(modifier = Modifier.height(15.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .border(BorderStroke(2.dp, GhostNeonPurple), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("VIEWFINDER RADAR ACTIVE", fontSize = 11.sp, color = Color.Gray)
                                Spacer(modifier = Modifier.height(10.dp))
                                // Elegant moving horizontal green bar indicator
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.8f)
                                        .height(2.dp)
                                        .background(GhostNeonCyan)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(15.dp))
                        OutlinedTextField(
                            value = qrInputText,
                            onValueChange = { qrInputText = it },
                            label = { Text("Scanned / Paste URL", color = Color.Gray) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GhostNeonPurple,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showQrScannerDialog = false
                            if (qrInputText.isNotEmpty()) {
                                viewModel.triggerWebSearch(qrInputText)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GhostAccentPurple)
                    ) {
                        Text("Simulate Scan")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showQrScannerDialog = false }) {
                        Text("Cancel", color = Color.Gray)
                    }
                }
            )
        }

        if (showAddHomeDialog) {
            AlertDialog(
                onDismissRequest = { showAddHomeDialog = false },
                containerColor = Color(0xFF131118),
                textContentColor = Color.White,
                title = { Text("➕ Fast Bookmark Shortcut", fontWeight = FontWeight.Bold, color = GhostNeonPurple) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Bookmarks stay on your safety sandbox launcher home:", fontSize = 13.sp, color = Color.LightGray)
                        OutlinedTextField(
                            value = newHomeTitle,
                            onValueChange = { newHomeTitle = it },
                            label = { Text("Shortcut Name", color = Color.Gray) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GhostNeonPurple,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        OutlinedTextField(
                            value = newHomeUrl,
                            onValueChange = { newHomeUrl = it },
                            label = { Text("Address URL (https://...)", color = Color.Gray) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GhostNeonPurple,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Symbol Picker:", fontSize = 13.sp, color = Color.Gray)
                            val symbols = listOf("🌐", "▶", "📘", "🤖", "🕋")
                            symbols.forEach { sym ->
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(if (newHomeSymbol == sym) GhostAccentPurple else Color.DarkGray, shape = CircleShape)
                                        .clickable { newHomeSymbol = sym },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(sym, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newHomeTitle.isNotEmpty() && newHomeUrl.isNotEmpty()) {
                                viewModel.addShortcut(newHomeTitle, newHomeSymbol, "#7A00FF", newHomeUrl)
                                showAddHomeDialog = false
                                newHomeTitle = ""
                                newHomeUrl = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GhostAccentPurple)
                    ) {
                        Text("Add Home")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddHomeDialog = false }) {
                        Text("Cancel", color = Color.Gray)
                    }
                }
            )
        }

        if (showTextSizeDialog) {
            AlertDialog(
                onDismissRequest = { showTextSizeDialog = false },
                containerColor = Color(0xFF131118),
                title = { Text("🔠 Configure Web Fonts zoom", fontWeight = FontWeight.Bold, color = GhostNeonPurple) },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Current text font scaling: $webTextZoom%", color = Color.White, fontSize = 15.sp)
                        Spacer(modifier = Modifier.height(15.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            val scales = listOf(80, 100, 120, 150)
                            scales.forEach { scale ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = if (webTextZoom == scale) GhostAccentPurple else GhostBoxBackground),
                                    modifier = Modifier
                                        .width(60.dp)
                                        .clickable {
                                            viewModel.setWebTextZoom(scale)
                                        }
                                ) {
                                    Box(modifier = Modifier.padding(10.dp), contentAlignment = Alignment.Center) {
                                        Text("$scale%", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showTextSizeDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = GhostAccentPurple)
                    ) {
                        Text("OK")
                    }
                }
            )
        }

        if (showMarkAdDialog) {
            AlertDialog(
                onDismissRequest = { showMarkAdDialog = false },
                containerColor = Color(0xFF131118),
                title = { Text("✏ Custom Shield Blocker Rule", fontWeight = FontWeight.Bold, color = GhostNeonPurple) },
                text = {
                    Column {
                        Text("Add keyword or domain name to blocklist database:", fontSize = 13.sp, color = Color.LightGray)
                        Spacer(modifier = Modifier.height(15.dp))
                        OutlinedTextField(
                            value = customAdSelector,
                            onValueChange = { customAdSelector = it },
                            label = { Text("Filter Keyword (e.g. adserver)", color = Color.Gray) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GhostNeonPurple,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (customAdSelector.isNotEmpty()) {
                                viewModel.addCustomBlockedWord(customAdSelector)
                                showMarkAdDialog = false
                                customAdSelector = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GhostAccentPurple)
                    ) {
                        Text("Append Rule")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showMarkAdDialog = false }) {
                        Text("Cancel", color = Color.Gray)
                    }
                }
            )
        }

        if (showClearDataDialog) {
            AlertDialog(
                onDismissRequest = { showClearDataDialog = false },
                containerColor = Color(0xFF131118),
                title = { Text("🗑 Wipe secure storage?", fontWeight = FontWeight.Bold, color = GhostAlertRed) },
                text = {
                    Text("This shreds and clears all cookie cache, secure logs history, and custom shield filters. This action cannot be undone.", color = Color.White)
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.clearHistory()
                            viewModel.clearBlockedLogs()
                            showClearDataDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GhostAlertRed)
                    ) {
                        Text("Wipe Storage")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearDataDialog = false }) {
                        Text("Cancel", color = Color.Gray)
                    }
                }
            )
        }

        if (showAiAssistantDialog) {
            // Elegant sliding chatbot dialog
            AlertDialog(
                onDismissRequest = { showAiAssistantDialog = false },
                containerColor = Color(0xFF131118),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(480.dp),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🤖 GhostM AI Assistant", fontWeight = FontWeight.Bold, color = GhostNeonPurple)
                        Spacer(modifier = Modifier.weight(1f))
                        Text(if (isAiGenerating) "Thinking..." else "Online", fontSize = 11.sp, color = if (isAiGenerating) GhostNeonCyan else Color.Green)
                    }
                },
                text = {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Scrollable chat box
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .background(Color(0xFF0D0B10), RoundedCornerShape(12.dp))
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(chatHistory) { msg ->
                                val isUser = msg.sender == "user"
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                                ) {
                                    Card(
                                        shape = RoundedCornerShape(
                                            topStart = 14.dp,
                                            topEnd = 14.dp,
                                            bottomStart = if (isUser) 14.dp else 0.dp,
                                            bottomEnd = if (isUser) 0.dp else 14.dp
                                        ),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isUser) GhostAccentPurple else Color(0xFF221F28)
                                        ),
                                        modifier = Modifier.widthIn(max = 200.dp)
                                    ) {
                                        Text(
                                            text = msg.text,
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Text input line
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = aiInputMessage,
                                onValueChange = { aiInputMessage = it },
                                placeholder = { Text("Ask GhostM AI...", color = Color.Gray, fontSize = 13.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GhostNeonPurple,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                )
                            )
                            IconButton(
                                onClick = {
                                    if (aiInputMessage.isNotEmpty()) {
                                        viewModel.sendMessageToAI(aiInputMessage, currentWebUrl)
                                        aiInputMessage = ""
                                    }
                                },
                                enabled = !isAiGenerating,
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(GhostAccentPurple, shape = CircleShape)
                            ) {
                                Icon(Icons.Filled.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showAiAssistantDialog = false }) {
                        Text("Close", color = GhostNeonPurple, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

/* TOP HEADER COMPOSE */
@Composable
fun TopBar(viewModel: BrowserViewModel) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    Surface(
        color = GhostTopBarBackground,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🔍",
                fontSize = 18.sp,
                modifier = Modifier.padding(end = 6.dp)
            )

            // Search textfield matching input attributes
            TextField(
                value = searchQuery,
                onValueChange = { viewModel.onSearchQueryChanged(it) },
                placeholder = {
                    Text(
                        "Search anything safely...",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        viewModel.triggerWebSearch(searchQuery)
                    }
                ),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = GhostBoxBackground,
                    unfocusedContainerColor = GhostBoxBackground,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    disabledTextColor = Color.Gray,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .padding(end = 8.dp)
            )

            IconButton(onClick = { viewModel.selectTab(3) }) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Settings Menu",
                    tint = Color.White
                )
            }
        }
    }
}

/* BOTTOM NAVIGATION MENU BAR COMPOSE */
@Composable
fun BottomBar(viewModel: BrowserViewModel, currentTab: Int) {
    NavigationBar(
        containerColor = GhostTopBarBackground,
        tonalElevation = 4.dp,
        modifier = Modifier.navigationBarsPadding(),
    ) {
        NavigationBarItem(
            selected = currentTab == 0,
            onClick = { viewModel.selectTab(0) },
            icon = {
                Icon(
                    imageVector = if (currentTab == 0) Icons.Filled.Home else Icons.Outlined.Home,
                    contentDescription = "Home"
                )
            },
            label = { Text("Home", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = GhostNeonPurple,
                selectedTextColor = GhostNeonPurple,
                indicatorColor = GhostDarkBackground,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )

        NavigationBarItem(
            selected = currentTab == 1,
            onClick = { viewModel.selectTab(1) },
            icon = {
                Icon(
                    imageVector = if (currentTab == 1) Icons.Filled.Shield else Icons.Outlined.Shield,
                    contentDescription = "Safe Shield"
                )
            },
            label = { Text("SafeLogs", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = GhostNeonPurple,
                selectedTextColor = GhostNeonPurple,
                indicatorColor = GhostDarkBackground,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )

        NavigationBarItem(
            selected = currentTab == 2,
            onClick = { viewModel.selectTab(2) },
            icon = {
                Icon(
                    imageVector = if (currentTab == 2) Icons.Filled.School else Icons.Outlined.School,
                    contentDescription = "Focus / Kids"
                )
            },
            label = { Text("Locker", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = GhostNeonPurple,
                selectedTextColor = GhostNeonPurple,
                indicatorColor = GhostDarkBackground,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )

        NavigationBarItem(
            selected = currentTab == 3,
            onClick = { viewModel.selectTab(3) },
            icon = {
                Icon(
                    imageVector = if (currentTab == 3) Icons.Filled.Settings else Icons.Outlined.Settings,
                    contentDescription = "Islamic & Settings"
                )
            },
            label = { Text("Islamic", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = GhostNeonPurple,
                selectedTextColor = GhostNeonPurple,
                indicatorColor = GhostDarkBackground,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )

        NavigationBarItem(
            selected = currentTab == 4,
            onClick = { viewModel.selectTab(4) },
            icon = {
                Icon(
                    imageVector = if (currentTab == 4) Icons.Filled.History else Icons.Outlined.History,
                    contentDescription = "History"
                )
            },
            label = { Text("History", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = GhostNeonPurple,
                selectedTextColor = GhostNeonPurple,
                indicatorColor = GhostDarkBackground,
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray
            )
        )
    }
}

/* TAB 0: HOME COMPOSABLE */
@Composable
fun HomeScreen(viewModel: BrowserViewModel) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val shortcuts by viewModel.shortcuts.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        contentPadding = PaddingValues(vertical = 20.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(50.dp))

            // Centered Brand Title - Beautifully rounded, small, and light logo badge
            Box(
                modifier = Modifier
                    .size(80.dp) // Small
                    .clip(CircleShape) // Round it up
                    .background(Color(0xFF16131F))
                    .border(BorderStroke(1.dp, GhostNeonPurple.copy(alpha = 0.4f)), CircleShape)
                    .padding(3.dp)
                    .border(BorderStroke(1.5.dp, GhostNeonPurple), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "GM",
                    fontSize = 26.sp, // Small & Light
                    fontWeight = FontWeight.ExtraLight, // Light
                    color = Color.White,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "GhostM Browser",
                fontSize = 18.sp,
                color = GhostNeonPurple,
                fontWeight = FontWeight.Medium,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            // Dynamic tagline description styled nicely as a light and small subtitle
            Text(
                text = "You came there, put it down, round it up, make it small and light.",
                fontSize = 12.sp,
                fontWeight = FontWeight.Light,
                textAlign = TextAlign.Center,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 25.dp, start = 20.dp, end = 20.dp)
            )

            // Main Input search box
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.onSearchQueryChanged(it) },
                placeholder = {
                    Text(
                        "Search websites safely...",
                        color = Color.Gray,
                        fontSize = 15.sp,
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        viewModel.triggerWebSearch(searchQuery)
                    }
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GhostTextPurple,
                    unfocusedBorderColor = GhostBorderColor,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    disabledTextColor = Color.Gray
                ),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Dynamic Icons Shortcuts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                shortcuts.forEach { item ->
                    val colorValue = try {
                        Color(android.graphics.Color.parseColor(item.hexColor))
                    } catch (e: Exception) {
                        GhostAccentPurple
                    }
                    QuickAppShortcutItem(
                        label = item.label,
                        symbol = item.symbol,
                        containerColor = colorValue,
                        onClick = { viewModel.triggerWebSearch(item.url) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Grid displaying features
            Row(modifier = Modifier.fillMaxWidth()) {
                FeatureBox(
                    title = "🛡 Safe Shield",
                    description = "Adult Block\nAI Protection\nFake Ads Block\nPopup Block",
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(15.dp))
                FeatureBox(
                    title = "⚡ Fast Mode",
                    description = "Ultra Fast\nRAM Saver\nLite Mode\nSmooth Engine",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(15.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                FeatureBox(
                    title = "👶 Kids Mode",
                    description = "Safe YouTube\nLearning Sites\nParents Lock",
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(15.dp))
                FeatureBox(
                    title = "☪ Islamic Mode",
                    description = "Prayer Time\nDaily Hadith\nHaram Block",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun QuickAppShortcutItem(
    label: String,
    symbol: String,
    containerColor: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(65.dp)
                .background(containerColor, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = symbol, fontSize = 28.sp, color = Color.White)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = label, fontSize = 13.sp, color = Color.LightGray)
    }
}

@Composable
fun FeatureBox(
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = GhostBoxBackground),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, GhostBorderColor),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = GhostTextPurple,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Text(
                text = description,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = Color.LightGray
            )
        }
    }
}

/* TAB 1: SAFE SHIELD & BLOCKED LOGS COMPOSABLE */
@Composable
fun SafeShieldScreen(viewModel: BrowserViewModel) {
    val isSafeShieldEnabled by viewModel.isSafeShieldEnabled.collectAsStateWithLifecycle()
    val isAdultBlockEnabled by viewModel.isAdultBlockEnabled.collectAsStateWithLifecycle()
    val isFakeAdsBlockEnabled by viewModel.isFakeAdsBlockEnabled.collectAsStateWithLifecycle()
    val isPopupBlockEnabled by viewModel.isPopupBlockEnabled.collectAsStateWithLifecycle()

    val customWords by viewModel.customBlockedWords.collectAsStateWithLifecycle()
    val blockedLogs by viewModel.blockedLogs.collectAsStateWithLifecycle()

    var newWordText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(vertical = 20.dp)
    ) {
        item {
            Text(
                text = "🛡 Safe Shield Protection",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = GhostTextPurple,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Toggles Board
            Card(
                colors = CardDefaults.cardColors(containerColor = GhostBoxBackground),
                border = BorderStroke(1.dp, GhostBorderColor),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        "SHIELD CONTROLS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    ToggleItem(
                        title = "Enable Safe Shield",
                        subtitle = "Ultimate dynamic web scanner Protection active",
                        enabled = isSafeShieldEnabled,
                        onCheckedChange = { viewModel.toggleSafeShield(it) }
                    )

                    HorizontalDivider(color = GhostBorderColor, thickness = 0.8.dp, modifier = Modifier.padding(vertical = 10.dp))

                    ToggleItem(
                        title = "Block Adult Content",
                        subtitle = "Ensures absolute prevention of unsafe media content",
                        enabled = isAdultBlockEnabled && isSafeShieldEnabled,
                        onCheckedChange = { viewModel.toggleAdultBlock(it) }
                    )

                    HorizontalDivider(color = GhostBorderColor, thickness = 0.8.dp, modifier = Modifier.padding(vertical = 10.dp))

                    ToggleItem(
                        title = "Prevent Fake Ads",
                        subtitle = "Stops spoofed landing pages & deceptive scams",
                        enabled = isFakeAdsBlockEnabled && isSafeShieldEnabled,
                        onCheckedChange = { viewModel.toggleFakeAdsBlock(it) }
                    )

                    HorizontalDivider(color = GhostBorderColor, thickness = 0.8.dp, modifier = Modifier.padding(vertical = 10.dp))

                    ToggleItem(
                        title = "Block Redirects & Popups",
                        subtitle = "Guarantees no hidden layers redirect you",
                        enabled = isPopupBlockEnabled && isSafeShieldEnabled,
                        onCheckedChange = { viewModel.togglePopupBlock(it) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "➕ Add Custom Blocked Words",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = GhostTextPurple,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            // Custom blacklist form input
            Card(
                colors = CardDefaults.cardColors(containerColor = GhostBoxBackground),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, GhostBorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = newWordText,
                        onValueChange = { newWordText = it },
                        placeholder = { Text("E.g: gambling, badword...", fontSize = 14.sp) },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = GhostDarkBackground,
                            unfocusedContainerColor = GhostDarkBackground,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Button(
                        onClick = {
                            if (newWordText.isNotBlank()) {
                                viewModel.addCustomBlockedWord(newWordText)
                                newWordText = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GhostAccentPurple),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Add")
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Listing of custom blocklist words
            if (customWords.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = GhostBoxBackground),
                    border = BorderStroke(0.6.dp, GhostBorderColor),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            "YOUR REGISTERED PHRASES",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        customWords.forEach { word ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "⛔  ${word.word}",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete phrase",
                                    tint = GhostAlertRed,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { viewModel.removeCustomBlockedWord(word) }
                                        .padding(4.dp)
                                        .size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🚨 GhostM Block Logs",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = GhostTextPurple
                )

                if (blockedLogs.isNotEmpty()) {
                    Text(
                        text = "Clear Logs",
                        color = GhostAlertRed,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .clickable { viewModel.clearBlockedLogs() }
                            .padding(4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }

        if (blockedLogs.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = GhostBoxBackground),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(26.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Outlined.VerifiedUser,
                                contentDescription = "Active safe status",
                                tint = GhostNeonCyan,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                "No blocks recorded! Device is fully secure.",
                                color = Color.Gray,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        } else {
            items(blockedLogs) { log ->
                BlockedLogItem(log = log)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun ToggleItem(
    title: String,
    subtitle: String,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = Color.LightGray,
                lineHeight = 14.sp
            )
        }
        Switch(
            checked = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = GhostNeonPurple,
                checkedTrackColor = GhostAccentPurple
            )
        )
    }
}

@Composable
fun BlockedLogItem(log: BlockedLog) {
    val dateString = remember(log.timestamp) {
        val sdf = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
        sdf.format(Date(log.timestamp))
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = GhostBoxBackground),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFF4C2A30))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🚨 BLOCKED SITE REFUSED",
                    color = GhostAlertRed,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = dateString,
                    color = Color.Gray,
                    fontSize = 10.sp
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = log.queryOrUrl,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Reason: ${log.cause}",
                color = GhostTextPurple,
                fontSize = 12.sp
            )
        }
    }
}

/* TAB 2: LOCKER / KIDS FOCUS MODE COMPOSABLE */
@Composable
fun FocusScreen(viewModel: BrowserViewModel) {
    val isKidsModeEnabled by viewModel.isKidsModeEnabled.collectAsStateWithLifecycle()
    val isParentsLockEnabled by viewModel.isParentsLockEnabled.collectAsStateWithLifecycle()
    val parentsPin by viewModel.parentsPin.collectAsStateWithLifecycle()

    var showPinDialog by remember { mutableStateOf(false) }
    var enteringPinText by remember { mutableStateOf("") }
    var settingNewPinMode by remember { mutableStateOf(false) }
    var actionToPerformOnSuccess: (() -> Unit)? by remember { mutableStateOf(null) }
    var pinErrorMessage by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp),
        contentPadding = PaddingValues(vertical = 20.dp)
    ) {
        item {
            Text(
                text = "👶 Kids Focus Mode & Parental Locker",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = GhostTextPurple,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Parental Lock Settings Controller
            Card(
                colors = CardDefaults.cardColors(containerColor = GhostBoxBackground),
                border = BorderStroke(1.dp, GhostBorderColor),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        "PARENT CONTROLS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Parental PIN Status Check
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Parents PIN Code Lock",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (parentsPin.isNotEmpty()) {
                                    "Locked with secure 4-digit PIN code"
                                } else {
                                    "No lock set! Create a PIN to restrict safe configurations"
                                },
                                fontSize = 11.sp,
                                color = Color.LightGray
                            )
                        }

                        Button(
                            onClick = {
                                enteringPinText = ""
                                pinErrorMessage = ""
                                if (parentsPin.isEmpty()) {
                                    settingNewPinMode = true
                                    showPinDialog = true
                                } else {
                                    // Let parent clear or edit PIN
                                    settingNewPinMode = false
                                    showPinDialog = true
                                    actionToPerformOnSuccess = {
                                        viewModel.setParentsLock(false, "")
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (parentsPin.isNotEmpty()) GhostBoxBackground else GhostAccentPurple
                            ),
                            border = if (parentsPin.isNotEmpty()) BorderStroke(1.dp, GhostBorderColor) else null,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(if (parentsPin.isNotEmpty()) "Change" else "Setup PIN", fontSize = 12.sp)
                        }
                    }

                    HorizontalDivider(color = GhostBorderColor, thickness = 0.8.dp, modifier = Modifier.padding(vertical = 12.dp))

                    // Kids Mode Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Toggle Kids Mode",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                "Limits web browsing uniquely to verified safe portals",
                                fontSize = 11.sp,
                                color = Color.LightGray
                            )
                        }

                        Switch(
                            checked = isKidsModeEnabled,
                            onCheckedChange = { checkValue ->
                                if (parentsPin.isNotEmpty()) {
                                    // Force PIN code check first!
                                    enteringPinText = ""
                                    pinErrorMessage = ""
                                    settingNewPinMode = false
                                    showPinDialog = true
                                    actionToPerformOnSuccess = {
                                        viewModel.toggleKidsMode(checkValue)
                                    }
                                } else {
                                    viewModel.toggleKidsMode(checkValue)
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = GhostNeonPurple,
                                checkedTrackColor = GhostAccentPurple
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                "✅ Kids Safe Approved Domains",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = GhostTextPurple,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Explaining domain policy
            Card(
                colors = CardDefaults.cardColors(containerColor = GhostBoxBackground),
                border = BorderStroke(1.dp, GhostBorderColor),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        "When Kids Mode is active, only safe educational sites are allowed to load. General web searches will block immediately to protect infants.",
                        fontSize = 12.sp,
                        color = Color.LightGray,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    viewModel.kidsAllowedDomains.forEach { domain ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "🎓  ",
                                fontSize = 13.sp
                            )
                            Text(
                                text = domain,
                                fontSize = 13.sp,
                                color = GhostNeonCyan,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clickable {
                                        if (isKidsModeEnabled) {
                                            viewModel.triggerWebSearch(domain)
                                        }
                                    }
                                    .padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Modal dialog to input PIN Code
    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            containerColor = GhostDarkBackground,
            title = {
                Text(
                    text = if (settingNewPinMode) "Create Parent PIN" else "Verify Parent Access",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column {
                    Text(
                        text = if (settingNewPinMode) {
                            "Setup a 4-digit numeric code to unlock kids configurations in the future."
                        } else {
                            "Enter parent code to continue."
                        },
                        fontSize = 13.sp,
                        color = Color.LightGray,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    TextField(
                        value = enteringPinText,
                        onValueChange = {
                            if (it.length <= 4 && it.all { char -> char.isDigit() }) {
                                enteringPinText = it
                            }
                        },
                        placeholder = { Text("xxxx", color = Color.Gray) },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.NumberPassword,
                            imeAction = ImeAction.Done
                        ),
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = GhostBoxBackground,
                            unfocusedContainerColor = GhostBoxBackground,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (pinErrorMessage.isNotEmpty()) {
                        Text(
                            text = pinErrorMessage,
                            color = GhostAlertRed,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = GhostAccentPurple),
                    onClick = {
                        if (settingNewPinMode) {
                            if (enteringPinText.length == 4) {
                                viewModel.setParentsLock(true, enteringPinText)
                                showPinDialog = false
                            } else {
                                pinErrorMessage = "PIN must be exactly 4 digits"
                            }
                        } else {
                            if (enteringPinText == parentsPin) {
                                showPinDialog = false
                                actionToPerformOnSuccess?.invoke()
                            } else {
                                pinErrorMessage = "Incorrect PIN code. Try again."
                            }
                        }
                    }
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) {
                    Text("Cancel", color = Color.LightGray)
                }
            }
        )
    }
}

/* TAB 3: ISLAMIC MODE & GENERAL SETTINGS COMPOSABLE */
@Composable
fun SettingsScreen(viewModel: BrowserViewModel) {
    val isIslamicModeEnabled by viewModel.isIslamicModeEnabled.collectAsStateWithLifecycle()
    val isHaramBlockEnabled by viewModel.isHaramBlockEnabled.collectAsStateWithLifecycle()
    val islamicCity by viewModel.islamicCity.collectAsStateWithLifecycle()

    val currentTimes = remember(islamicCity) {
        viewModel.prayTimesMap[islamicCity] ?: emptyMap()
    }

    var expandedDropdown by remember { mutableStateOf(false) }

    // Randomize daily Hadith based on date
    val hadithIndex = remember {
        val cal = Calendar.getInstance()
        cal.get(Calendar.DAY_OF_YEAR) % viewModel.dailyHadiths.size
    }
    val currentHadith = viewModel.dailyHadiths[hadithIndex]

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp),
        contentPadding = PaddingValues(vertical = 20.dp)
    ) {
        item {
            Text(
                text = "🕋 Islamic Mode Safe Environment",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = GhostTextPurple,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Islamic Guard Box
            Card(
                colors = CardDefaults.cardColors(containerColor = GhostBoxBackground),
                border = BorderStroke(1.dp, GhostBorderColor),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        "ISLAMIC OPTIONS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    ToggleItem(
                        title = "Enable Islamic Mode",
                        subtitle = "Features Daily Hadith & auto calculations",
                        enabled = isIslamicModeEnabled,
                        onCheckedChange = { viewModel.toggleIslamicMode(it) }
                    )

                    if (isIslamicModeEnabled) {
                        HorizontalDivider(color = GhostBorderColor, thickness = 0.8.dp, modifier = Modifier.padding(vertical = 12.dp))

                        ToggleItem(
                            title = "Haram Site Protection",
                            subtitle = "Strict filters for alcohol, pork, and gambling",
                            enabled = isHaramBlockEnabled,
                            onCheckedChange = { viewModel.toggleHaramBlock(it) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Dynamic view showing Islamic calculators
            if (isIslamicModeEnabled) {
                Text(
                    "📅 Accurate Calculations",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = GhostTextPurple,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                // Select city dropdown
                Card(
                    colors = CardDefaults.cardColors(containerColor = GhostBoxBackground),
                    border = BorderStroke(1.dp, GhostBorderColor),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedDropdown = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("📍", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Zone: $islamicCity",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Expand cities dropdown",
                            tint = Color.White
                        )
                    }

                    // Simple overlay menu
                    DropdownMenu(
                        expanded = expandedDropdown,
                        onDismissRequest = { expandedDropdown = false },
                        modifier = Modifier.background(GhostBoxBackground)
                    ) {
                        viewModel.prayTimesMap.keys.forEach { city ->
                            DropdownMenuItem(
                                text = { Text(city, color = Color.White) },
                                onClick = {
                                    viewModel.setIslamicCity(city)
                                    expandedDropdown = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Render Prayer Times Grid
                Card(
                    colors = CardDefaults.cardColors(containerColor = GhostDarkBackground),
                    border = BorderStroke(1.dp, GhostBorderColor),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Prayer Name", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 12.sp)
                            Text("Expected Time", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 12.sp)
                        }

                        HorizontalDivider(color = GhostBorderColor, thickness = 0.6.dp, modifier = Modifier.padding(vertical = 6.dp))

                        currentTimes.forEach { (prayName, prayTime) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(prayName, color = Color.White, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                                Text(prayTime, color = GhostNeonCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Daily Hadith Card
                Text(
                    "🕋 Daily Hadith Reflection",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = GhostTextPurple,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = GhostBoxBackground),
                    border = BorderStroke(1.dp, Color(0xFF384638)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = currentHadith,
                            fontSize = 14.sp,
                            lineHeight = 22.sp,
                            color = Color.LightGray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))
            }

            // General Info Block
            Text(
                "ℹ App Ecosystem",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = GhostTextPurple,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = GhostBoxBackground),
                border = BorderStroke(1.dp, GhostBorderColor),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        "GhostM Client Engine v1.0.2",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "All filters and block lists are stored locally inside the secure client sandbox database. External trackers are blocked in real-time.",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )

                    HorizontalDivider(color = GhostBorderColor, thickness = 0.8.dp, modifier = Modifier.padding(vertical = 12.dp))

                    Text(
                        "Developed By SÎGMÄ",
                        fontWeight = FontWeight.ExtraBold,
                        color = GhostNeonPurple,
                        fontSize = 14.sp,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

/* CUSTOM HIGH-ESTHETIC SPLASH OVERLAY PANEL */
@Composable
fun SplashOverlay() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "👻 GhostM",
                fontSize = 55.sp,
                fontWeight = FontWeight.Bold,
                color = GhostNeonPurple,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Developed By SÎGMÄ",
                color = Color.Gray,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 2.sp
            )
        }
    }
}

/* DANGEROUS ALERT BLOCK CARD BANNER OVERLAY COMPOSE */
@Composable
fun WarningOverlay(viewModel: BrowserViewModel) {
    val queryField by viewModel.blockedWarningQueryOrUrl.collectAsStateWithLifecycle()
    val blockCause by viewModel.blockedWarningCause.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GhostDarkBackground)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = GhostDarkBackground),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(2.dp, GhostAlertRed),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .background(Color(0xFF3A1A1A), shape = CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Block,
                        contentDescription = "Shield Locked Warning",
                        tint = GhostAlertRed,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "⚠ Website Blocked",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = GhostAlertRed,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "By GhostM Secure Engine Protection",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(20.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF261D1F)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "ATTEMPTED NAVIGATION:",
                            color = Color.Gray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = queryField,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "SECURITY CAUSE:",
                            color = Color.Gray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = blockCause,
                            color = GhostAlertRed,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { viewModel.closeWarning() },
                    colors = ButtonDefaults.buttonColors(containerColor = GhostAlertRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Return to Safety", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

/* TAB 4: SECURE BROWSING HISTORY COMPOSABLE */
@Composable
fun HistoryScreen(viewModel: BrowserViewModel) {
    val historyItems by viewModel.historyItems.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var showConfirmDeleteAll by remember { mutableStateOf(false) }

    val filteredHistory = remember(historyItems, searchQuery) {
        if (searchQuery.isBlank()) {
            historyItems
        } else {
            historyItems.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                        it.url.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📜 Browsing History",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = GhostTextPurple
                )

                if (filteredHistory.isNotEmpty() || historyItems.isNotEmpty()) {
                    TextButton(
                        onClick = { showConfirmDeleteAll = true },
                        colors = ButtonDefaults.textButtonColors(contentColor = GhostAlertRed)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Clear All History",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Clear All", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Local Search History Input Bar
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search local history...", fontSize = 14.sp, color = Color.Gray) },
                singleLine = true,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear search",
                                tint = Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = GhostBoxBackground,
                    unfocusedContainerColor = GhostBoxBackground,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            // History List
            if (filteredHistory.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "📜",
                            fontSize = 42.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        Text(
                            text = if (searchQuery.isEmpty()) "No browsing history yet" else "No matches found",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.LightGray,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (searchQuery.isEmpty()) "Links you open inside our secure sandbox will display here." else "Try checking the spelling or use different keywords.",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(filteredHistory, key = { it.id }) { item ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = GhostBoxBackground),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, GhostBorderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.triggerWebSearch(item.url)
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Web Icon Representation / Sphere
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(GhostDarkBackground, shape = CircleShape)
                                        .border(BorderStroke(1.dp, GhostBorderColor), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (item.url.contains("youtube.com")) "▶" else "🌐",
                                        fontSize = 15.sp,
                                        color = if (item.url.contains("youtube.com")) GhostAlertRed else GhostNeonPurple
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                // Text details
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = item.title,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = item.url,
                                        fontSize = 11.sp,
                                        color = Color.LightGray.copy(alpha = 0.7f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = formatCompTime(item.timestamp),
                                        fontSize = 10.sp,
                                        color = Color.Gray,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Spacer(modifier = Modifier.width(6.dp))

                                // Delete single item button
                                IconButton(
                                    onClick = { viewModel.deleteHistoryItem(item.id) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete Item",
                                        tint = Color.Gray.copy(alpha = 0.8f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirmation dialog
    if (showConfirmDeleteAll) {
        AlertDialog(
            onDismissRequest = { showConfirmDeleteAll = false },
            containerColor = Color(0xFF131118),
            title = { Text("🗑 Clear Entire History?", fontWeight = FontWeight.Bold, color = GhostAlertRed) },
            text = {
                Text(
                    text = "This will permanently delete all recorded browsing history in your secure sandbox storage. This action cannot be undone.",
                    color = Color.White,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearHistory()
                        showConfirmDeleteAll = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GhostAlertRed)
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDeleteAll = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        )
    }
}

// Light helper
private fun formatCompTime(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    return when {
        diff < 60_000 -> "Just now"
        diff < 3600_000 -> "${diff / 60_000}m ago"
        diff < 86400_000 -> "${diff / 3600_000}h ago"
        else -> {
            val sdf = java.text.SimpleDateFormat("MMM dd, HH:mm", java.util.Locale.getDefault())
            sdf.format(java.util.Date(timestamp))
        }
    }
}
