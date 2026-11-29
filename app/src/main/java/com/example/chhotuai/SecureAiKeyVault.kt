package com.example.chhotuai

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.example.BuildConfig
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Backend-only encrypted key vault for Admin-configured OpenAI API Keys.
 * - Uses Android Keystore AES-256-GCM on device so raw API keys are never stored in Room,
 *   DataStore, logs, or UI state.
 * - Exposes only masked previews (e.g., sk-••••abcd) and status metadata to authorized Admins.
 */
class SecureAiKeyVault(
    context: Context,
    private val secretsKeyProvider: () -> String = { BuildConfig.OPENAI_API_KEY }
) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    internal interface VaultCipher {
        fun encrypt(plainText: String): Pair<String, String>
        fun decrypt(ivBase64: String, cipherBase64: String): String
    }

    private val cipher: VaultCipher = createCipher()

    private fun createCipher(): VaultCipher {
        return try {
            val ks = KeyStore.getInstance(ANDROID_KEYSTORE)
            ks.load(null)
            AndroidKeystoreAesGcmCipher(KEY_ALIAS)
        } catch (_: Exception) {
            // JVM / Robolectric fallback where AndroidKeyStore provider is absent
            LocalAesGcmTestCipher(prefs)
        }
    }

    fun validateAdminKeyInput(rawKey: String): Result<String> {
        val trimmed = rawKey.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please enter an OpenAI API Key."))
        }
        if (trimmed.any { it.isWhitespace() }) {
            return Result.failure(IllegalArgumentException("API Key must not contain spaces or line breaks."))
        }
        if (!OpenAiAssistantService.isUsableApiKey(trimmed)) {
            return Result.failure(IllegalArgumentException("Placeholder keys cannot be saved."))
        }
        if (!trimmed.startsWith("sk-") || trimmed.length < 20) {
            return Result.failure(IllegalArgumentException("Invalid OpenAI key format. Key must start with 'sk-' and be at least 20 characters."))
        }
        return Result.success(trimmed)
    }

    @Synchronized
    fun saveAdminKey(rawKey: String): Result<AiApiSettingsState> {
        val cleanKey = validateAdminKeyInput(rawKey).getOrElse { return Result.failure(it) }
        return try {
            val (ivB64, cipherB64) = cipher.encrypt(cleanKey)
            val masked = maskApiKey(cleanKey)
            prefs.edit()
                .putString(KEY_IV, ivB64)
                .putString(KEY_CIPHERTEXT, cipherB64)
                .putString(KEY_MASKED_PREVIEW, masked)
                .putLong(KEY_UPDATED_AT, System.currentTimeMillis())
                .remove(KEY_LAST_TEST_OK)
                .remove(KEY_LAST_TEST_MSG)
                .remove(KEY_LAST_TEST_LATENCY)
                .remove(KEY_LAST_TEST_AT)
                .apply()
            Result.success(getStatus())
        } catch (_: Exception) {
            Result.failure(IllegalStateException("Failed to encrypt and store API key securely."))
        }
    }

    @Synchronized
    fun clearAdminKey(): AiApiSettingsState {
        prefs.edit()
            .remove(KEY_IV)
            .remove(KEY_CIPHERTEXT)
            .remove(KEY_MASKED_PREVIEW)
            .remove(KEY_UPDATED_AT)
            .remove(KEY_LAST_TEST_OK)
            .remove(KEY_LAST_TEST_MSG)
            .remove(KEY_LAST_TEST_LATENCY)
            .remove(KEY_LAST_TEST_AT)
            .apply()
        return getStatus()
    }

    /**
     * Resolves the raw API key strictly inside backend service calls.
     * Priority:
     * 1. Admin-configured encrypted vault key (if saved)
     * 2. AI Studio Secrets BuildConfig.OPENAI_API_KEY
     */
    @Synchronized
    internal fun resolveActiveKey(): String {
        val adminKey = getAdminKeyOrNull()
        if (adminKey != null && OpenAiAssistantService.isUsableApiKey(adminKey)) {
            return adminKey
        }
        val secretsKey = secretsKeyProvider().trim()
        return if (OpenAiAssistantService.isUsableApiKey(secretsKey)) secretsKey else ""
    }

    @Synchronized
    internal fun getAdminKeyOrNull(): String? {
        val iv = prefs.getString(KEY_IV, null) ?: return null
        val ct = prefs.getString(KEY_CIPHERTEXT, null) ?: return null
        return try {
            val plain = cipher.decrypt(iv, ct).trim()
            if (OpenAiAssistantService.isUsableApiKey(plain)) plain else null
        } catch (_: Exception) {
            null
        }
    }

    @Synchronized
    fun recordConnectionTestResult(
        success: Boolean,
        message: String,
        latencyMs: Long?
    ): AiApiSettingsState {
        val sanitizedMsg = redactApiKeys(message).take(180)
        prefs.edit()
            .putBoolean(KEY_LAST_TEST_OK, success)
            .putString(KEY_LAST_TEST_MSG, sanitizedMsg)
            .putLong(KEY_LAST_TEST_LATENCY, latencyMs ?: -1L)
            .putLong(KEY_LAST_TEST_AT, System.currentTimeMillis())
            .apply()
        return getStatus()
    }

    @Synchronized
    fun getStatus(): AiApiSettingsState {
        val adminKey = getAdminKeyOrNull()
        val hasAdminKey = adminKey != null && OpenAiAssistantService.isUsableApiKey(adminKey)
        val secretsRaw = secretsKeyProvider().trim()
        val hasSecretsKey = OpenAiAssistantService.isUsableApiKey(secretsRaw)

        val isConfigured = hasAdminKey || hasSecretsKey
        val sourceLabel = when {
            hasAdminKey -> SOURCE_ADMIN_VAULT
            hasSecretsKey -> SOURCE_SECRETS
            else -> SOURCE_NONE
        }
        val maskedPreview = when {
            hasAdminKey -> prefs.getString(KEY_MASKED_PREVIEW, null)
                ?.takeIf { it.isNotBlank() }
                ?: maskApiKey(adminKey!!)
            hasSecretsKey -> maskApiKey(secretsRaw)
            else -> ""
        }
        val hasTestRecord = prefs.contains(KEY_LAST_TEST_OK)
        val lastTestOk = if (hasTestRecord) prefs.getBoolean(KEY_LAST_TEST_OK, false) else null
        val lastTestMsg = if (hasTestRecord) prefs.getString(KEY_LAST_TEST_MSG, "").orEmpty() else ""
        val rawLatency = prefs.getLong(KEY_LAST_TEST_LATENCY, -1L)
        val lastLatency = if (hasTestRecord && rawLatency >= 0L) rawLatency else null
        val rawTestedAt = prefs.getLong(KEY_LAST_TEST_AT, -1L)
        val lastTestedAt = if (hasTestRecord && rawTestedAt > 0L) rawTestedAt else null

        return AiApiSettingsState(
            isConfigured = isConfigured,
            hasAdminOverrideKey = hasAdminKey,
            hasSecretsKey = hasSecretsKey,
            sourceLabel = sourceLabel,
            maskedKeyPreview = maskedPreview,
            lastTestSuccess = lastTestOk,
            lastTestMessage = lastTestMsg,
            lastTestLatencyMs = lastLatency,
            lastTestedAt = lastTestedAt
        )
    }

    private class AndroidKeystoreAesGcmCipher(
        private val alias: String
    ) : VaultCipher {
        private fun getOrCreateKey(): SecretKey {
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            val existing = keyStore.getKey(alias, null) as? SecretKey
            if (existing != null) return existing

            val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
            val spec = KeyGenParameterSpec.Builder(
                alias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build()
            keyGenerator.init(spec)
            return keyGenerator.generateKey()
        }

        override fun encrypt(plainText: String): Pair<String, String> {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
            val encrypted = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
            val ivB64 = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
            val ctB64 = Base64.encodeToString(encrypted, Base64.NO_WRAP)
            return ivB64 to ctB64
        }

        override fun decrypt(ivBase64: String, cipherBase64: String): String {
            val iv = Base64.decode(ivBase64, Base64.NO_WRAP)
            val ct = Base64.decode(cipherBase64, Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
            val decrypted = cipher.doFinal(ct)
            return String(decrypted, StandardCharsets.UTF_8)
        }
    }

    private class LocalAesGcmTestCipher(
        private val prefs: SharedPreferences
    ) : VaultCipher {
        private fun getOrCreateTestKey(): SecretKey {
            val existing = prefs.getString(KEY_TEST_LOCAL, null)
            if (existing != null) {
                return SecretKeySpec(Base64.decode(existing, Base64.NO_WRAP), "AES")
            }
            val bytes = ByteArray(32).also { SecureRandom().nextBytes(it) }
            prefs.edit().putString(KEY_TEST_LOCAL, Base64.encodeToString(bytes, Base64.NO_WRAP)).apply()
            return SecretKeySpec(bytes, "AES")
        }

        override fun encrypt(plainText: String): Pair<String, String> {
            val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateTestKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
            val encrypted = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
            return Base64.encodeToString(iv, Base64.NO_WRAP) to Base64.encodeToString(encrypted, Base64.NO_WRAP)
        }

        override fun decrypt(ivBase64: String, cipherBase64: String): String {
            val iv = Base64.decode(ivBase64, Base64.NO_WRAP)
            val ct = Base64.decode(cipherBase64, Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateTestKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
            return String(cipher.doFinal(ct), StandardCharsets.UTF_8)
        }
    }

    companion object {
        private const val PREFS_NAME = "bharattube_secure_ai_vault"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "BharatTubeOpenAiVaultKeyV1"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_BITS = 128

        private const val KEY_IV = "enc_iv"
        private const val KEY_CIPHERTEXT = "enc_ct"
        private const val KEY_MASKED_PREVIEW = "masked_preview"
        private const val KEY_UPDATED_AT = "updated_at"
        private const val KEY_LAST_TEST_OK = "last_test_ok"
        private const val KEY_LAST_TEST_MSG = "last_test_msg"
        private const val KEY_LAST_TEST_LATENCY = "last_test_latency_ms"
        private const val KEY_LAST_TEST_AT = "last_test_at"
        private const val KEY_TEST_LOCAL = "jvm_test_aes_key"

        const val SOURCE_ADMIN_VAULT = "Admin Encrypted Vault"
        const val SOURCE_SECRETS = "AI Studio Secrets"
        const val SOURCE_NONE = "Not Configured"

        fun maskApiKey(rawKey: String): String {
            val trimmed = rawKey.trim()
            if (trimmed.isEmpty()) return ""
            if (trimmed.length <= 10) return "••••••••"
            val prefix = when {
                trimmed.startsWith("sk-proj-") -> "sk-proj-"
                trimmed.startsWith("sk-") -> "sk-"
                else -> trimmed.take(3)
            }
            val suffix = trimmed.takeLast(4)
            return "$prefix••••••••$suffix"
        }

        fun redactApiKeys(text: String): String {
            return text
                .replace(Regex("sk-[A-Za-z0-9_-]{6,}"), "[redacted-key]")
                .replace(Regex("Bearer\\s+\\S+", RegexOption.IGNORE_CASE), "Bearer [redacted]")
        }
    }
}
