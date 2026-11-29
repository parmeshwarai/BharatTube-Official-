package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.chhotuai.CheckStatus
import com.example.chhotuai.SystemHealthSnapshot
import com.example.data.model.BharatTubeCatalog
import com.example.data.model.ChhotuCatalog
import com.example.data.model.ChhotuSubscriptionStateEntity
import com.example.data.model.PlatformSettingsEntity
import com.example.data.model.UserProfileEntity
import com.example.ui.components.chhotuToolVisual
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ChhotuNavyBorder
import com.example.ui.theme.ChhotuNavyCard
import com.example.ui.theme.ChhotuNavyDeep
import com.example.ui.theme.ChhotuNavySurface
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.LotusCoral
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonBlueGlow
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChhotuToolWorkspaceScreen(
    toolId: String,
    user: UserProfileEntity?,
    settings: PlatformSettingsEntity,
    subscriptionState: ChhotuSubscriptionStateEntity,
    healthSnapshot: SystemHealthSnapshot?,
    isBusy: Boolean,
    defaultLanguage: String,
    onBack: () -> Unit,
    onOpenFullChat: () -> Unit,
    onOpenPlans: () -> Unit,
    onOpenAdminCenter: () -> Unit,
    onRunTextPrompt: (prompt: String, lang: String, attachName: String, attachUri: String, attachType: String) -> Unit,
    onRunImageGen: (prompt: String, onResult: (Result<String>) -> Unit) -> Unit,
    onRunImageUnderstanding: (imageUri: String, question: String, lang: String, onResult: (Result<String>) -> Unit) -> Unit,
    onAttemptVideoOrMusic: (isMusic: Boolean, durationSec: Int, onResult: (Result<String>) -> Unit) -> Unit,
    onRunSystemCheck: () -> Unit,
    onReadDocSnippet: (String) -> String,
    onShowSnackbar: (String) -> Unit
) {
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val tool = remember(toolId) { ChhotuCatalog.getTool(toolId) }
    val visual = remember(toolId) { chhotuToolVisual(toolId) }
    val isDisabledByAdmin = ChhotuCatalog.isToolDisabled(settings, tool.id)
    val openAiConfigured = healthSnapshot?.backendState?.openAiConfigured == true

    var selectedLang by remember(defaultLanguage) { mutableStateOf(if (defaultLanguage == "hi") "hi" else "en") }
    var promptInput by remember { mutableStateOf("") }
    var targetTransLang by remember { mutableStateOf("English") }
    var resultText by remember { mutableStateOf("") }
    var errorOrStatusBanner by remember { mutableStateOf("") }
    var generatedImageUrl by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf("") }
    var attachedDocName by remember { mutableStateOf("") }
    var attachedDocUri by remember { mutableStateOf("") }
    var mediaDurationSec by remember { mutableFloatStateOf(10f) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri.toString()
            errorOrStatusBanner = ""
        }
    }

    val docPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            attachedDocUri = uri.toString()
            attachedDocName = uri.lastPathSegment?.substringAfterLast('/') ?: "Document"
            val preview = onReadDocSnippet(attachedDocUri)
            if (preview.isNotBlank() && promptInput.isBlank()) {
                promptInput = "Summarize this document:\n$preview"
            }
        }
    }

    Scaffold(
        containerColor = ChhotuNavyDeep,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ChhotuNavySurface),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Brush.linearGradient(listOf(visual.gradientStart, visual.gradientEnd))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(visual.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(tool.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(tool.hindiLabel, style = MaterialTheme.typography.labelSmall, color = NeonBlue)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = onOpenFullChat, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Open Full Chat", tint = NeonBlue)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Tool Overview Banner
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = ChhotuNavyCard),
                    border = BorderStroke(1.dp, ChhotuNavyBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(tool.shortDescription, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        if (isDisabledByAdmin) {
                            Surface(color = LotusCoral.copy(alpha = 0.16f), shape = RoundedCornerShape(10.dp)) {
                                Text(
                                    text = "This tool is currently paused by the Admin.",
                                    color = LotusCoral,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        } else if (tool.isExternalNotConnected || (tool.requiresOpenAiKey && !openAiConfigured)) {
                            Surface(
                                color = AmberGold.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("tool_not_connected_banner")
                            ) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.CloudOff, contentDescription = null, tint = AmberGold, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Status: Not Connected — ${tool.notConnectedReason}",
                                        color = AmberGold,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Specialized UI per toolId
            when (tool.id) {
                "video_gen", "music_gen" -> {
                    val isMusic = tool.id == "music_gen"
                    val videoPlan = ChhotuCatalog.getVideoPlan(subscriptionState.videoPlanId)
                    val musicPlan = ChhotuCatalog.getMusicPlan(subscriptionState.musicPlanId)
                    val maxSliderSec = if (isMusic) (musicPlan?.maxSecondsPerSong ?: 60) else videoPlan.maxSecondsPerVideo
                    val dailyRemaining = if (isMusic) {
                        ((musicPlan?.dailyLimitSeconds ?: 0) - subscriptionState.musicSecondsUsedToday).coerceAtLeast(0)
                    } else {
                        (videoPlan.dailyLimitSeconds - subscriptionState.videoSecondsUsedToday).coerceAtLeast(0)
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = ChhotuNavyCard),
                            border = BorderStroke(1.dp, ChhotuNavyBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = if (isMusic) {
                                                "Active Music Plan: ${musicPlan?.name ?: "No Free Plan"}"
                                            } else {
                                                "Active Video Plan: ${videoPlan.name}"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = if (isMusic && musicPlan == null) {
                                                "Music Generator has No Free Plan • Upgrade to ₹999 or ₹1,999"
                                            } else {
                                                "Remaining today: $dailyRemaining sec • Max per clip: $maxSliderSec sec"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFFB5C7EA)
                                        )
                                    }
                                    OutlinedButton(onClick = onOpenPlans) {
                                        Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = AmberGold, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Plans", color = AmberGold)
                                    }
                                }

                                Text("Requested Duration: ${mediaDurationSec.roundToInt()} sec", color = NeonBlue, style = MaterialTheme.typography.labelLarge)
                                Slider(
                                    value = mediaDurationSec,
                                    onValueChange = { mediaDurationSec = it },
                                    valueRange = 5f..600f
                                )

                                OutlinedTextField(
                                    value = promptInput,
                                    onValueChange = { promptInput = it },
                                    label = { Text(if (isMusic) "Describe mood, instruments & tempo" else "Describe video scene") },
                                    minLines = 2,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = NeonBlue,
                                        unfocusedBorderColor = ChhotuNavyBorder
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Button(
                                    onClick = {
                                        onAttemptVideoOrMusic(isMusic, mediaDurationSec.roundToInt()) { res ->
                                            res.onSuccess { resultText = it; errorOrStatusBanner = "" }
                                            res.onFailure { errorOrStatusBanner = it.message ?: "Not Connected" }
                                        }
                                    },
                                    enabled = !isDisabledByAdmin && !isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonBlueGlow),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("media_gen_submit_btn")
                                ) {
                                    Text(if (isMusic) "Generate Music" else "Generate Video", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                "image_understanding" -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = ChhotuNavyCard),
                            border = BorderStroke(1.dp, ChhotuNavyBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Icon(Icons.Filled.Image, contentDescription = null, tint = NeonBlue)
                                    Spacer(Modifier.width(8.dp))
                                    Text(if (selectedImageUri.isBlank()) "Pick Image from Gallery" else "Change Selected Image", color = NeonBlue)
                                }
                                if (selectedImageUri.isNotBlank()) {
                                    AsyncImage(
                                        model = selectedImageUri,
                                        contentDescription = "Selected image",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(14.dp))
                                    )
                                }
                                OutlinedTextField(
                                    value = promptInput,
                                    onValueChange = { promptInput = it },
                                    label = { Text("Ask about this image") },
                                    placeholder = { Text("Describe objects, extract text, explain...") },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = NeonBlue,
                                        unfocusedBorderColor = ChhotuNavyBorder
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        onRunImageUnderstanding(selectedImageUri, promptInput.ifBlank { "Describe this image in detail." }, selectedLang) { res ->
                                            res.onSuccess { resultText = it; errorOrStatusBanner = "" }
                                            res.onFailure { errorOrStatusBanner = it.message ?: "Not Connected" }
                                        }
                                    },
                                    enabled = selectedImageUri.isNotBlank() && !isDisabledByAdmin && !isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonBlueGlow),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    if (isBusy) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                                    else Text("Analyze Image", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                "app_testing" -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = ChhotuNavyCard),
                            border = BorderStroke(1.dp, ChhotuNavyBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Live 17-Point Diagnostics", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(
                                    text = "Connected: ${healthSnapshot?.connectedCount ?: 0} • Attention: ${healthSnapshot?.degradedCount ?: 0} • Not Connected: ${healthSnapshot?.notConnectedCount ?: 0}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NeonBlue
                                )
                                Button(
                                    onClick = onRunSystemCheck,
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonBlueGlow),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Icon(Icons.Filled.Build, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(if (isBusy) "Checking..." else "Run Live System Check")
                                }
                                if (user?.isAdmin == true) {
                                    OutlinedButton(onClick = onOpenAdminCenter, modifier = Modifier.fillMaxWidth()) {
                                        Text("Open Full Admin Control Center", color = EmeraldVerified)
                                    }
                                }
                            }
                        }
                    }
                    items(healthSnapshot?.items.orEmpty()) { mod ->
                        val color = when (mod.status) {
                            CheckStatus.CONNECTED -> EmeraldVerified
                            CheckStatus.DEGRADED -> AmberGold
                            CheckStatus.NOT_CONNECTED -> NeonBlue
                            CheckStatus.ERROR -> LotusCoral
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ChhotuNavyCard,
                            border = BorderStroke(1.dp, ChhotuNavyBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(mod.moduleName, color = Color.White, fontWeight = FontWeight.SemiBold)
                                    Text(mod.detail, color = Color(0xFFA0B3D6), style = MaterialTheme.typography.bodySmall)
                                }
                                Text(mod.status.label, color = color, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                else -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = ChhotuNavyCard),
                            border = BorderStroke(1.dp, ChhotuNavyBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = selectedLang == "hi",
                                        onClick = { selectedLang = "hi" },
                                        label = { Text("हिन्दी") },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonBlueGlow, selectedLabelColor = Color.White)
                                    )
                                    FilterChip(
                                        selected = selectedLang == "en",
                                        onClick = { selectedLang = "en" },
                                        label = { Text("English") },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NeonBlueGlow, selectedLabelColor = Color.White)
                                    )
                                }

                                if (tool.id == "translation") {
                                    Text("Translate To:", color = Color(0xFFB5C7EA), style = MaterialTheme.typography.labelMedium)
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(BharatTubeCatalog.initialLanguages.take(12)) { l ->
                                            FilterChip(
                                                selected = targetTransLang == l.englishName,
                                                onClick = { targetTransLang = l.englishName },
                                                label = { Text("${l.nativeName} (${l.englishName})") }
                                            )
                                        }
                                    }
                                }

                                if (tool.id == "document_assistant") {
                                    OutlinedButton(
                                        onClick = { docPicker.launch(arrayOf("text/*", "*/*")) },
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    ) {
                                        Icon(Icons.Filled.AttachFile, contentDescription = null, tint = NeonBlue)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = if (attachedDocName.isBlank()) "Pick Document / Text File" else "Attached: $attachedDocName",
                                            color = NeonBlue
                                        )
                                    }
                                }

                                if (tool.suggestedPrompts.isNotEmpty()) {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(tool.suggestedPrompts) { suggestion ->
                                            AssistChip(
                                                onClick = { promptInput = suggestion },
                                                label = { Text(suggestion, color = Color.White, style = MaterialTheme.typography.labelSmall) },
                                                colors = AssistChipDefaults.assistChipColors(containerColor = ChhotuNavySurface)
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = promptInput,
                                    onValueChange = { promptInput = it },
                                    label = { Text("Enter prompt for ${tool.title}") },
                                    minLines = 3,
                                    maxLines = 6,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = NeonBlue,
                                        unfocusedBorderColor = ChhotuNavyBorder
                                    ),
                                    modifier = Modifier.fillMaxWidth().testTag("tool_workspace_input")
                                )

                                Button(
                                    onClick = {
                                        val finalPrompt = if (tool.id == "translation") {
                                            "Translate accurately to $targetTransLang:\n$promptInput"
                                        } else {
                                            promptInput
                                        }
                                        when (tool.id) {
                                            "image_gen" -> {
                                                onRunImageGen(finalPrompt) { res ->
                                                    res.onSuccess { url ->
                                                        generatedImageUrl = url
                                                        errorOrStatusBanner = ""
                                                    }
                                                    res.onFailure { err ->
                                                        errorOrStatusBanner = err.message ?: "Not Connected"
                                                    }
                                                }
                                            }
                                            else -> {
                                                onRunTextPrompt(
                                                    finalPrompt,
                                                    selectedLang,
                                                    attachedDocName,
                                                    attachedDocUri,
                                                    if (attachedDocUri.isNotBlank()) "DOCUMENT" else ""
                                                )
                                                onShowSnackbar("Sent to ${tool.title} • Opening chat response")
                                                onOpenFullChat()
                                            }
                                        }
                                    },
                                    enabled = promptInput.isNotBlank() && !isDisabledByAdmin && !isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonBlueGlow),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("tool_workspace_run_btn")
                                ) {
                                    if (isBusy) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                                    } else {
                                        Icon(Icons.Filled.AutoAwesome, contentDescription = null)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = if (tool.id == "image_gen") "Generate Image" else "Run ${tool.title}",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (errorOrStatusBanner.isNotBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = LotusCoral.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, LotusCoral.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth().testTag("tool_workspace_error_banner")
                    ) {
                        Text(errorOrStatusBanner, color = Color.White, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(14.dp))
                    }
                }
            }

            if (generatedImageUrl.isNotBlank()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = ChhotuNavyCard),
                        border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Generated Image (DALL·E 3)", color = NeonBlue, fontWeight = FontWeight.Bold)
                            AsyncImage(
                                model = generatedImageUrl,
                                contentDescription = "AI Generated Image",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(260.dp).clip(RoundedCornerShape(14.dp))
                            )
                        }
                    }
                }
            }

            if (resultText.isNotBlank()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = ChhotuNavyCard),
                        border = BorderStroke(1.dp, EmeraldVerified.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Result", color = EmeraldVerified, fontWeight = FontWeight.Bold)
                                IconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(resultText))
                                        onShowSnackbar("Copied to clipboard")
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy result", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                            SelectionContainer {
                                Text(resultText, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
