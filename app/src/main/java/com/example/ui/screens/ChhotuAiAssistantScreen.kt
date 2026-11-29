package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.R
import com.example.chhotuai.ChhotuAiBackendClient
import com.example.chhotuai.SystemHealthSnapshot
import com.example.data.model.ChhotuChatMessageEntity
import com.example.data.model.ChhotuChatSessionEntity
import com.example.data.model.PlatformSettingsEntity
import com.example.data.model.UserProfileEntity
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ChhotuNavyBorder
import com.example.ui.theme.ChhotuNavyCard
import com.example.ui.theme.ChhotuNavyDeep
import com.example.ui.theme.ChhotuNavySurface
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.LotusCoral
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonBlueGlow
import com.example.ui.theme.NeonMint
import com.example.ui.theme.SaffronFlame
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChhotuAiAssistantScreen(
    user: UserProfileEntity?,
    settings: PlatformSettingsEntity,
    messages: List<ChhotuChatMessageEntity>,
    healthSnapshot: SystemHealthSnapshot?,
    isBusy: Boolean,
    defaultLanguage: String,
    onBack: () -> Unit,
    onOpenAdminControlCenter: () -> Unit,
    onSendMessage: (String, String) -> Unit,
    onClearHistory: () -> Unit,
    onShowSnackbar: (String) -> Unit,
    sessions: List<ChhotuChatSessionEntity> = emptyList(),
    activeSessionId: String? = null,
    memoryEnabled: Boolean = true,
    autoVoiceReplyDefault: Boolean = false,
    onSelectSession: (String) -> Unit = {},
    onStartNewChat: () -> Unit = {},
    onSendRichMessage: ((text: String, lang: String, attachName: String, attachUri: String, attachType: String) -> Unit)? = null,
    onRegenerateMessage: ((assistantMessageId: String, lang: String) -> Unit)? = null,
    onEditAndRegenerate: ((userMessageId: String, newText: String, lang: String) -> Unit)? = null,
    onAnalyzeImageWithVision: ((imageUri: String, question: String, lang: String, onDone: (String) -> Unit) -> Unit)? = null,
    onOpenMemoryManager: () -> Unit = {},
    showBackButton: Boolean = true
) {
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    var selectedLang by remember(defaultLanguage) {
        mutableStateOf(if (defaultLanguage == "hi") "hi" else "en")
    }
    var inputText by remember { mutableStateOf("") }
    var autoSpeakReplies by remember(autoVoiceReplyDefault) { mutableStateOf(autoVoiceReplyDefault) }
    var isListening by remember { mutableStateOf(false) }
    var ttsReady by remember { mutableStateOf(false) }
    var lastSpokenId by remember { mutableStateOf<String?>(null) }

    var pendingAttachmentName by remember { mutableStateOf("") }
    var pendingAttachmentUri by remember { mutableStateOf("") }
    var pendingAttachmentType by remember { mutableStateOf("") } // "IMAGE" | "DOCUMENT"
    var editingUserMessage by remember { mutableStateOf<ChhotuChatMessageEntity?>(null) }
    var editedText by remember { mutableStateOf("") }
    var showSessionDropdown by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val activeSession = remember(sessions, activeSessionId) {
        sessions.firstOrNull { it.id == activeSessionId } ?: sessions.firstOrNull()
    }

    val tts = remember {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context.applicationContext) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
        }
        instance
    }

    val speakText: (String, String) -> Unit = { text, lang ->
        if (ttsReady) {
            val locale = Locale.forLanguageTag(if (lang == "hi") "hi-IN" else "en-IN")
            tts.language = locale
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "chhotu_${System.currentTimeMillis()}")
        }
    }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { tts.stop(); tts.shutdown() }
            runCatching { speechRecognizer?.destroy() }
        }
    }

    val dispatchUserPrompt: (String) -> Unit = { raw ->
        val clean = raw.trim()
        if (clean.isNotEmpty()) {
            val aName = pendingAttachmentName
            val aUri = pendingAttachmentUri
            val aType = pendingAttachmentType
            pendingAttachmentName = ""
            pendingAttachmentUri = ""
            pendingAttachmentType = ""
            if (aType == "IMAGE" && aUri.isNotBlank() && onAnalyzeImageWithVision != null) {
                onAnalyzeImageWithVision(aUri, clean, selectedLang) { visionReply ->
                    if (onSendRichMessage != null) {
                        onSendRichMessage(
                            "$clean\n\n[Image Vision Result]\n$visionReply",
                            selectedLang,
                            aName,
                            aUri,
                            aType
                        )
                    } else {
                        onSendMessage(clean, selectedLang)
                    }
                }
            } else if (onSendRichMessage != null) {
                onSendRichMessage(clean, selectedLang, aName, aUri, aType)
            } else {
                onSendMessage(clean, selectedLang)
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            pendingAttachmentUri = uri.toString()
            pendingAttachmentName = uri.lastPathSegment?.substringAfterLast('/') ?: "Selected Photo"
            pendingAttachmentType = "IMAGE"
            onShowSnackbar("Photo attached! Ask anything about this image.")
        }
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            pendingAttachmentUri = uri.toString()
            pendingAttachmentName = uri.lastPathSegment?.substringAfterLast('/') ?: "Attached File"
            pendingAttachmentType = "DOCUMENT"
            onShowSnackbar("Document attached: $pendingAttachmentName")
        }
    }

    val startVoiceInput: () -> Unit = {
        val recognizer = speechRecognizer
        if (recognizer == null) {
            onShowSnackbar("Speech recognition service is not available on this device.")
        } else {
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) { isListening = true }
                override fun onBeginningOfSpeech() { isListening = true }
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() { isListening = false }
                override fun onError(error: Int) {
                    isListening = false
                    onShowSnackbar("Voice input did not detect speech. Please try again or type.")
                }
                override fun onResults(results: Bundle?) {
                    isListening = false
                    val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                    if (!spoken.isNullOrBlank()) {
                        dispatchUserPrompt(spoken)
                    }
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                val speechLocale = if (selectedLang == "hi") "hi-IN" else "en-IN"
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, speechLocale)
                putExtra(RecognizerIntent.EXTRA_PROMPT, if (selectedLang == "hi") "Chhotu AI से बोलकर पूछें..." else "Speak to Chhotu AI...")
            }
            runCatching {
                isListening = true
                recognizer.startListening(intent)
            }.onFailure {
                isListening = false
                onShowSnackbar("Could not start voice recognition: ${it.message}")
            }
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceInput()
        } else {
            onShowSnackbar("Microphone permission denied. Voice input requires RECORD_AUDIO permission.")
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
            val newest = messages.last()
            if (autoSpeakReplies && newest.role == "CHHOTU_AI" && newest.id != lastSpokenId) {
                lastSpokenId = newest.id
                speakText(newest.text, newest.languageCode)
            }
        }
    }

    val openAiConnected = healthSnapshot?.backendState?.openAiConfigured == true

    Scaffold(
        containerColor = ChhotuNavyDeep,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ChhotuNavySurface),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable(enabled = sessions.isNotEmpty()) {
                            showSessionDropdown = true
                        }
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_chhotu_robot_mascot),
                            contentDescription = "Chhotu AI",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(34.dp).clip(CircleShape)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f, fill = false)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = activeSession?.title ?: "Chat with Chhotu AI",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 175.dp)
                                )
                                if (sessions.isNotEmpty()) {
                                    Icon(Icons.Filled.ExpandMore, contentDescription = "Switch chat", tint = NeonBlue, modifier = Modifier.size(18.dp))
                                }
                            }
                            Text(
                                text = when {
                                    !settings.chhotuAiEnabled -> "Paused by Admin"
                                    openAiConnected && settings.openAiProviderEnabled -> "OpenAI ChatGPT + Chhotu AI"
                                    else -> "Built-in Chhotu AI Active"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (!settings.chhotuAiEnabled) LotusCoral else NeonMint,
                                maxLines = 1
                            )
                        }

                        DropdownMenu(
                            expanded = showSessionDropdown,
                            onDismissRequest = { showSessionDropdown = false }
                        ) {
                            sessions.take(10).forEach { s ->
                                DropdownMenuItem(
                                    text = { Text(s.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    onClick = {
                                        showSessionDropdown = false
                                        onSelectSession(s.id)
                                    }
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = onStartNewChat,
                        modifier = Modifier.size(48.dp).testTag("chhotu_new_chat_button")
                    ) {
                        Icon(Icons.Filled.AddComment, contentDescription = "New Chat", tint = NeonBlue)
                    }
                    IconButton(
                        onClick = {
                            autoSpeakReplies = !autoSpeakReplies
                            if (!autoSpeakReplies) runCatching { tts.stop() }
                        },
                        modifier = Modifier.size(48.dp).testTag("chhotu_tts_toggle")
                    ) {
                        Icon(
                            imageVector = if (autoSpeakReplies) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = "Toggle Auto Voice Reply",
                            tint = if (autoSpeakReplies) NeonBlue else Color(0xFF93A7CE)
                        )
                    }
                    if (user?.isAdmin == true) {
                        IconButton(
                            onClick = onOpenAdminControlCenter,
                            modifier = Modifier.size(48.dp).testTag("chhotu_open_admin_center")
                        ) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = "Chhotu AI Control Center", tint = EmeraldVerified)
                        }
                    }
                    IconButton(onClick = onClearHistory, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear Current Chat", tint = Color(0xFF93A7CE))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Language + Memory Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = selectedLang == "hi",
                    onClick = { selectedLang = "hi" },
                    label = { Text("हिन्दी") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonBlueGlow,
                        selectedLabelColor = Color.White,
                        containerColor = ChhotuNavyCard,
                        labelColor = Color(0xFFB5C7EA)
                    ),
                    modifier = Modifier.testTag("chhotu_lang_hi")
                )
                FilterChip(
                    selected = selectedLang == "en",
                    onClick = { selectedLang = "en" },
                    label = { Text("English") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonBlueGlow,
                        selectedLabelColor = Color.White,
                        containerColor = ChhotuNavyCard,
                        labelColor = Color(0xFFB5C7EA)
                    ),
                    modifier = Modifier.testTag("chhotu_lang_en")
                )
                Spacer(Modifier.weight(1f))
                Surface(
                    onClick = onOpenMemoryManager,
                    shape = RoundedCornerShape(12.dp),
                    color = if (memoryEnabled) NeonMint.copy(alpha = 0.14f) else ChhotuNavyCard,
                    border = BorderStroke(1.dp, if (memoryEnabled) NeonMint.copy(alpha = 0.45f) else ChhotuNavyBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Memory,
                            contentDescription = null,
                            tint = if (memoryEnabled) NeonMint else Color(0xFF93A7CE),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (memoryEnabled) "Memory On" else "Memory Off",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (memoryEnabled) NeonMint else Color(0xFF93A7CE),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            val quickTopics = if (selectedLang == "hi") {
                listOf("कहानी लिखो", "YouTube टाइटल", "कोडिंग मदद", "Video Script लिखो", "App System Status")
            } else {
                listOf("Write a story", "YouTube titles & tags", "Coding help", "Viral Video Script", "System Health Status")
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(quickTopics) { prompt ->
                    AssistChip(
                        onClick = { dispatchUserPrompt(prompt) },
                        label = { Text(prompt, style = MaterialTheme.typography.labelMedium, color = Color.White) },
                        colors = AssistChipDefaults.assistChipColors(containerColor = ChhotuNavyCard),
                        border = BorderStroke(1.dp, ChhotuNavyBorder)
                    )
                }
            }

            // Message Thread
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = ChhotuNavyCard),
                            border = BorderStroke(1.dp, ChhotuNavyBorder)
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_chhotu_robot_mascot),
                                        contentDescription = "Chhotu AI",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(48.dp).clip(CircleShape)
                                    )
                                    Column {
                                        Text(
                                            text = if (selectedLang == "hi") "नमस्ते ${user?.username ?: ""}! मैं छोटू AI हूँ" else "Namaste ${user?.username ?: ""}! I am Chhotu AI",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "ChatGPT-Inspired Smart AI Assistant",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NeonBlue
                                        )
                                    }
                                }
                                Text(
                                    text = if (selectedLang == "hi") {
                                        "आप मुझसे कुछ भी पूछ सकते हैं — कहानी, सवाल, कोडिंग, दस्तावेज़ सारांश या फोटो विश्लेषण। आपकी चैट हिस्ट्री सुरक्षित रूप से केवल आपके खाते में रहती है।"
                                    } else {
                                        "Ask anything — coding, stories, YouTube scripts, document summary, or photo analysis. Your chat history stays isolated to your profile."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFB5C7EA)
                                )
                                Surface(
                                    color = if (openAiConnected) EmeraldVerified.copy(alpha = 0.14f) else AmberGold.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = if (openAiConnected) {
                                            "OpenAI + Chhotu AI: Connected securely."
                                        } else {
                                            "Built-in Chhotu AI Engine Online • Add OPENAI_API_KEY in Admin AI Settings for live GPT."
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (openAiConnected) EmeraldVerified else AmberGold,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                                if (user?.isAdmin == true) {
                                    OutlinedButton(
                                        onClick = onOpenAdminControlCenter,
                                        border = BorderStroke(1.dp, NeonMint.copy(alpha = 0.6f))
                                    ) {
                                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = NeonMint, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Open Chhotu AI Control Center", color = NeonMint)
                                    }
                                }
                            }
                        }
                    }
                }

                items(messages, key = { it.id }) { msg ->
                    val isUser = msg.role == "USER"
                    val timeLabel = remember(msg.createdAt) {
                        SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(msg.createdAt))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                    ) {
                        if (!isUser) {
                            Image(
                                painter = painterResource(id = R.drawable.img_chhotu_robot_mascot),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.padding(end = 8.dp, top = 4.dp).size(28.dp).clip(CircleShape)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(
                                topStart = 18.dp,
                                topEnd = 18.dp,
                                bottomStart = if (isUser) 18.dp else 4.dp,
                                bottomEnd = if (isUser) 4.dp else 18.dp
                            ),
                            color = when {
                                msg.sourceMode == "SECURITY_BLOCK" -> LotusCoral.copy(alpha = 0.18f)
                                isUser -> NeonBlueGlow
                                else -> ChhotuNavyCard
                            },
                            border = if (isUser) null else BorderStroke(1.dp, ChhotuNavyBorder),
                            modifier = Modifier.widthIn(max = 310.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (!isUser) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = when (msg.sourceMode) {
                                                ChhotuAiBackendClient.SOURCE_OPENAI_CHATGPT -> "Chhotu AI • ChatGPT"
                                                ChhotuAiBackendClient.SOURCE_NOT_CONNECTED -> "Chhotu AI • Not Connected"
                                                ChhotuAiBackendClient.SOURCE_IN_APP_CHHOTU -> "Chhotu AI • Built-in"
                                                "SECURITY_BLOCK" -> "Security Policy"
                                                else -> "Chhotu AI"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = when (msg.sourceMode) {
                                                "SECURITY_BLOCK" -> LotusCoral
                                                ChhotuAiBackendClient.SOURCE_NOT_CONNECTED -> AmberGold
                                                ChhotuAiBackendClient.SOURCE_OPENAI_CHATGPT -> NeonBlue
                                                else -> SaffronFlame
                                            }
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = {
                                                    clipboardManager.setText(AnnotatedString(msg.text))
                                                    onShowSnackbar(if (selectedLang == "hi") "जवाब कॉपी हो गया" else "Response copied")
                                                },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy reply", modifier = Modifier.size(15.dp), tint = Color(0xFFB5C7EA))
                                            }
                                            IconButton(
                                                onClick = { speakText(msg.text, msg.languageCode) },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Listen", modifier = Modifier.size(16.dp), tint = NeonBlue)
                                            }
                                            if (onRegenerateMessage != null && !isBusy) {
                                                IconButton(
                                                    onClick = { onRegenerateMessage(msg.id, selectedLang) },
                                                    modifier = Modifier.size(32.dp).testTag("regenerate_${msg.id}")
                                                ) {
                                                    Icon(Icons.Filled.Refresh, contentDescription = "Regenerate reply", modifier = Modifier.size(16.dp), tint = NeonMint)
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    if (msg.attachmentName.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color.Black.copy(alpha = 0.25f)
                                        ) {
                                            Column(modifier = Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                if (msg.attachmentType == "IMAGE" && msg.attachmentUri.isNotBlank()) {
                                                    AsyncImage(
                                                        model = msg.attachmentUri,
                                                        contentDescription = msg.attachmentName,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(6.dp))
                                                    )
                                                }
                                                Text(
                                                    text = "📎 ${msg.attachmentName}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                }

                                SelectionContainer {
                                    Text(
                                        text = msg.text,
                                        color = Color.White,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (msg.isEdited) "$timeLabel • Edited" else timeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.72f)
                                    )
                                    if (isUser && onEditAndRegenerate != null && !isBusy) {
                                        IconButton(
                                            onClick = {
                                                editingUserMessage = msg
                                                editedText = msg.text
                                            },
                                            modifier = Modifier.size(28.dp).testTag("edit_msg_${msg.id}")
                                        ) {
                                            Icon(Icons.Filled.Edit, contentDescription = "Edit & Regenerate", tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (isBusy) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = NeonBlue)
                            Text("Chhotu AI सोच रहा है...", style = MaterialTheme.typography.bodySmall, color = Color(0xFFB5C7EA))
                        }
                    }
                }
            }

            if (isListening) {
                Surface(color = NeonBlueGlow.copy(alpha = 0.20f), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = NeonBlue)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (selectedLang == "hi") "सुन रहा हूँ... हिन्दी या अंग्रेज़ी में बोलें" else "Listening... Speak in Hindi or English",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonBlue
                        )
                    }
                }
            }

            if (pendingAttachmentName.isNotBlank()) {
                Surface(
                    color = ChhotuNavyCard,
                    border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (pendingAttachmentType == "IMAGE") Icons.Filled.Image else Icons.Filled.AttachFile,
                            contentDescription = null,
                            tint = NeonBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = pendingAttachmentName,
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                pendingAttachmentName = ""
                                pendingAttachmentUri = ""
                                pendingAttachmentType = ""
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Remove attachment", tint = LotusCoral, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // Input Dock: Photo Picker + File Attach + Text + Voice Mic + Send
            Surface(color = ChhotuNavySurface, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.size(44.dp).testTag("chhotu_attach_photo_btn")
                    ) {
                        Icon(Icons.Filled.Image, contentDescription = "Attach Photo for Vision AI", tint = Color(0xFFB5C7EA))
                    }

                    IconButton(
                        onClick = {
                            documentPickerLauncher.launch(arrayOf("text/*", "application/pdf", "*/*"))
                        },
                        modifier = Modifier.size(44.dp).testTag("chhotu_attach_file_btn")
                    ) {
                        Icon(Icons.Filled.AttachFile, contentDescription = "Attach Document", tint = Color(0xFFB5C7EA))
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                if (selectedLang == "hi") "अपना संदेश लिखें..." else "Ask Chhotu AI...",
                                color = Color(0xFF8FA4CC),
                                maxLines = 1
                            )
                        },
                        singleLine = false,
                        maxLines = 3,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = ChhotuNavyCard,
                            unfocusedContainerColor = ChhotuNavyCard,
                            focusedBorderColor = NeonBlue,
                            unfocusedBorderColor = ChhotuNavyBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = NeonBlue
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chhotu_chat_input")
                    )

                    FilledIconButton(
                        onClick = {
                            if (isListening) {
                                runCatching { speechRecognizer?.stopListening() }
                                isListening = false
                            } else {
                                val hasPerm = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasPerm) {
                                    startVoiceInput()
                                } else {
                                    audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = if (isListening) LotusCoral else ChhotuNavyCard,
                            contentColor = if (isListening) Color.White else NeonBlue
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chhotu_voice_input_button")
                    ) {
                        Icon(Icons.Filled.Mic, contentDescription = "Voice Input to Chhotu AI")
                    }

                    FilledIconButton(
                        onClick = {
                            val msg = inputText.trim()
                            if (msg.isNotEmpty()) {
                                inputText = ""
                                dispatchUserPrompt(msg)
                            }
                        },
                        enabled = inputText.isNotBlank() && !isBusy && settings.chhotuAiEnabled,
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = NeonBlueGlow),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chhotu_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send to Chhotu AI", tint = Color.White)
                    }
                }
            }
        }
    }

    editingUserMessage?.let { targetMsg ->
        AlertDialog(
            onDismissRequest = { editingUserMessage = null },
            title = { Text("Edit Message & Regenerate") },
            text = {
                OutlinedTextField(
                    value = editedText,
                    onValueChange = { editedText = it },
                    label = { Text("Update your prompt") },
                    minLines = 2,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val next = editedText.trim()
                        if (next.isNotEmpty()) {
                            onEditAndRegenerate?.invoke(targetMsg.id, next, selectedLang)
                        }
                        editingUserMessage = null
                    },
                    enabled = editedText.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonBlueGlow)
                ) { Text("Update & Regenerate") }
            },
            dismissButton = {
                TextButton(onClick = { editingUserMessage = null }) { Text("Cancel") }
            }
        )
    }
}
