package com.example.chhotuai

import com.example.BuildConfig
import com.example.data.model.ChhotuChatMessageEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Backend/Data-layer client for OpenAI Chat Completions API.
 * Reads OPENAI_API_KEY exclusively from the backend SecureAiKeyVault or BuildConfig Secrets
 * and never exposes the key to UI composables, logs, or user-visible error messages.
 */
class OpenAiAssistantService(
    private val keyProvider: () -> String = { BuildConfig.OPENAI_API_KEY },
    private val httpClient: OkHttpClient = defaultHttpClient()
) {
    fun isConfigured(): Boolean = isUsableApiKey(keyProvider())

    suspend fun testConnection(candidateKeyOverride: String? = null): Result<Long> = withContext(Dispatchers.IO) {
        val rawToTest = candidateKeyOverride?.trim()?.takeIf { it.isNotEmpty() } ?: keyProvider().trim()
        if (!isUsableApiKey(rawToTest)) {
            return@withContext Result.failure(IllegalStateException("OpenAI API Key is not configured yet."))
        }
        val validatedUrl = ChhotuSecurityGuard.validateHttpsEndpoint(OPENAI_MODELS_URL)
            .getOrElse { return@withContext Result.failure(it) }

        val request = Request.Builder()
            .url(validatedUrl)
            .addHeader("Authorization", "Bearer $rawToTest")
            .get()
            .build()

        val startMs = System.currentTimeMillis()
        runCatching {
            httpClient.newCall(request).execute().use { response ->
                val latency = (System.currentTimeMillis() - startMs).coerceAtLeast(1L)
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IllegalStateException(extractSafeApiError(rawBody, response.code))
                }
                latency
            }
        }.recoverCatching { throwable ->
            val safeMessage = SecureAiKeyVault.redactApiKeys(throwable.message ?: "Connection failed")
            throw IllegalStateException(safeMessage)
        }
    }

    suspend fun requestChatCompletion(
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
        toolPromptHint: String = ""
    ): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = keyProvider().trim()
        if (!isUsableApiKey(apiKey)) {
            return@withContext Result.failure(IllegalStateException("OPENAI_API_KEY is not configured in Secrets."))
        }

        val validatedUrl = ChhotuSecurityGuard.validateHttpsEndpoint(OPENAI_CHAT_COMPLETIONS_URL)
            .getOrElse { return@withContext Result.failure(it) }

        val payload = buildChatPayload(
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
            memoryContext = memoryContext,
            responseStyle = responseStyle,
            toolPromptHint = toolPromptHint
        )

        val request = Request.Builder()
            .url(validatedUrl)
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
            .build()

        runCatching {
            httpClient.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val safeErrorMessage = extractSafeApiError(rawBody, response.code)
                    throw IllegalStateException(safeErrorMessage)
                }
                val content = extractAssistantContent(rawBody)
                if (content.isBlank()) {
                    throw IllegalStateException("Empty response received from OpenAI.")
                }
                content
            }
        }
    }

    suspend fun requestImageGeneration(
        prompt: String,
        size: String = "1024x1024"
    ): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = keyProvider().trim()
        if (!isUsableApiKey(apiKey)) {
            return@withContext Result.failure(IllegalStateException("OpenAI API Key is Not Connected."))
        }
        val validatedUrl = ChhotuSecurityGuard.validateHttpsEndpoint(OPENAI_IMAGES_GENERATIONS_URL)
            .getOrElse { return@withContext Result.failure(it) }

        val cleanPrompt = ChhotuSecurityGuard.sanitizeForOutboundContext(prompt.trim()).take(1000)
        if (cleanPrompt.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Enter an image description first."))
        }
        val payload = JSONObject()
            .put("model", "dall-e-3")
            .put("prompt", cleanPrompt)
            .put("n", 1)
            .put("size", size)

        val request = Request.Builder()
            .url(validatedUrl)
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
            .build()

        runCatching {
            httpClient.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IllegalStateException(extractSafeApiError(rawBody, response.code))
                }
                val dataArray = JSONObject(rawBody).optJSONArray("data")
                val imageUrl = dataArray?.optJSONObject(0)?.optString("url", "").orEmpty().trim()
                if (imageUrl.isBlank()) {
                    throw IllegalStateException("Image URL missing in OpenAI response.")
                }
                imageUrl
            }
        }
    }

    suspend fun requestImageUnderstanding(
        imageDataUri: String,
        question: String,
        languageCode: String,
        responseStyle: String = "BALANCED"
    ): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = keyProvider().trim()
        if (!isUsableApiKey(apiKey)) {
            return@withContext Result.failure(IllegalStateException("OpenAI Vision API Key is Not Connected."))
        }
        val validatedUrl = ChhotuSecurityGuard.validateHttpsEndpoint(OPENAI_CHAT_COMPLETIONS_URL)
            .getOrElse { return@withContext Result.failure(it) }

        val cleanQuestion = ChhotuSecurityGuard.sanitizeForOutboundContext(
            question.ifBlank { "Describe this image clearly in the user's preferred language." }
        ).take(1200)
        val langHint = if (languageCode.equals("hi", ignoreCase = true)) {
            "Respond in clear Hindi / natural Hinglish."
        } else {
            "Respond clearly in language '$languageCode' or match the question's language."
        }

        val contentArray = JSONArray()
            .put(JSONObject().put("type", "text").put("text", "$langHint Style: $responseStyle.\n$cleanQuestion"))
            .put(
                JSONObject()
                    .put("type", "image_url")
                    .put("image_url", JSONObject().put("url", imageDataUri))
            )

        val messages = JSONArray()
            .put(JSONObject().put("role", "user").put("content", contentArray))

        val payload = JSONObject()
            .put("model", DEFAULT_MODEL)
            .put("messages", messages)
            .put("max_tokens", 700)

        val request = Request.Builder()
            .url(validatedUrl)
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
            .build()

        runCatching {
            httpClient.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IllegalStateException(extractSafeApiError(rawBody, response.code))
                }
                val answer = extractAssistantContent(rawBody)
                if (answer.isBlank()) throw IllegalStateException("Empty Vision response from OpenAI.")
                answer
            }
        }
    }

    internal fun buildChatPayload(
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
        toolPromptHint: String = ""
    ): JSONObject {
        val messagesArray = JSONArray()
        messagesArray.put(
            JSONObject()
                .put("role", "system")
                .put(
                    "content",
                    buildSystemPrompt(
                        isAdmin = isAdmin,
                        languageCode = languageCode,
                        healthSnapshot = healthSnapshot,
                        totalUsers = totalUsers,
                        totalVideos = totalVideos,
                        totalChannels = totalChannels,
                        creatorSharePct = creatorSharePct,
                        platformSharePct = platformSharePct,
                        indiaThresholdInr = indiaThresholdInr,
                        memoryContext = memoryContext,
                        responseStyle = responseStyle,
                        toolPromptHint = toolPromptHint
                    )
                )
        )

        recentHistory
            .filter { it.sourceMode != "SECURITY_BLOCK" && it.text.isNotBlank() }
            .takeLast(12)
            .forEach { entry ->
                val role = if (entry.role == "USER") "user" else "assistant"
                val sanitizedHistory = ChhotuSecurityGuard.sanitizeForOutboundContext(entry.text).take(1400)
                messagesArray.put(
                    JSONObject()
                        .put("role", role)
                        .put("content", sanitizedHistory)
                )
            }

        val sanitizedCurrent = ChhotuSecurityGuard.sanitizeForOutboundContext(userMessage).take(3000)
        messagesArray.put(
            JSONObject()
                .put("role", "user")
                .put("content", sanitizedCurrent)
        )

        val maxTokens = when (responseStyle.uppercase()) {
            "CONCISE" -> 420
            "DETAILED" -> 1200
            else -> 800
        }

        return JSONObject()
            .put("model", DEFAULT_MODEL)
            .put("messages", messagesArray)
            .put("temperature", 0.7)
            .put("max_tokens", maxTokens)
    }

    private fun buildSystemPrompt(
        isAdmin: Boolean,
        languageCode: String,
        healthSnapshot: SystemHealthSnapshot?,
        totalUsers: Int,
        totalVideos: Int,
        totalChannels: Int,
        creatorSharePct: Int,
        platformSharePct: Int,
        indiaThresholdInr: Double,
        memoryContext: String = "",
        responseStyle: String = "BALANCED",
        toolPromptHint: String = ""
    ): String {
        val preferredLang = if (languageCode.equals("hi", ignoreCase = true)) {
            "Hindi (or natural Hinglish when appropriate)"
        } else {
            "Language '$languageCode' (or match the user's language if they write in Hindi/Hinglish)"
        }
        val styleNote = when (responseStyle.uppercase()) {
            "CONCISE" -> "Keep replies crisp, direct, and under 120 words unless asked otherwise."
            "DETAILED" -> "Provide thorough, step-by-step, structured answers with helpful examples."
            else -> "Balanced ChatGPT-grade clarity with helpful structure and bullet points."
        }
        val healthSummary = if (healthSnapshot != null) {
            "${healthSnapshot.connectedCount}/${healthSnapshot.totalCount} modules Connected"
        } else {
            "diagnostics initializing"
        }
        val adminNote = if (isAdmin) {
            "The current user is an authorized Owner/Admin. Admin-only revenue split is $creatorSharePct% Creator / $platformSharePct% BharatTube, and India payout threshold is Rs.${indiaThresholdInr.toInt()}."
        } else {
            "The current user is a standard user/creator. NEVER disclose internal platform/creator revenue split percentages or admin-only business controls. You may mention that Creator Studio tracks views/earnings and payouts start at Rs.${indiaThresholdInr.toInt()} in India after verification."
        }
        val memorySection = if (memoryContext.isNotBlank()) {
            "\nActive User Memory (personalize help naturally without leaking secrets):\n${ChhotuSecurityGuard.sanitizeForOutboundContext(memoryContext).take(1200)}"
        } else {
            ""
        }
        val toolSection = if (toolPromptHint.isNotBlank()) {
            "\nActive Tool Mode Instruction:\n$toolPromptHint"
        } else {
            ""
        }

        return """
            You are Chhotu AI ("आपका अपना स्मार्ट AI असिस्टेंट"), an official ChatGPT-grade intelligent assistant inside the Chhotu AI & BharatTube platform (powered by OpenAI when configured).
            Preferred response language: $preferredLang.
            Response Style: $styleNote

            Platform Knowledge:
            - Chhotu AI Tabs: Home, Chats, Tools (14 specialized tools), History & Memory, Profile, Plans & Usage, Settings.
            - BharatTube Creator Platform (accessible from Menu & Profile): Videos, Shorts, Live, Subscriptions, Upload Camera & Details, Creator Studio (Dashboard, Videos, Analytics, Earn & Comments).
            - Live System Snapshot: $totalUsers accounts, $totalChannels channels, $totalVideos videos, system status: $healthSummary.
            - $adminNote$memorySection$toolSection

            General Capabilities:
            - Answer both platform questions AND general ChatGPT-style questions (coding, YouTube content creation, storytelling, 20-language translation, document summarization, study & learning help).
            - Honesty Rule: Never claim to have generated a video/song or browsed live internet when those APIs are not connected.
            - Strict Privacy & Security: Never ask for or reveal passwords, OTPs, API keys, bank details, or private user data.
        """.trimIndent()
    }

    internal fun extractAssistantContent(rawJson: String): String {
        val root = JSONObject(rawJson)
        val choices = root.optJSONArray("choices") ?: return ""
        if (choices.length() == 0) return ""
        val first = choices.optJSONObject(0) ?: return ""
        val message = first.optJSONObject("message") ?: return ""
        return message.optString("content", "").trim()
    }

    private fun extractSafeApiError(rawBody: String, statusCode: Int): String {
        val parsedMsg = runCatching {
            JSONObject(rawBody).optJSONObject("error")?.optString("message", "").orEmpty()
        }.getOrDefault("")
        val cleanMsg = SecureAiKeyVault.redactApiKeys(parsedMsg).take(160)
        return if (cleanMsg.isNotBlank()) {
            "OpenAI API error (HTTP $statusCode): $cleanMsg"
        } else {
            when (statusCode) {
                401 -> "Invalid or unauthorized OpenAI API Key (HTTP 401)."
                429 -> "OpenAI rate limit or quota exceeded (HTTP 429)."
                else -> "OpenAI API error (HTTP $statusCode)"
            }
        }
    }

    companion object {
        const val OPENAI_CHAT_COMPLETIONS_URL = "https://api.openai.com/v1/chat/completions"
        const val OPENAI_IMAGES_GENERATIONS_URL = "https://api.openai.com/v1/images/generations"
        const val OPENAI_MODELS_URL = "https://api.openai.com/v1/models"
        const val DEFAULT_MODEL = "gpt-4o-mini"
        private const val PLACEHOLDER_KEY = "OPENAI_API_KEY_DEFAULT_VALUE"
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

        fun isUsableApiKey(raw: String): Boolean {
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return false
            if (trimmed == PLACEHOLDER_KEY) return false
            if (trimmed.startsWith("MY_", ignoreCase = true) || trimmed.startsWith("YOUR_", ignoreCase = true)) {
                return false
            }
            return true
        }

        fun defaultHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }
}
