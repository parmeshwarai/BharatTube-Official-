package com.example.data.model

data class ChhotuToolSpec(
    val id: String,
    val title: String,
    val hindiLabel: String,
    val shortDescription: String,
    val category: String,
    val requiresOpenAiKey: Boolean = false,
    val isExternalNotConnected: Boolean = false,
    val notConnectedReason: String = "",
    val suggestedPrompts: List<String> = emptyList()
)

data class VideoGeneratorPlan(
    val id: String,
    val name: String,
    val priceInr: Int,
    val durationDays: Int,
    val maxSecondsPerVideo: Int,
    val dailyLimitSeconds: Int,
    val perVideoLabel: String,
    val dailyLimitLabel: String,
    val benefits: List<String>,
    val isFree: Boolean = false
)

data class MusicGeneratorPlan(
    val id: String,
    val name: String,
    val priceInr: Int,
    val durationDays: Int,
    val maxSecondsPerSong: Int,
    val dailyLimitSeconds: Int,
    val badgeLabel: String,
    val benefits: List<String>
)

data class PlanAllowanceResult(
    val allowed: Boolean,
    val reason: String,
    val remainingSecondsToday: Int
)

object ChhotuCatalog {

    const val VIDEO_PLAN_FREE = "VIDEO_FREE"
    const val VIDEO_PLAN_BASIC = "VIDEO_BASIC"
    const val VIDEO_PLAN_STANDARD = "VIDEO_STANDARD"
    const val VIDEO_PLAN_PRO = "VIDEO_PRO"
    const val VIDEO_PLAN_PREMIUM = "VIDEO_PREMIUM"
    const val VIDEO_PLAN_ULTRA = "VIDEO_ULTRA"

    const val MUSIC_PLAN_NONE = "MUSIC_NONE"
    const val MUSIC_PLAN_PREMIUM = "MUSIC_PREMIUM"
    const val MUSIC_PLAN_ULTRA = "MUSIC_ULTRA"

    val tools: List<ChhotuToolSpec> = listOf(
        ChhotuToolSpec(
            id = "ai_chat",
            title = "AI Chat",
            hindiLabel = "सामान्य बातचीत",
            shortDescription = "ChatGPT-grade Q&A, brainstorming & smart conversation",
            category = "Core",
            suggestedPrompts = listOf(
                "कहानी लिखो",
                "भारत के बारे में रोचक तथ्य बताओ",
                "रोज़मर्रा की उत्पादकता टिप्स दो"
            )
        ),
        ChhotuToolSpec(
            id = "image_gen",
            title = "Image Generator",
            hindiLabel = "तस्वीर बनाएं",
            shortDescription = "Create AI images with OpenAI DALL·E 3 (Requires OpenAI key)",
            category = "Creative",
            requiresOpenAiKey = true,
            notConnectedReason = "OpenAI API Key is Not Connected. Admin must configure OPENAI_API_KEY in AI API Settings.",
            suggestedPrompts = listOf(
                "Futuristic glowing Indian temple at night, digital art",
                "Minimalist tech studio desk with warm neon blue lighting",
                "Cute 3D robot holding an orange lotus in space"
            )
        ),
        ChhotuToolSpec(
            id = "voice_ai",
            title = "Voice AI",
            hindiLabel = "आवाज़ में बात करें",
            shortDescription = "Speak in Hindi/English & hear Chhotu AI speak back",
            category = "Audio",
            suggestedPrompts = listOf(
                "बोलकर अपना सवाल पूछें",
                "आज की मोटिवेशनल बात सुनाओ"
            )
        ),
        ChhotuToolSpec(
            id = "video_gen",
            title = "Video Generator",
            hindiLabel = "वीडियो बनाएं",
            shortDescription = "AI video studio with Free to Ultra plan limits",
            category = "Media",
            isExternalNotConnected = true,
            notConnectedReason = "Video Generation provider API is Not Connected. Plans & duration limits are active, but video rendering requires a connected external Video AI API.",
            suggestedPrompts = listOf(
                "Himalayan sunrise drone shot 10 seconds",
                "Cyberpunk Mumbai rain neon street scene"
            )
        ),
        ChhotuToolSpec(
            id = "music_gen",
            title = "Music Generator",
            hindiLabel = "गाना बनाएं",
            shortDescription = "AI music composer (No Free Plan • Premium ₹999 / Ultra ₹1,999)",
            category = "Media",
            isExternalNotConnected = true,
            notConnectedReason = "Music Generation provider API is Not Connected. Music plans have No Free Plan; music synthesis requires an external Music AI API.",
            suggestedPrompts = listOf(
                "Lo-fi sitar chill beat 120 BPM",
                "Upbeat Bollywood synthwave intro track"
            )
        ),
        ChhotuToolSpec(
            id = "internet_search",
            title = "Internet Search",
            hindiLabel = "इंटरनेट पर खोजें",
            shortDescription = "Live web search & real-time citation engine",
            category = "Research",
            isExternalNotConnected = true,
            notConnectedReason = "Live Internet Search API is Not Connected. Real-time web browsing requires connecting a live Search API provider.",
            suggestedPrompts = listOf(
                "Today's top technology news",
                "Latest Android Jetpack Compose release notes"
            )
        ),
        ChhotuToolSpec(
            id = "image_understanding",
            title = "Image Understanding",
            hindiLabel = "तस्वीर समझें",
            shortDescription = "Pick any photo & ask Vision AI to analyze it",
            category = "Vision",
            requiresOpenAiKey = true,
            notConnectedReason = "OpenAI Vision API is Not Connected. Admin must add a valid OpenAI API Key in AI API Settings.",
            suggestedPrompts = listOf(
                "इस फोटो में क्या दिखाई दे रहा है विस्तार से बताओ",
                "Extract all text and summarize this image"
            )
        ),
        ChhotuToolSpec(
            id = "coding",
            title = "Coding Assistant",
            hindiLabel = "कोडिंग में मदद",
            shortDescription = "Write, debug & explain Kotlin, Python, JS & SQL",
            category = "Developer",
            suggestedPrompts = listOf(
                "Kotlin Jetpack Compose me animated card kaise banayein?",
                "Fix NullPointerException in Retrofit response parsing"
            )
        ),
        ChhotuToolSpec(
            id = "app_testing",
            title = "App Testing",
            hindiLabel = "ऐप सहायता व जांच",
            shortDescription = "Live 17-point BharatTube & Chhotu AI diagnostics",
            category = "System",
            suggestedPrompts = listOf(
                "ऐप के सभी 17 मॉड्यूल चेक करो"
            )
        ),
        ChhotuToolSpec(
            id = "youtube_creator",
            title = "YouTube Content Creator",
            hindiLabel = "यूट्यूब क्रिएटर टूल",
            shortDescription = "Viral titles, hooks, descriptions, tags & scripts",
            category = "Creator",
            suggestedPrompts = listOf(
                "टेक वीडियो के लिए 5 वायरल YouTube टाइटल और हैशटैग दो",
                "60 सेकंड के Short वीडियो की दमदार स्क्रिप्ट लिखो"
            )
        ),
        ChhotuToolSpec(
            id = "story_writer",
            title = "Story Writer",
            hindiLabel = "कहानी लेखक",
            shortDescription = "Write Hindi/English stories, poems & video scripts",
            category = "Writing",
            suggestedPrompts = listOf(
                "बच्चों के लिए एक प्रेरक और मजेदार कहानी लिखो",
                "एक रोमांचक शॉर्ट फिल्म स्क्रिप्ट लिखो"
            )
        ),
        ChhotuToolSpec(
            id = "translation",
            title = "Translation",
            hindiLabel = "भाषा अनुवाद",
            shortDescription = "Translate accurately across 20 Indian & global languages",
            category = "Language",
            suggestedPrompts = listOf(
                "Translate to English: आपका दिन शुभ हो और नया प्रोजेक्ट सफल रहे।",
                "Translate to Hindi: Innovation comes from consistency and curiosity."
            )
        ),
        ChhotuToolSpec(
            id = "document_assistant",
            title = "Document Assistant",
            hindiLabel = "दस्तावेज़ सहायक",
            shortDescription = "Attach notes/files to summarize, extract points & Q&A",
            category = "Productivity",
            suggestedPrompts = listOf(
                "इस दस्तावेज़ का 5 बिंदुओं में सारांश बनाओ",
                "Extract key action items from this file"
            )
        ),
        ChhotuToolSpec(
            id = "learning",
            title = "AI Learning Assistant",
            hindiLabel = "पढ़ाई व ज्ञान सहायक",
            shortDescription = "Concept explanations, study notes & practice quizzes",
            category = "Education",
            suggestedPrompts = listOf(
                "Photosynthesis को आसान हिंदी उदाहरण के साथ समझाओ",
                "Create a 5-question quiz on Indian Constitution"
            )
        )
    )

    val videoPlans: List<VideoGeneratorPlan> = listOf(
        VideoGeneratorPlan(
            id = VIDEO_PLAN_FREE,
            name = "Free Plan (Video)",
            priceInr = 0,
            durationDays = 0,
            maxSecondsPerVideo = 10,
            dailyLimitSeconds = 10,
            perVideoLabel = "10 seconds per video",
            dailyLimitLabel = "10 seconds daily",
            benefits = listOf(
                "10 seconds per video generation limit",
                "10 seconds daily allowance",
                "Core AI Chat, Tools & History included"
            ),
            isFree = true
        ),
        VideoGeneratorPlan(
            id = VIDEO_PLAN_BASIC,
            name = "Basic Plan",
            priceInr = 499,
            durationDays = 30,
            maxSecondsPerVideo = 60,
            dailyLimitSeconds = 120,
            perVideoLabel = "1 minute per video",
            dailyLimitLabel = "2 minutes daily",
            benefits = listOf(
                "1 minute max length per video",
                "2 minutes daily generation allowance",
                "30 days validity • Priority queue"
            )
        ),
        VideoGeneratorPlan(
            id = VIDEO_PLAN_STANDARD,
            name = "Standard Plan",
            priceInr = 999,
            durationDays = 30,
            maxSecondsPerVideo = 120,
            dailyLimitSeconds = 300,
            perVideoLabel = "2 minutes per video",
            dailyLimitLabel = "5 minutes daily",
            benefits = listOf(
                "2 minutes max length per video",
                "5 minutes daily generation allowance",
                "30 days validity • HD rendering tier"
            )
        ),
        VideoGeneratorPlan(
            id = VIDEO_PLAN_PRO,
            name = "Pro Plan",
            priceInr = 2499,
            durationDays = 30,
            maxSecondsPerVideo = 300,
            dailyLimitSeconds = 600,
            perVideoLabel = "5 minutes per video",
            dailyLimitLabel = "10 minutes daily",
            benefits = listOf(
                "5 minutes max length per video",
                "10 minutes daily generation allowance",
                "30 days validity • Creator commercial tier"
            )
        ),
        VideoGeneratorPlan(
            id = VIDEO_PLAN_PREMIUM,
            name = "Premium Plan",
            priceInr = 4999,
            durationDays = 30,
            maxSecondsPerVideo = 600,
            dailyLimitSeconds = 1200,
            perVideoLabel = "10 minutes per video",
            dailyLimitLabel = "20 minutes daily",
            benefits = listOf(
                "10 minutes max length per video",
                "20 minutes daily generation allowance",
                "30 days validity • Priority studio speed"
            )
        ),
        VideoGeneratorPlan(
            id = VIDEO_PLAN_ULTRA,
            name = "Ultra Plan",
            priceInr = 9999,
            durationDays = 30,
            maxSecondsPerVideo = 1200,
            dailyLimitSeconds = 1800,
            perVideoLabel = "20 minutes per video",
            dailyLimitLabel = "30 minutes daily",
            benefits = listOf(
                "20 minutes max length per video",
                "30 minutes daily generation allowance",
                "30 days validity • Maximum creator throughput"
            )
        )
    )

    val musicPlans: List<MusicGeneratorPlan> = listOf(
        MusicGeneratorPlan(
            id = MUSIC_PLAN_PREMIUM,
            name = "Music Premium",
            priceInr = 999,
            durationDays = 30,
            maxSecondsPerSong = 300,
            dailyLimitSeconds = 1200,
            badgeLabel = "5 min songs",
            benefits = listOf(
                "Up to 5 min songs per track",
                "20 min daily music synthesis allowance",
                "30 days validity • No Free Plan available"
            )
        ),
        MusicGeneratorPlan(
            id = MUSIC_PLAN_ULTRA,
            name = "Music Ultra",
            priceInr = 1999,
            durationDays = 30,
            maxSecondsPerSong = 600,
            dailyLimitSeconds = 2400,
            badgeLabel = "10 min songs",
            benefits = listOf(
                "Up to 10 min songs per track",
                "40 min daily music synthesis allowance",
                "30 days validity • Studio stems ready"
            )
        )
    )

    fun getTool(toolId: String): ChhotuToolSpec =
        tools.firstOrNull { it.id == toolId } ?: tools.first()

    fun getVideoPlan(planId: String): VideoGeneratorPlan =
        videoPlans.firstOrNull { it.id == planId } ?: videoPlans.first()

    fun getMusicPlan(planId: String): MusicGeneratorPlan? =
        musicPlans.firstOrNull { it.id == planId }

    fun isToolDisabled(settings: PlatformSettingsEntity, toolId: String): Boolean {
        return settings.disabledToolsCsv
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .contains(toolId)
    }

    fun evaluateVideoAllowance(
        state: ChhotuSubscriptionStateEntity,
        requestedSeconds: Int,
        nowMs: Long = System.currentTimeMillis()
    ): PlanAllowanceResult {
        val activePlan = if (!getVideoPlan(state.videoPlanId).isFree &&
            state.videoPlanExpiresAtMs > 0L &&
            nowMs > state.videoPlanExpiresAtMs
        ) {
            getVideoPlan(VIDEO_PLAN_FREE)
        } else {
            getVideoPlan(state.videoPlanId)
        }
        val remaining = (activePlan.dailyLimitSeconds - state.videoSecondsUsedToday).coerceAtLeast(0)
        if (requestedSeconds <= 0) {
            return PlanAllowanceResult(false, "Select a duration of at least 1 second.", remaining)
        }
        if (requestedSeconds > activePlan.maxSecondsPerVideo) {
            return PlanAllowanceResult(
                false,
                "${activePlan.name} allows max ${activePlan.perVideoLabel}. Upgrade plan for longer videos.",
                remaining
            )
        }
        if (requestedSeconds > remaining) {
            return PlanAllowanceResult(
                false,
                "Daily limit reached on ${activePlan.name} ($remaining sec remaining today).",
                remaining
            )
        }
        return PlanAllowanceResult(true, "Within ${activePlan.name} allowance", remaining)
    }

    fun evaluateMusicAllowance(
        state: ChhotuSubscriptionStateEntity,
        requestedSeconds: Int,
        nowMs: Long = System.currentTimeMillis()
    ): PlanAllowanceResult {
        val plan = getMusicPlan(state.musicPlanId)
        val isExpired = state.musicPlanExpiresAtMs in 1..nowMs
        if (plan == null || isExpired) {
            return PlanAllowanceResult(
                false,
                "Music Generator has No Free Plan. Upgrade to Music Premium (₹999) or Music Ultra (₹1,999).",
                0
            )
        }
        val remaining = (plan.dailyLimitSeconds - state.musicSecondsUsedToday).coerceAtLeast(0)
        if (requestedSeconds <= 0) {
            return PlanAllowanceResult(false, "Select a song duration above 0 seconds.", remaining)
        }
        if (requestedSeconds > plan.maxSecondsPerSong) {
            return PlanAllowanceResult(
                false,
                "${plan.name} supports up to ${plan.badgeLabel}. Upgrade to Ultra for 10 min songs.",
                remaining
            )
        }
        if (requestedSeconds > remaining) {
            return PlanAllowanceResult(
                false,
                "Daily music allowance reached on ${plan.name} ($remaining sec remaining today).",
                remaining
            )
        }
        return PlanAllowanceResult(true, "Within ${plan.name} allowance", remaining)
    }
}
