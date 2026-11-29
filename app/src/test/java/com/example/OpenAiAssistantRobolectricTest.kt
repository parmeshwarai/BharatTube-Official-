package com.example

import com.example.chhotuai.ChhotuAiBackendClient
import com.example.chhotuai.OpenAiAssistantService
import com.example.data.model.ChhotuChatMessageEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OpenAiAssistantRobolectricTest {

    @Test
    fun openAiServiceSanitizesPayloadProtectsAdminSplitAndParsesJson() {
        val service = OpenAiAssistantService(keyProvider = { "OPENAI_API_KEY_DEFAULT_VALUE" })
        assertFalse(service.isConfigured())

        val userPayload = service.buildChatPayload(
            userMessage = "Email me at aarav@bharattube.in or 9876543210 for video ideas",
            isAdmin = false,
            languageCode = "hi",
            healthSnapshot = null,
            totalUsers = 5,
            totalVideos = 12,
            totalChannels = 3,
            creatorSharePct = 50,
            platformSharePct = 50,
            indiaThresholdInr = 2000.0,
            recentHistory = listOf(
                ChhotuChatMessageEntity(
                    id = "m1",
                    userId = "u1",
                    role = "USER",
                    text = "Namaste Chhotu AI",
                    languageCode = "hi",
                    sourceMode = "USER_INPUT"
                )
            )
        ).toString()

        assertFalse(userPayload.contains("aarav@bharattube.in"))
        assertFalse(userPayload.contains("9876543210"))
        assertFalse(userPayload.contains("50%"))
        assertFalse(userPayload.contains("OPENAI_API_KEY_DEFAULT_VALUE"))
        assertTrue(userPayload.contains("gpt-4o-mini"))
        assertTrue(userPayload.contains("Namaste Chhotu AI"))

        val adminPayload = service.buildChatPayload(
            userMessage = "Summarize channel status",
            isAdmin = true,
            languageCode = "en",
            healthSnapshot = null,
            totalUsers = 5,
            totalVideos = 12,
            totalChannels = 3,
            creatorSharePct = 50,
            platformSharePct = 50,
            indiaThresholdInr = 2000.0,
            recentHistory = emptyList()
        ).toString()
        assertTrue(adminPayload.contains("50% Creator"))

        val parsed = service.extractAssistantContent(
            """{"choices":[{"message":{"role":"assistant","content":"Namaste! Here are 3 viral title ideas."}}]}"""
        )
        assertEquals("Namaste! Here are 3 viral title ideas.", parsed)
    }

    @Test
    fun chhotuBackendClientPreservesBuiltInHealthAndOpenAiReadinessMetadata() {
        val client = ChhotuAiBackendClient(
            openAiService = OpenAiAssistantService(keyProvider = { "OPENAI_API_KEY_DEFAULT_VALUE" })
        )
        val state = client.probeHealth()
        assertTrue(state.isConfigured)
        assertTrue(state.isOnline)
        assertFalse(state.openAiConfigured)
        assertTrue(state.openAiStatusLabel.contains("OpenAI"))
    }

    @Test
    fun secureAiKeyVaultEncryptsSavesReplacesClearsAndNeverStoresPlaintext() {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val vault = com.example.chhotuai.SecureAiKeyVault(
            context = context,
            secretsKeyProvider = { "OPENAI_API_KEY_DEFAULT_VALUE" }
        )
        vault.clearAdminKey()
        assertFalse(vault.getStatus().isConfigured)

        // Invalid keys rejected
        assertTrue(vault.saveAdminKey("").isFailure)
        assertTrue(vault.saveAdminKey("OPENAI_API_KEY_DEFAULT_VALUE").isFailure)
        assertTrue(vault.saveAdminKey("invalid_key_format").isFailure)

        // Valid key stored encrypted — never plaintext in SharedPreferences
        val rawSecretKey = "sk-proj-bharattubeSecret998877665544abcd"
        val saved = vault.saveAdminKey(rawSecretKey).getOrThrow()
        assertTrue(saved.isConfigured)
        assertTrue(saved.hasAdminOverrideKey)
        assertEquals(com.example.chhotuai.SecureAiKeyVault.SOURCE_ADMIN_VAULT, saved.sourceLabel)
        assertTrue(saved.maskedKeyPreview.endsWith("abcd"))
        assertFalse(saved.maskedKeyPreview.contains("Secret998877"))

        val prefs = context.getSharedPreferences("bharattube_secure_ai_vault", android.content.Context.MODE_PRIVATE)
        val allStoredValues = prefs.all.values.joinToString("|") { it?.toString().orEmpty() }
        assertFalse(allStoredValues.contains(rawSecretKey))
        assertFalse(allStoredValues.contains("Secret998877"))

        // Replace with updated key
        val replacementKey = "sk-bharattubeReplacedKey1122334455wxyz"
        val updated = vault.saveAdminKey(replacementKey).getOrThrow()
        assertTrue(updated.maskedKeyPreview.endsWith("wxyz"))

        // Clear removes key cleanly
        val cleared = vault.clearAdminKey()
        assertFalse(cleared.isConfigured)
        assertFalse(cleared.hasAdminOverrideKey)
    }

    @Test
    fun openAiServiceTestConnectionHandlesSuccessAndRedactsErrors() = kotlinx.coroutines.test.runTest {
        val successClient = okhttp3.OkHttpClient.Builder()
            .addInterceptor { chain ->
                okhttp3.Response.Builder()
                    .request(chain.request())
                    .protocol(okhttp3.Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(
                        """{"object":"list","data":[{"id":"gpt-4o-mini"}]}"""
                            .toByteArray()
                            .let { okhttp3.ResponseBody.create(null, it) }
                    )
                    .build()
            }
            .build()

        val okService = OpenAiAssistantService(
            keyProvider = { "sk-test-validkey-1234567890abcdef" },
            httpClient = successClient
        )
        val okRes = okService.testConnection()
        assertTrue(okRes.isSuccess)

        val leakAttemptKey = "sk-leakedkey-9999888877776666"
        val failClient = okhttp3.OkHttpClient.Builder()
            .addInterceptor { chain ->
                okhttp3.Response.Builder()
                    .request(chain.request())
                    .protocol(okhttp3.Protocol.HTTP_1_1)
                    .code(401)
                    .message("Unauthorized")
                    .body(
                        """{"error":{"message":"Incorrect API key provided: $leakAttemptKey"}}"""
                            .toByteArray()
                            .let { okhttp3.ResponseBody.create(null, it) }
                    )
                    .build()
            }
            .build()

        val failService = OpenAiAssistantService(
            keyProvider = { leakAttemptKey },
            httpClient = failClient
        )
        val failRes = failService.testConnection()
        assertTrue(failRes.isFailure)
        val errMsg = failRes.exceptionOrNull()?.message.orEmpty()
        assertFalse(errMsg.contains(leakAttemptKey))
        assertTrue(errMsg.contains("401"))
    }

    @Test
    fun repositoryStrictlyRestrictsAiApiSettingsToAdmins() = kotlinx.coroutines.test.runTest {
        val context = androidx.test.core.app.ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = androidx.room.Room.inMemoryDatabaseBuilder(
            context,
            com.example.data.local.BharatTubeDatabase::class.java
        ).allowMainThreadQueries().build()
        try {
            val prefsRepo = com.example.data.local.UserPreferencesRepository(context)
            val repo = com.example.data.repository.BharatTubeRepository(context, db.dao(), prefsRepo)
            repo.initialize()

            val normalUser = com.example.data.model.UserProfileEntity(
                uid = "user_normal_1",
                username = "Normal Creator",
                handle = "@normalcreator",
                isAdmin = false
            )
            val adminUser = com.example.data.model.UserProfileEntity(
                uid = "user_founder",
                username = "Owner",
                handle = "@bharattube",
                isAdmin = true
            )

            // Non-admin blocked from saving, clearing, testing, or reading Admin AI status
            assertTrue(repo.saveAdminOpenAiKey(normalUser, "sk-proj-validkey1234567890abcd").isFailure)
            assertTrue(repo.clearAdminOpenAiKey(normalUser).isFailure)
            assertTrue(repo.testAdminOpenAiConnection(normalUser, "sk-proj-validkey1234567890abcd").isFailure)
            assertFalse(repo.getAdminAiApiSettings(normalUser).isConfigured)

            // Admin allowed to save and retrieve masked state only
            val adminSecret = "sk-proj-adminVaultSecret9876543210zz99"
            val savedState = repo.saveAdminOpenAiKey(adminUser, adminSecret).getOrThrow()
            assertTrue(savedState.isConfigured)
            assertTrue(savedState.maskedKeyPreview.endsWith("zz99"))
            assertFalse(savedState.maskedKeyPreview.contains("adminVaultSecret"))

            // Non-admin STILL receives blank status even after Admin configures key
            val nonAdminRead = repo.getAdminAiApiSettings(normalUser)
            assertFalse(nonAdminRead.isConfigured)
            assertEquals("", nonAdminRead.maskedKeyPreview)

            // Clean up vault after test
            repo.clearAdminOpenAiKey(adminUser)
        } finally {
            db.close()
        }
    }
}
