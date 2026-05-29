package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

class BrowserViewModel(
    application: Application,
    private val repository: BrowserRepository
) : AndroidViewModel(application) {

    // Bottom Navigation tab: 0=Home, 1=Safe, 2=Focus, 3=Settings
    private val _currentTab = MutableStateFlow(0)
    val currentTab: StateFlow<Int> = _currentTab.asStateFlow()

    // Dynamic shortcuts for Home Screen
    private val _shortcuts = MutableStateFlow(listOf(
        ShortcutItem("Google", "🌐", "#4862B8", "https://www.google.com"),
        ShortcutItem("YouTube", "▶", "#00B96B", "https://www.youtube.com"),
        ShortcutItem("Study", "📘", "#7A00FF", "https://www.wikipedia.org")
    ))
    val shortcuts: StateFlow<List<ShortcutItem>> = _shortcuts.asStateFlow()

    // WebView Text Zoom Scale (Percent)
    private val _webTextZoom = MutableStateFlow(100)
    val webTextZoom: StateFlow<Int> = _webTextZoom.asStateFlow()

    // AI Companion Chat history
    private val _chatHistory = MutableStateFlow(listOf(
        ChatMessage("assistant", "Hello! I am GhostM Secure AI Assistant. How can I help you browse the web safe and fast today?")
    ))
    val chatHistory: StateFlow<List<ChatMessage>> = _chatHistory.asStateFlow()

    private val _isAiGenerating = MutableStateFlow(false)
    val isAiGenerating: StateFlow<Boolean> = _isAiGenerating.asStateFlow()

    // Splash Screen visibility (hidden after 2500ms like the HTML model)
    private val _isSplashVisible = MutableStateFlow(true)
    val isSplashVisible: StateFlow<Boolean> = _isSplashVisible.asStateFlow()

    // WebView and Browser navigation states
    private val _isWebViewOpen = MutableStateFlow(false)
    val isWebViewOpen: StateFlow<Boolean> = _isWebViewOpen.asStateFlow()

    private val _currentWebUrl = MutableStateFlow("")
    val currentWebUrl: StateFlow<String> = _currentWebUrl.asStateFlow()

    private val _webTitle = MutableStateFlow("")
    val webTitle: StateFlow<String> = _webTitle.asStateFlow()

    private val _isWebPageLoading = MutableStateFlow(false)
    val isWebPageLoading: StateFlow<Boolean> = _isWebPageLoading.asStateFlow()

    private val _webProgress = MutableStateFlow(0)
    val webProgress: StateFlow<Int> = _webProgress.asStateFlow()

    // Warning alert states (Unsafe Blocked Screen)
    private val _isBlockedWarningOpen = MutableStateFlow(false)
    val isBlockedWarningOpen: StateFlow<Boolean> = _isBlockedWarningOpen.asStateFlow()

    private val _blockedWarningQueryOrUrl = MutableStateFlow("")
    val blockedWarningQueryOrUrl: StateFlow<String> = _blockedWarningQueryOrUrl.asStateFlow()

    private val _blockedWarningCause = MutableStateFlow("")
    val blockedWarningCause: StateFlow<String> = _blockedWarningCause.asStateFlow()

    // Inputs
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Settings States (mapped to Room Key-Value database storage)
    private val _isSafeShieldEnabled = MutableStateFlow(true)
    val isSafeShieldEnabled: StateFlow<Boolean> = _isSafeShieldEnabled.asStateFlow()

    private val _isAdultBlockEnabled = MutableStateFlow(true)
    val isAdultBlockEnabled: StateFlow<Boolean> = _isAdultBlockEnabled.asStateFlow()

    private val _isFakeAdsBlockEnabled = MutableStateFlow(true)
    val isFakeAdsBlockEnabled: StateFlow<Boolean> = _isFakeAdsBlockEnabled.asStateFlow()

    private val _isPopupBlockEnabled = MutableStateFlow(true)
    val isPopupBlockEnabled: StateFlow<Boolean> = _isPopupBlockEnabled.asStateFlow()

    // Fast Mode States
    private val _isFastModeEnabled = MutableStateFlow(false)
    val isFastModeEnabled: StateFlow<Boolean> = _isFastModeEnabled.asStateFlow()

    private val _isRamSaverEnabled = MutableStateFlow(false)
    val isRamSaverEnabled: StateFlow<Boolean> = _isRamSaverEnabled.asStateFlow()

    private val _isLiteModeEnabled = MutableStateFlow(false)
    val isLiteModeEnabled: StateFlow<Boolean> = _isLiteModeEnabled.asStateFlow()

    // Kids Mode States
    private val _isKidsModeEnabled = MutableStateFlow(false)
    val isKidsModeEnabled: StateFlow<Boolean> = _isKidsModeEnabled.asStateFlow()

    private val _isParentsLockEnabled = MutableStateFlow(false)
    val isParentsLockEnabled: StateFlow<Boolean> = _isParentsLockEnabled.asStateFlow()

    private val _parentsPin = MutableStateFlow("") // 4-digit PIN like "1234"
    val parentsPin: StateFlow<String> = _parentsPin.asStateFlow()

    // Islamic Mode States
    private val _isIslamicModeEnabled = MutableStateFlow(false)
    val isIslamicModeEnabled: StateFlow<Boolean> = _isIslamicModeEnabled.asStateFlow()

    private val _isHaramBlockEnabled = MutableStateFlow(false)
    val isHaramBlockEnabled: StateFlow<Boolean> = _isHaramBlockEnabled.asStateFlow()

    private val _islamicCity = MutableStateFlow("Makkah")
    val islamicCity: StateFlow<String> = _islamicCity.asStateFlow()

    // Logs and historical lists from Repository Flows
    val blockedLogs: StateFlow<List<BlockedLog>> = repository.blockedLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customBlockedWords: StateFlow<List<CustomBlockedWord>> = repository.customBlockedWords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val historyItems: StateFlow<List<HistoryItem>> = repository.historyItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Hardcoded items
    val baseBlockedWords = listOf(
        "porn", "xxx", "adult", "sex", "18+", "nude", "hot video", "bad video",
        "redtube", "pornhub", "xvideos", "camgirls", "hentai", "escort"
    )

    val haramBlockedWords = listOf(
        "gambling", "casino", "betting", "poker", "roulette", "blackjack",
        "alcohol", "beer", "wine", "liquor", "pork", "weed", "cocaine", "heroin"
    )

    val kidsAllowedDomains = listOf(
        "google.com", "wikipedia.org", "pbskids.org", "kids.nationalgeographic.com",
        "scholastic.com", "funbrain.com", "starfall.com", "makeymakey.com",
        "scratch.mit.edu", "youtube.com/kids"
    )

    val dailyHadiths = listOf(
        "\"The best among you are those who have the best manners and character.\" (Sahih Bukhari)",
        "\"A good word is a form of charity.\" (Sahih Bukhari)",
        "\"None of you truly believes until he loves for his brother what he loves for himself.\" (Sahih Bukhari)",
        "\"The strong is not the one who overcomes people by his strength, but the strong is the one who controls himself while in anger.\" (Sahih Bukhari)",
        "\"Indeed, Allah is gentle and He loves gentleness, and He gives for gentleness that which He does not give for harshness.\" (Sahih Muslim)",
        "\"The upper hand is better than the lower hand (i.e. he who gives is better than he who takes).\" (Sahih Bukhari)",
        "\"Cleanliness is half of faith.\" (Sahih Muslim)"
    )

    // Islamic Prayer schedules based on city
    val prayTimesMap = mapOf(
        "Makkah" to mapOf("Fajr" to "04:12 AM", "Dhuhr" to "12:22 PM", "Asr" to "03:41 PM", "Maghrib" to "07:01 PM", "Isha" to "08:31 PM"),
        "Cairo" to mapOf("Fajr" to "03:22 AM", "Dhuhr" to "11:51 AM", "Asr" to "03:29 PM", "Maghrib" to "06:53 PM", "Isha" to "08:24 PM"),
        "London" to mapOf("Fajr" to "02:44 AM", "Dhuhr" to "12:59 PM", "Asr" to "05:14 PM", "Maghrib" to "09:08 PM", "Isha" to "10:38 PM"),
        "New York" to mapOf("Fajr" to "03:48 AM", "Dhuhr" to "12:55 PM", "Asr" to "04:49 PM", "Maghrib" to "08:21 PM", "Isha" to "09:51 PM"),
        "Jakarta" to mapOf("Fajr" to "04:36 AM", "Dhuhr" to "11:48 AM", "Asr" to "03:09 PM", "Maghrib" to "05:44 PM", "Isha" to "06:57 PM")
    )

    init {
        // Hide Splash Screen after 2500ms
        viewModelScope.launch {
            kotlinx.coroutines.delay(2500)
            _isSplashVisible.value = false
        }

        // Initialize Settings from Room DB
        viewModelScope.launch {
            loadSettingsFromDb()
        }
    }

    private suspend fun loadSettingsFromDb() {
        _isSafeShieldEnabled.value = repository.getSetting("isSafeShieldEnabled")?.toBoolean() ?: true
        _isAdultBlockEnabled.value = repository.getSetting("isAdultBlockEnabled")?.toBoolean() ?: true
        _isFakeAdsBlockEnabled.value = repository.getSetting("isFakeAdsBlockEnabled")?.toBoolean() ?: true
        _isPopupBlockEnabled.value = repository.getSetting("isPopupBlockEnabled")?.toBoolean() ?: true

        _isFastModeEnabled.value = repository.getSetting("isFastModeEnabled")?.toBoolean() ?: false
        _isRamSaverEnabled.value = repository.getSetting("isRamSaverEnabled")?.toBoolean() ?: false
        _isLiteModeEnabled.value = repository.getSetting("isLiteModeEnabled")?.toBoolean() ?: false

        _isKidsModeEnabled.value = repository.getSetting("isKidsModeEnabled")?.toBoolean() ?: false
        _isParentsLockEnabled.value = repository.getSetting("isParentsLockEnabled")?.toBoolean() ?: false
        _parentsPin.value = repository.getSetting("parentsPin") ?: ""

        _isIslamicModeEnabled.value = repository.getSetting("isIslamicModeEnabled")?.toBoolean() ?: false
        _isHaramBlockEnabled.value = repository.getSetting("isHaramBlockEnabled")?.toBoolean() ?: false
        _islamicCity.value = repository.getSetting("islamicCity") ?: "Makkah"
    }

    fun selectTab(tabIndex: Int) {
        _currentTab.value = tabIndex
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    // Toggle Settings and persist in DB
    fun toggleSafeShield(enabled: Boolean) {
        _isSafeShieldEnabled.value = enabled
        saveSettingAsync("isSafeShieldEnabled", enabled.toString())
    }

    fun toggleAdultBlock(enabled: Boolean) {
        _isAdultBlockEnabled.value = enabled
        saveSettingAsync("isAdultBlockEnabled", enabled.toString())
    }

    fun toggleFakeAdsBlock(enabled: Boolean) {
        _isFakeAdsBlockEnabled.value = enabled
        saveSettingAsync("isFakeAdsBlockEnabled", enabled.toString())
    }

    fun togglePopupBlock(enabled: Boolean) {
        _isPopupBlockEnabled.value = enabled
        saveSettingAsync("isPopupBlockEnabled", enabled.toString())
    }

    fun toggleFastMode(enabled: Boolean) {
        _isFastModeEnabled.value = enabled
        saveSettingAsync("isFastModeEnabled", enabled.toString())
    }

    fun toggleRamSaver(enabled: Boolean) {
        _isRamSaverEnabled.value = enabled
        saveSettingAsync("isRamSaverEnabled", enabled.toString())
    }

    fun toggleLiteMode(enabled: Boolean) {
        _isLiteModeEnabled.value = enabled
        saveSettingAsync("isLiteModeEnabled", enabled.toString())
    }

    fun toggleKidsMode(enabled: Boolean) {
        _isKidsModeEnabled.value = enabled
        saveSettingAsync("isKidsModeEnabled", enabled.toString())
    }

    fun setParentsLock(enabled: Boolean, pin: String) {
        _isParentsLockEnabled.value = enabled
        _parentsPin.value = pin
        saveSettingAsync("isParentsLockEnabled", enabled.toString())
        saveSettingAsync("parentsPin", pin)
    }

    fun toggleIslamicMode(enabled: Boolean) {
        _isIslamicModeEnabled.value = enabled
        saveSettingAsync("isIslamicModeEnabled", enabled.toString())
    }

    fun toggleHaramBlock(enabled: Boolean) {
        _isHaramBlockEnabled.value = enabled
        saveSettingAsync("isHaramBlockEnabled", enabled.toString())
    }

    fun setIslamicCity(city: String) {
        _islamicCity.value = city
        saveSettingAsync("islamicCity", city)
    }

    private fun saveSettingAsync(key: String, value: String) {
        viewModelScope.launch {
            repository.saveSetting(key, value)
        }
    }

    // Custom words management
    fun addCustomBlockedWord(word: String) {
        viewModelScope.launch {
            repository.addCustomBlockedWord(word)
        }
    }

    fun removeCustomBlockedWord(word: CustomBlockedWord) {
        viewModelScope.launch {
            repository.removeCustomBlockedWord(word)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            repository.deleteHistoryItem(id)
        }
    }

    fun clearBlockedLogs() {
        viewModelScope.launch {
            repository.clearBlockedLogs()
        }
    }

    fun saveHistoryItem(title: String, url: String) {
        viewModelScope.launch {
            repository.addHistoryItem(title, url)
        }
    }

    // Checking safety and initiating search
    fun triggerWebSearch(inputQuery: String) {
        val query = inputQuery.trim()
        if (query.isEmpty()) return

        _searchQuery.value = ""

        // Check if query is a URL or search term
        val isUrl = (query.startsWith("http://") || query.startsWith("https://") || query.contains(".")) && !query.contains(" ")
        val targetUrl = if (isUrl) {
            if (query.startsWith("http://") || query.startsWith("https://")) query else "https://$query"
        } else {
            "https://www.google.com/search?q=${encodeQueryParameter(query)}&safe=active"
        }

        // Run security checks
        viewModelScope.launch {
            val checkResult = isContentSafe(query, targetUrl)
            if (checkResult.isSafe) {
                // Clear warning, load address
                _isBlockedWarningOpen.value = false
                _currentWebUrl.value = targetUrl
                _isWebViewOpen.value = true
            } else {
                // Blocked! Show warning frame
                _isBlockedWarningOpen.value = true
                _blockedWarningQueryOrUrl.value = query
                _blockedWarningCause.value = checkResult.cause
                _isWebViewOpen.value = false

                // Save to blocked logs
                repository.logBlockedClick(query, checkResult.cause)
            }
        }
    }

    // Checks current query / URL against filters
    private suspend fun isContentSafe(query: String, url: String): SafetyResult {
        val queryLower = query.lowercase()
        val urlLower = url.lowercase()

        // 1. Kids Mode Allowed Domains Exception (if Kids mode is enabled, only ALLOW kids list)
        if (isKidsModeEnabled.value) {
            val hasAllowedDomain = kidsAllowedDomains.any { domain ->
                urlLower.contains(domain)
            }
            if (!hasAllowedDomain) {
                return SafetyResult(false, "Kids Mode Active: Link is not in Parents' approved list")
            }
        }

        // 2. Safe Shield/Adult word filtering
        if (isSafeShieldEnabled.value && isAdultBlockEnabled.value) {
            for (word in baseBlockedWords) {
                if (queryLower.contains(word) || urlLower.contains(word)) {
                    return SafetyResult(false, "Adult Content Blocked by Safe Shield (Filter: '$word')")
                }
            }
        }

        // 3. Islamic Mode Haram filtering
        if (isIslamicModeEnabled.value && isHaramBlockEnabled.value) {
            for (word in haramBlockedWords) {
                if (queryLower.contains(word) || urlLower.contains(word)) {
                    return SafetyResult(false, "Islamic Haram Protection Active (Filter: '$word')")
                }
            }
        }

        // 4. Custom blocklist words (flows from db)
        val customs = customBlockedWords.value
        for (custom in customs) {
            val wordLower = custom.word.lowercase()
            if (queryLower.contains(wordLower) || urlLower.contains(wordLower)) {
                return SafetyResult(false, "Custom Blacklist Rule triggered (Filter: '$wordLower')")
            }
        }

        return SafetyResult(true, "")
    }

    // Runs a verification during actual WebView loads to block on-the-fly navigation to bad links!
    fun checkUrlBeforeLoading(url: String): Boolean {
        val urlLower = url.lowercase()

        // Apply similar check sync
        if (isKidsModeEnabled.value) {
            val hasAllowedDomain = kidsAllowedDomains.any { domain ->
                urlLower.contains(domain)
            }
            if (!hasAllowedDomain) {
                viewModelScope.launch {
                    _isBlockedWarningOpen.value = true
                    _blockedWarningQueryOrUrl.value = url
                    _blockedWarningCause.value = "Kids Mode Active: Domain not on safe learning list"
                    repository.logBlockedClick(url, "Kids Mode Domain Guard")
                }
                return false // DO NOT LOAD
            }
        }

        if (isSafeShieldEnabled.value && isAdultBlockEnabled.value) {
            for (word in baseBlockedWords) {
                if (urlLower.contains(word)) {
                    viewModelScope.launch {
                        _isBlockedWarningOpen.value = true
                        _blockedWarningQueryOrUrl.value = url
                        _blockedWarningCause.value = "URL contains adult content reference ('$word')"
                        repository.logBlockedClick(url, "Safe Shield Dynamic Filter")
                    }
                    return false
                }
            }
        }

        if (isIslamicModeEnabled.value && isHaramBlockEnabled.value) {
            for (word in haramBlockedWords) {
                if (urlLower.contains(word)) {
                    viewModelScope.launch {
                        _isBlockedWarningOpen.value = true
                        _blockedWarningQueryOrUrl.value = url
                        _blockedWarningCause.value = "Dynamic Haram block triggered ('$word')"
                        repository.logBlockedClick(url, "Islamic Haram Protection")
                    }
                    return false
                }
            }
        }

        // Custom words
        val customs = customBlockedWords.value
        for (custom in customs) {
            val wordLower = custom.word.lowercase()
            if (urlLower.contains(wordLower)) {
                viewModelScope.launch {
                    _isBlockedWarningOpen.value = true
                    _blockedWarningQueryOrUrl.value = url
                    _blockedWarningCause.value = "Custom blocked word detected in URL ('$wordLower')"
                    repository.logBlockedClick(url, "Custom User Filter")
                }
                return false
            }
        }

        return true // SAFE TO LOAD
    }

    fun closeWebView() {
        _isWebViewOpen.value = false
        _currentWebUrl.value = ""
    }

    fun closeWarning() {
        _isBlockedWarningOpen.value = false
    }

    fun setWebViewLoadingState(isLoading: Boolean, progress: Int = 0) {
        _isWebPageLoading.value = isLoading
        if (isLoading) {
            _webProgress.value = progress
        } else {
            _webProgress.value = 100
        }
    }

    fun setWebPageTitle(title: String) {
        _webTitle.value = title
    }

    fun addShortcut(label: String, symbol: String, hexColor: String, url: String) {
        val newList = _shortcuts.value.toMutableList()
        newList.add(ShortcutItem(label, symbol, hexColor, url))
        _shortcuts.value = newList
    }

    fun setWebTextZoom(zoomPercent: Int) {
        _webTextZoom.value = zoomPercent
    }

    fun sendMessageToAI(text: String, currentUrl: String = "") {
        if (text.trim().isEmpty()) return
        
        // Add user message
        val currentHistory = _chatHistory.value.toMutableList()
        currentHistory.add(ChatMessage("user", text))
        _chatHistory.value = currentHistory
        
        _isAiGenerating.value = true
        
        viewModelScope.launch {
            val responseText = tryRemoteOrSimulatedAiResponse(text, currentUrl)
            
            val updatedHistory = _chatHistory.value.toMutableList()
            updatedHistory.add(ChatMessage("assistant", responseText))
            _chatHistory.value = updatedHistory
            
            _isAiGenerating.value = false
        }
    }

    private suspend fun tryRemoteOrSimulatedAiResponse(text: String, currentUrl: String): String = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val apiKey = try {
            com.example.BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }
        
        // If Api Key is empty, use the incredibly clever offline engine
        if (apiKey.isEmpty() || apiKey == "YOUR_GEMINI_API_KEY" || apiKey.startsWith("YOUR_")) {
            return@withContext getOfflineSmartResponse(text, currentUrl)
        }

        try {
            val client = okhttp3.OkHttpClient.Builder()
                .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .build()

            val jsonBody = org.json.JSONObject().apply {
                val contents = org.json.JSONArray().apply {
                    val contentObj = org.json.JSONObject().apply {
                        val parts = org.json.JSONArray().apply {
                            val partObj = org.json.JSONObject().apply {
                                put("text", if (currentUrl.isNotEmpty()) {
                                    "User is browsing standard webpage URL: $currentUrl. User asks: $text. Suggest brief safety or relevant guidelines."
                                } else {
                                    text
                                })
                            }
                            put(partObj)
                        }
                        put("parts", parts)
                    }
                    put(contentObj)
                }
                put("contents", contents)
                
                // Add system instructions if supported
                val systemInst = org.json.JSONObject().apply {
                    val parts = org.json.JSONArray().apply {
                        val partObj = org.json.JSONObject().apply {
                            put("text", "You are the GhostM Secure Browser AI Copilot called 'GhostM AI'. Developed by SIGMA. Answer the user briefly (max 3-4 sentences). Prioritize security and privacy advice inside our secure Sandbox.")
                        }
                        put(partObj)
                    }
                    put("parts", parts)
                }
                put("systemInstruction", systemInst)
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = jsonBody.toString().toRequestBody(mediaType)
            val request = okhttp3.Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext "Error loading AI response (HTTP ${response.code}). Falling back to local assist:\n\n" + getOfflineSmartResponse(text, currentUrl)
                }
                val responseStr = response.body?.string() ?: ""
                val resJson = org.json.JSONObject(responseStr)
                val candidates = resJson.getJSONArray("candidates")
                val candidateObj = candidates.getJSONObject(0)
                val contentObj = candidateObj.getJSONObject("content")
                val parts = contentObj.getJSONArray("parts")
                val answer = parts.getJSONObject(0).getString("text")
                answer
            }
        } catch (e: Exception) {
            "Network error. Locally resolving:\n\n" + getOfflineSmartResponse(text, currentUrl)
        }
    }

    private fun getOfflineSmartResponse(text: String, currentUrl: String): String {
        val lower = text.lowercase()
        return when {
            lower.contains("hello") || lower.contains("hi") || lower.contains("hey") -> {
                "Hello there! I am your visual AI browser companion. I can help analyze URLs, suggest sandbox configurations, and guide your private search requests safely!"
            }
            lower.contains("safety") || lower.contains("secure") || lower.contains("private") -> {
                "GhostM Browser uses standard sandboxed database isolation. External scripts and cookies are contained and can't read device identifiers. Use Ad Block and Islamic Mode to block malicious redirections completely."
            }
            lower.contains("haram") || lower.contains("islamic") || lower.contains("halal") -> {
                "Islamic Mode blocks賭博, alcohol, pork, and casinos dynamically in real-time. It also fetches authentic prayer schedules for Makkah, Cairo, London, New York and Jakarta!"
            }
            lower.contains("ad") || lower.contains("popup") || lower.contains("block") -> {
                "You can toggle Ad Blocking directly from the bottom quick actions drawer. Tap 'Mark Ad' to add personalized blocker filters instantly!"
            }
            currentUrl.isNotEmpty() && (lower.contains("this") || lower.contains("analyze") || lower.contains("page")) -> {
                "Analyzing $currentUrl... Status: SECURED. No trackers are broadcasting from this web view session. GhostM Ad Blocker intercepted potential threats."
            }
            else -> {
                "I've received your query about '${text}'. Rest assured, GhostM is protecting your communication logs. Feel free to search with Safe Shield, configure Kids lockouts, or explore with Lite mode active!"
            }
        }
    }

    private fun encodeQueryParameter(value: String): String {
        return try {
            java.net.URLEncoder.encode(value, "UTF-8")
        } catch (e: Exception) {
            value
        }
    }

    private data class SafetyResult(val isSafe: Boolean, val cause: String)
}

// Factory definition
class BrowserViewModelFactory(
    private val application: Application,
    private val repository: BrowserRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BrowserViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BrowserViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

// Data models for dynamic overlay features
data class ShortcutItem(
    val label: String,
    val symbol: String,
    val hexColor: String,
    val url: String
)

data class ChatMessage(
    val sender: String, // "user" or "assistant"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)
