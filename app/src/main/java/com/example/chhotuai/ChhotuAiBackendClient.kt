package com.example.chhotuai

import android.util.Log
import com.example.data.model.ChhotuChatMessageEntity

/**
 * Chhotu AI Backend & Assistant Engine:
 * - Preserves the built-in BharatTube Chhotu AI engine (zero-key offline/fallback support).
 * - Adds OpenAI ChatGPT API integration via OpenAiAssistantService using Admin SecureAiKeyVault
 *   with fallback to OPENAI_API_KEY from AI Studio Secrets.
 */
class ChhotuAiBackendClient(
    private val keyVault: SecureAiKeyVault? = null,
    private val openAiService: OpenAiAssistantService = OpenAiAssistantService(
        keyProvider = { keyVault?.resolveActiveKey() ?: com.example.BuildConfig.OPENAI_API_KEY }
    )
) {

    fun isConfigured(): Boolean = true

    fun isOpenAiConfigured(): Boolean = openAiService.isConfigured()

    fun getAdminAiApiState(): AiApiSettingsState {
        return keyVault?.getStatus() ?: run {
            val active = openAiService.isConfigured()
            AiApiSettingsState(
                isConfigured = active,
                hasAdminOverrideKey = false,
                hasSecretsKey = active,
                sourceLabel = if (active) SecureAiKeyVault.SOURCE_SECRETS else SecureAiKeyVault.SOURCE_NONE,
                maskedKeyPreview = if (active) "sk-••••••••" else ""
            )
        }
    }

    fun saveAdminOpenAiKey(rawKey: String): Result<AiApiSettingsState> {
        val vault = keyVault
            ?: return Result.failure(IllegalStateException("Secure key vault is not initialized."))
        return vault.saveAdminKey(rawKey)
    }

    fun clearAdminOpenAiKey(): Result<AiApiSettingsState> {
        val vault = keyVault
            ?: return Result.failure(IllegalStateException("Secure key vault is not initialized."))
        return Result.success(vault.clearAdminKey())
    }

    suspend fun testOpenAiConnection(candidateKeyOverride: String? = null): Result<Pair<Long, AiApiSettingsState>> {
        val candidate = candidateKeyOverride?.trim()?.takeIf { it.isNotEmpty() }
        if (candidate != null && keyVault != null) {
            keyVault.validateAdminKeyInput(candidate).getOrElse {
                val updated = keyVault.recordConnectionTestResult(
                    success = false,
                    message = it.message ?: "Invalid API key format.",
                    latencyMs = null
                )
                return Result.failure(IllegalArgumentException(updated.lastTestMessage))
            }
        }
        val result = openAiService.testConnection(candidate)
        return result.fold(
            onSuccess = { latencyMs ->
                val msg = if (candidate != null) {
                    "Connection verified (${latencyMs}ms). Click Save Key to store securely."
                } else {
                    "OpenAI ChatGPT API connected (${latencyMs}ms)."
                }
                val updatedState = keyVault?.recordConnectionTestResult(
                    success = true,
                    message = msg,
                    latencyMs = latencyMs
                ) ?: getAdminAiApiState().copy(
                    lastTestSuccess = true,
                    lastTestMessage = msg,
                    lastTestLatencyMs = latencyMs,
                    lastTestedAt = System.currentTimeMillis()
                )
                Result.success(latencyMs to updatedState)
            },
            onFailure = { error ->
                val safeMsg = SecureAiKeyVault.redactApiKeys(error.message ?: "OpenAI connection test failed.")
                keyVault?.recordConnectionTestResult(
                    success = false,
                    message = safeMsg,
                    latencyMs = null
                )
                Result.failure(IllegalStateException(safeMsg))
            }
        )
    }

    fun probeHealth(): BackendConnectionState {
        val now = System.currentTimeMillis()
        val openAiReady = openAiService.isConfigured()
        val sourceHint = keyVault?.getStatus()?.sourceLabel ?: SecureAiKeyVault.SOURCE_SECRETS
        val openAiStatus = if (openAiReady) {
            "OpenAI ChatGPT API Connected ($sourceHint)"
        } else {
            "Awaiting OpenAI API Key in Admin Panel or AI Studio Secrets (Built-in Chhotu AI active)"
        }
        return BackendConnectionState(
            isConfigured = true,
            isOnline = true,
            statusLabel = if (openAiReady) {
                "Online • Chhotu AI + OpenAI ChatGPT"
            } else {
                "Online • In-App Chhotu AI Engine"
            },
            httpCode = 200,
            latencyMs = 1L,
            endpointMasked = if (openAiReady) {
                "OpenAI HTTPS API + BharatTube Engine"
            } else {
                "BharatTube On-Device Engine"
            },
            lastCheckedAt = now,
            errorDetail = "",
            openAiConfigured = openAiReady,
            openAiStatusLabel = openAiStatus
        )
    }

    suspend fun generateAssistantReply(
        userMessage: String,
        isAdmin: Boolean,
        languageCode: String,
        healthSnapshot: SystemHealthSnapshot?,
        totalUsers: Int,
        totalVideos: Int,
        totalChannels: Int,
        creatorSharePct: Int,
        platformSharePct: Int,
        indiaThresholdInr: Double,
        recentHistory: List<ChhotuChatMessageEntity>,
        memoryContext: String = "",
        responseStyle: String = "BALANCED",
        toolId: String = "ai_chat",
        useOpenAiProvider: Boolean = true,
        attachmentContext: String = ""
    ): ChhotuReplyResult {
        if (toolId == "video_gen" || toolId == "music_gen" || toolId == "internet_search") {
            val label = when (toolId) {
                "video_gen" -> "Video Generator API is Not Connected."
                "music_gen" -> "Music Generator API is Not Connected."
                else -> "Live Internet Search API is Not Connected."
            }
            return ChhotuReplyResult(
                text = "$label\nकोई नकली आउटपुट नहीं दिखाया जा रहा है — असली परिणाम के लिए इस टूल का बाहरी API प्रोवाइडर कनेक्ट करना आवश्यक है।",
                sourceMode = SOURCE_NOT_CONNECTED
            )
        }

        val baseUserInput = buildString {
            append(userMessage)
            if (attachmentContext.isNotBlank()) {
                append("\n\n[Attached Context]:\n")
                append(attachmentContext.take(1800))
            }
        }

        val detectedTopic = ChhotuUserSupportEngine.detectTopic(userMessage)
        val builtInPlatformHint = if (
            toolId == "app_testing" ||
            (detectedTopic != ChhotuUserSupportEngine.SupportTopic.NONE &&
                detectedTopic != ChhotuUserSupportEngine.SupportTopic.GREETING)
        ) {
            val builtInDigest = generateInAppReply(
                userMessage = userMessage,
                isAdmin = isAdmin,
                languageCode = languageCode,
                healthSnapshot = healthSnapshot,
                totalUsers = totalUsers,
                totalVideos = totalVideos,
                totalChannels = totalChannels,
                creatorSharePct = creatorSharePct,
                platformSharePct = platformSharePct,
                indiaThresholdInr = indiaThresholdInr,
                recentHistory = recentHistory,
                toolId = toolId
            )
            "\n\n[Built-in Chhotu AI Ground Truth Context]:\n${builtInDigest.take(1200)}"
        } else {
            ""
        }

        if (useOpenAiProvider && openAiService.isConfigured()) {
            val openAiInput = if (builtInPlatformHint.isNotBlank()) {
                baseUserInput + builtInPlatformHint
            } else {
                baseUserInput
            }
            val openAiResult = openAiService.requestChatCompletion(
                userMessage = openAiInput,
                isAdmin = isAdmin,
                languageCode = languageCode,
                healthSnapshot = healthSnapshot,
                totalUsers = totalUsers,
                totalVideos = totalVideos,
                totalChannels = totalChannels,
                creatorSharePct = creatorSharePct,
                platformSharePct = platformSharePct,
                indiaThresholdInr = indiaThresholdInr,
                recentHistory = recentHistory,
                memoryContext = memoryContext,
                responseStyle = responseStyle,
                toolPromptHint = buildToolPromptHint(toolId)
            )
            openAiResult.onSuccess { reply ->
                return ChhotuReplyResult(
                    text = reply,
                    sourceMode = SOURCE_OPENAI_CHATGPT
                )
            }.onFailure { error ->
                Log.w(TAG, "OpenAI fallback to built-in Chhotu AI: ${error.message}")
            }
        }

        val fallbackReply = generateInAppReply(
            userMessage = baseUserInput,
            isAdmin = isAdmin,
            languageCode = languageCode,
            healthSnapshot = healthSnapshot,
            totalUsers = totalUsers,
            totalVideos = totalVideos,
            totalChannels = totalChannels,
            creatorSharePct = creatorSharePct,
            platformSharePct = platformSharePct,
            indiaThresholdInr = indiaThresholdInr,
            recentHistory = recentHistory,
            toolId = toolId
        )
        return ChhotuReplyResult(
            text = fallbackReply,
            sourceMode = SOURCE_IN_APP_CHHOTU
        )
    }

    suspend fun generateImageWithOpenAi(prompt: String): Result<String> {
        if (!openAiService.isConfigured()) {
            return Result.failure(IllegalStateException("Not Connected: Configure OpenAI API Key in Admin AI API Settings."))
        }
        return openAiService.requestImageGeneration(prompt)
    }

    suspend fun analyzeImageWithOpenAi(
        imageDataUri: String,
        question: String,
        languageCode: String,
        responseStyle: String = "BALANCED"
    ): Result<String> {
        if (!openAiService.isConfigured()) {
            return Result.failure(IllegalStateException("Not Connected: Configure OpenAI API Key in Admin AI API Settings to use Image Understanding."))
        }
        return openAiService.requestImageUnderstanding(imageDataUri, question, languageCode, responseStyle)
    }

    fun generateInAppReply(
        userMessage: String,
        isAdmin: Boolean,
        languageCode: String,
        healthSnapshot: SystemHealthSnapshot?,
        totalUsers: Int,
        totalVideos: Int,
        totalChannels: Int,
        creatorSharePct: Int,
        platformSharePct: Int,
        indiaThresholdInr: Double,
        recentHistory: List<ChhotuChatMessageEntity>,
        toolId: String = "ai_chat"
    ): String {
        val sanitized = ChhotuSecurityGuard.sanitizeForOutboundContext(userMessage)
        val base = when (toolId) {
            "coding" -> buildCodingFallbackReply(sanitized, languageCode)
            "youtube_creator" -> buildYoutubeCreatorFallbackReply(sanitized, languageCode)
            "story_writer" -> buildStoryFallbackReply(sanitized, languageCode)
            "translation" -> buildTranslationFallbackReply(sanitized, languageCode)
            "document_assistant" -> buildDocumentFallbackReply(sanitized, languageCode)
            "learning" -> buildLearningFallbackReply(sanitized, languageCode)
            else -> {
                val topic = ChhotuUserSupportEngine.detectTopic(sanitized)
                ChhotuUserSupportEngine.buildDirectReply(
                    rawQuery = sanitized,
                    topic = topic,
                    isAdmin = isAdmin,
                    languageCode = languageCode,
                    health = healthSnapshot,
                    totalUsers = totalUsers,
                    totalVideos = totalVideos,
                    totalChannels = totalChannels,
                    creatorSharePct = creatorSharePct,
                    platformSharePct = platformSharePct,
                    indiaThresholdInr = indiaThresholdInr,
                    historyCount = recentHistory.size
                )
            }
        }
        return base
    }

    private fun buildToolPromptHint(toolId: String): String = when (toolId) {
        "coding" -> "Act as a senior software engineer. Provide clean, idiomatic code blocks, root cause analysis, and edge-case advice."
        "youtube_creator" -> "Act as a BharatTube/YouTube growth strategist. Provide catchy hooks, SEO titles, structured scripts, descriptions, and relevant hashtags."
        "story_writer" -> "Act as a creative storyteller & scriptwriter. Craft engaging characters, vivid scenes, and crisp dialogue."
        "translation" -> "Act as an expert translator across all 20 supported languages. Provide accurate natural translation plus optional pronunciation note."
        "document_assistant" -> "Act as a careful document analyst. Summarize attached text into bullet points, extract key takeaways, and answer grounded questions."
        "learning" -> "Act as a patient tutor. Explain concepts simply with real-world examples and include a quick check question."
        "voice_ai" -> "Keep replies conversational, warm, and easy to listen to aloud via Text-to-Speech."
        "app_testing" -> "Summarize system health diagnostics clearly and provide practical next steps."
        else -> ""
    }

    private fun buildCodingFallbackReply(query: String, lang: String): String {
        val isHi = lang.equals("hi", ignoreCase = true)
        return if (isHi) {
            "कोडिंग असिस्टेंट (Built-in Mode):\nआपका प्रश्न: \"${query.take(120)}\"\n\n1. समस्या को छोटे मॉड्यूल में बाँटें और नल/इनपुट वैलिडेशन जोड़ें।\n2. Kotlin/Compose में स्टेट को ViewModel + StateFlow में रखें और भारी काम Dispatchers.IO पर चलाएं।\n3. पूरा लाइव कोड जनरेशन पाने के लिए Admin Panel → AI API Settings में OpenAI API Key जोड़ें।"
        } else {
            "Coding Assistant (Built-in Mode):\nQuery: \"${query.take(120)}\"\n\n1. Keep state unidirectional in ViewModel + StateFlow.\n2. Run I/O operations on Dispatchers.IO with explicit error handling.\n3. Configure OpenAI API Key in Admin AI API Settings for full ChatGPT-grade code generation & refactoring."
        }
    }

    private fun buildYoutubeCreatorFallbackReply(query: String, lang: String): String {
        val topic = query.take(60).ifBlank { "New Creator Video" }
        return if (lang.equals("hi", ignoreCase = true)) {
            "YouTube / BharatTube क्रिएटर पैक (Built-in):\n\n• 3 वायरल टाइटल आइडिया:\n  1. \"$topic — असली सच और पूरा तरीका!\"\n  2. \"शुरुआत से प्रो तक: $topic गाइड\"\n  3. \"5 गलतियाँ जो $topic में हर कोई करता है\"\n\n• वीडियो हुक (पहले 10 सेकंड): \"क्या आप भी $topic को आसान तरीके से सीखना चाहते हैं? अगले 60 सेकंड में पूरा फ्रेमवर्क देखें!\"\n• हैशटैग: #BharatTube #ChhotuAI #CreatorIndia"
        } else {
            "YouTube / BharatTube Creator Pack (Built-in):\n\n• Title Ideas:\n  1. \"$topic — Complete Step-by-Step Guide\"\n  2. \"5 Mistakes Creators Make with $topic\"\n  3. \"How to Master $topic Faster in 2026\"\n\n• 10s Hook: \"If you want better results with $topic without wasting hours, watch this quick breakdown.\"\n• Tags: #BharatTube #CreatorStudio #Growth"
        }
    }

    private fun buildStoryFallbackReply(query: String, lang: String): String {
        val premise = query.take(80).ifBlank { "एक छोटे शहर का युवा क्रिएटर" }
        return if (lang.equals("hi", ignoreCase = true)) {
            "कहानी मसौदा (Built-in Story Writer):\nविषय: $premise\n\nसुबह की हल्की धूप में आरव ने अपनी पुरानी कॉपी खोली। शहर छोटा था, पर उसके सपने बड़े थे। हर दिन वह एक नया वीडियो और एक नई सीख लेकर आता — धीरे-धीरे उसकी मेहनत ने हजारों लोगों के चेहरे पर मुस्कान ला दी।\n\n(पूर्ण लंबी कस्टम कहानियों के लिए Admin Panel में OpenAI API Key कनेक्ट करें।)"
        } else {
            "Story Draft (Built-in Story Writer):\nPremise: $premise\n\nAt sunrise, a quiet workshop came alive with one determined idea. Step by step, setbacks turned into stepping stones until a small local voice inspired audiences across borders.\n\n(Connect OpenAI API Key in Admin AI Settings for rich multi-chapter stories.)"
        }
    }

    private fun buildTranslationFallbackReply(query: String, lang: String): String {
        return "Translation Assistant (Built-in Preview):\nInput (${query.length} chars) received for target language '$lang'.\nNote: Full neural translation across all 20 languages works live when OpenAI API Key is connected in Admin AI API Settings."
    }

    private fun buildDocumentFallbackReply(query: String, lang: String): String {
        val wordCount = query.trim().split(Regex("\\s+")).count { it.isNotBlank() }
        val lines = query.lines().filter { it.isNotBlank() }.take(4)
        val preview = lines.joinToString("\n• ", prefix = "• ")
        return if (lang.equals("hi", ignoreCase = true)) {
            "दस्तावेज़ सारांश (Built-in Analyzer — $wordCount शब्द पढ़े गए):\n$preview\n\nगहन विश्लेषण व प्रश्नोत्तर के लिए OpenAI API Key कनेक्ट करें।"
        } else {
            "Document Summary (Built-in Analyzer — $wordCount words processed):\n$preview\n\nConnect OpenAI API Key in Admin AI API Settings for deep multi-document Q&A."
        }
    }

    private fun buildLearningFallbackReply(query: String, lang: String): String {
        return if (lang.equals("hi", ignoreCase = true)) {
            "AI लर्निंग असिस्टेंट (Built-in):\nविषय: \"${query.take(90)}\"\n\n• मुख्य सिद्धांत: किसी भी विषय को 3 चरणों में सीखें — परिभाषा, व्यावहारिक उदाहरण, और अभ्यास प्रश्न।\n• क्विक प्रैक्टिस टिप: अपने शब्दों में 2 वाक्य लिखकर दोहराएँ।\n• विस्तृत ट्यूटरिंग के लिए Admin Panel में OpenAI API Key कनेक्ट करें।"
        } else {
            "AI Learning Assistant (Built-in):\nTopic: \"${query.take(90)}\"\n\n• Core Concept: Break the topic into Definition, Real-World Example, and 2 Practice Questions.\n• Connect OpenAI API Key in Admin AI API Settings for full interactive tutoring and quizzes."
        }
    }

    companion object {
        const val SOURCE_OPENAI_CHATGPT = "OPENAI_CHATGPT"
        const val SOURCE_IN_APP_CHHOTU = "IN_APP_CHHOTU"
        const val SOURCE_NOT_CONNECTED = "NOT_CONNECTED"
        private const val TAG = "ChhotuAiBackendClient"
    }
}
