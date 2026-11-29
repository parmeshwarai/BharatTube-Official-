package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.chhotuai.ChhotuAiBackendClient
import com.example.data.local.BharatTubeDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.ChhotuCatalog
import com.example.data.model.ChhotuSubscriptionStateEntity
import com.example.data.model.UserProfileEntity
import com.example.data.repository.BharatTubeRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ChhotuAiUpgradeRobolectricTest {

    @Test
    fun catalogHasAll14ToolsAndExactVideoMusicPlanRules() {
        assertEquals(14, ChhotuCatalog.tools.size)
        val expectedIds = setOf(
            "ai_chat", "image_gen", "voice_ai", "video_gen", "music_gen",
            "internet_search", "image_understanding", "coding", "app_testing",
            "youtube_creator", "story_writer", "translation", "document_assistant", "learning"
        )
        assertEquals(expectedIds, ChhotuCatalog.tools.map { it.id }.toSet())

        // Video Free plan: max 10 sec per video, 10 sec daily
        val freeState = ChhotuSubscriptionStateEntity(userId = "u1")
        assertTrue(ChhotuCatalog.evaluateVideoAllowance(freeState, 10).allowed)
        assertFalse(ChhotuCatalog.evaluateVideoAllowance(freeState, 11).allowed)

        // Video Ultra plan: ₹9,999, 20 min per video (1200s), 30 min daily (1800s)
        val ultraPlan = ChhotuCatalog.getVideoPlan(ChhotuCatalog.VIDEO_PLAN_ULTRA)
        assertEquals(9999, ultraPlan.priceInr)
        assertEquals(1200, ultraPlan.maxSecondsPerVideo)
        assertEquals(1800, ultraPlan.dailyLimitSeconds)

        // Music Generator has NO FREE PLAN
        val noMusic = ChhotuCatalog.evaluateMusicAllowance(freeState, 30)
        assertFalse(noMusic.allowed)
        assertTrue(noMusic.reason.contains("No Free Plan"))

        // Music Premium: ₹999, 5 min (300s) songs
        val musicPremium = freeState.copy(musicPlanId = ChhotuCatalog.MUSIC_PLAN_PREMIUM, musicPlanExpiresAtMs = System.currentTimeMillis() + 86_400_000L)
        assertTrue(ChhotuCatalog.evaluateMusicAllowance(musicPremium, 300).allowed)
        assertFalse(ChhotuCatalog.evaluateMusicAllowance(musicPremium, 301).allowed)
    }

    @Test
    fun multiSessionChatEditRegenerateMemoryAndHonestNotConnectedWork() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, BharatTubeDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val prefs = UserPreferencesRepository(context)
            val repo = BharatTubeRepository(context, db.dao(), prefs)
            repo.initialize()

            val user = UserProfileEntity(
                uid = "user_viewer_demo",
                username = "Aarav",
                handle = "@aarav",
                isAdmin = false
            )
            db.dao().upsertUser(user)

            // Upsert memory and verify it persists
            repo.upsertChhotuMemory(user.uid, "Channel Niche", "Tech reviews in Hindi").getOrThrow()
            val memories = repo.observeChhotuMemories(user.uid).first()
            assertEquals(1, memories.size)
            assertEquals("Channel Niche", memories.first().title)

            // Multi-session chat + Edit & Regenerate
            val sessionId = repo.sendChhotuMessageInSession(
                user = user,
                sessionId = null,
                rawText = "Write a viral YouTube title",
                languageCode = "hi",
                healthSnapshot = null
            ).getOrThrow()

            val initialMsgs = repo.observeChhotuMessagesForSession(user.uid, sessionId).first()
            assertEquals(2, initialMsgs.size)
            val userMsg = initialMsgs.first { it.role == "USER" }
            val aiMsg = initialMsgs.first { it.role == "CHHOTU_AI" }

            // Regenerate reply
            repo.regenerateChhotuReply(user, sessionId, aiMsg.id, "hi", null).getOrThrow()
            val afterRegen = repo.observeChhotuMessagesForSession(user.uid, sessionId).first()
            assertEquals(2, afterRegen.size)

            // Edit user prompt & regenerate
            repo.editAndRegenerateChhotuMessage(user, sessionId, userMsg.id, "Coding help in Kotlin", "en", null).getOrThrow()
            val afterEdit = repo.observeChhotuMessagesForSession(user.uid, sessionId).first()
            assertEquals("Coding help in Kotlin", afterEdit.first { it.role == "USER" }.text)
            assertTrue(afterEdit.first { it.role == "USER" }.isEdited)

            // Honest Not Connected check for Video / Music / Search
            val videoRes = repo.attemptVideoOrMusicGeneration(user, isMusic = false, durationSeconds = 10)
            assertTrue(videoRes.isFailure)
            assertTrue(videoRes.exceptionOrNull()?.message.orEmpty().contains("Not Connected"))

            val musicRes = repo.attemptVideoOrMusicGeneration(user, isMusic = true, durationSeconds = 60)
            assertTrue(musicRes.isFailure)
            assertTrue(musicRes.exceptionOrNull()?.message.orEmpty().contains("No Free Plan"))

            // Upgrade music plan then confirm API status still reports Not Connected honestly
            val pay = repo.upgradeMusicPlan(user, ChhotuCatalog.MUSIC_PLAN_PREMIUM).getOrThrow()
            assertEquals(999, pay.amountInr)
            val musicAfterUpgrade = repo.attemptVideoOrMusicGeneration(user, isMusic = true, durationSeconds = 60)
            assertTrue(musicAfterUpgrade.isFailure)
            assertTrue(musicAfterUpgrade.exceptionOrNull()?.message.orEmpty().contains("Not Connected"))

            // Internet search backend explicitly reports Not Connected
            val client = ChhotuAiBackendClient()
            val searchReply = client.generateAssistantReply(
                userMessage = "latest news",
                languageCode = "en",
                isAdmin = false,
                healthSnapshot = null,
                totalUsers = 1,
                totalVideos = 1,
                totalChannels = 1,
                creatorSharePct = 50,
                platformSharePct = 50,
                indiaThresholdInr = 2000.0,
                recentHistory = emptyList(),
                toolId = "internet_search"
            )
            assertEquals(ChhotuAiBackendClient.SOURCE_NOT_CONNECTED, searchReply.sourceMode)
        } finally {
            db.close()
        }
    }

    @Test
    fun adminControlsEnforceAdminAuthorizationAndToolToggles() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, BharatTubeDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val prefs = UserPreferencesRepository(context)
            val repo = BharatTubeRepository(context, db.dao(), prefs)
            repo.initialize()

            val normalUser = UserProfileEntity(uid = "u_norm", username = "User", handle = "@u", isAdmin = false)
            val admin = UserProfileEntity(uid = "user_founder", username = "Owner", handle = "@bharattube", isAdmin = true)
            db.dao().upsertUser(normalUser)
            db.dao().upsertUser(admin)

            // Normal user blocked from admin controls
            assertTrue(repo.toggleToolEnabled(normalUser, "image_gen", false).isFailure)
            assertTrue(repo.updateAiProviderAndLimits(normalUser, "BUILTIN", false, 20, 5, 5, 10).isFailure)
            assertTrue(repo.broadcastNotification(normalUser, "Hi", "Msg").isFailure)

            // Admin can disable tool, update limits, and broadcast
            repo.toggleToolEnabled(admin, "image_gen", false).getOrThrow()
            val settingsAfterDisable = db.dao().observePlatformSettings().first()!!
            assertTrue(ChhotuCatalog.isToolDisabled(settingsAfterDisable, "image_gen"))

            repo.updateAiProviderAndLimits(admin, "BUILTIN", false, 55, 8, 12, 25).getOrThrow()
            val settingsAfterLimits = db.dao().observePlatformSettings().first()!!
            assertEquals("BUILTIN", settingsAfterLimits.aiProvider)
            assertEquals(55, settingsAfterLimits.dailyChatLimit)

            val sentCount = repo.broadcastNotification(admin, "Update", "Chhotu AI v1.5 Live!").getOrThrow()
            assertTrue(sentCount >= 2)
        } finally {
            db.close()
        }
    }
}
