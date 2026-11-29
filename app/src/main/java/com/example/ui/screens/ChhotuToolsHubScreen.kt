package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.chhotuai.SystemHealthSnapshot
import com.example.data.model.ChhotuCatalog
import com.example.data.model.PlatformSettingsEntity
import com.example.ui.components.chhotuToolVisual
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ChhotuNavyBorder
import com.example.ui.theme.ChhotuNavyCard
import com.example.ui.theme.ChhotuNavyDeep
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.LotusCoral
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonBlueGlow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChhotuToolsHubScreen(
    settings: PlatformSettingsEntity,
    healthSnapshot: SystemHealthSnapshot?,
    onOpenTool: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    val openAiConfigured = healthSnapshot?.backendState?.openAiConfigured == true

    val categories = remember {
        listOf("All") + ChhotuCatalog.tools.map { it.category }.distinct()
    }

    val filteredTools = remember(searchQuery, selectedCategory) {
        ChhotuCatalog.tools.filter { tool ->
            val catOk = selectedCategory == "All" || tool.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val qOk = q.isEmpty() ||
                tool.title.lowercase().contains(q) ||
                tool.hindiLabel.lowercase().contains(q) ||
                tool.shortDescription.lowercase().contains(q)
            catOk && qOk
        }
    }

    Scaffold(
        containerColor = ChhotuNavyDeep,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    }
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.GridView, contentDescription = null, tint = NeonBlue)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "AI Tools (${ChhotuCatalog.tools.size})",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Chhotu AI Complete Toolkit",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF9FB3D8)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.size(48.dp).testTag("tools_hub_settings_btn")
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ChhotuNavyDeep)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search 14 AI tools...", color = Color(0xFF8FA4CC)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = NeonBlue) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ChhotuNavyCard,
                    unfocusedContainerColor = ChhotuNavyCard,
                    focusedBorderColor = NeonBlue,
                    unfocusedBorderColor = ChhotuNavyBorder,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("tools_hub_search")
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonBlueGlow,
                            selectedLabelColor = Color.White,
                            containerColor = ChhotuNavyCard,
                            labelColor = Color(0xFFB5C7EA)
                        )
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredTools, key = { it.id }) { tool ->
                    val visual = chhotuToolVisual(tool.id)
                    val disabled = ChhotuCatalog.isToolDisabled(settings, tool.id)
                    val notConnected = tool.isExternalNotConnected || (tool.requiresOpenAiKey && !openAiConfigured)

                    val statusText = when {
                        disabled -> "Disabled by Admin"
                        notConnected -> "Not Connected"
                        tool.requiresOpenAiKey && openAiConfigured -> "OpenAI Connected"
                        else -> "Ready"
                    }
                    val statusColor = when {
                        disabled -> LotusCoral
                        notConnected -> AmberGold
                        else -> EmeraldVerified
                    }

                    val rowBrush = if (disabled) {
                        Brush.horizontalGradient(listOf(Color(0xFF1F2937), Color(0xFF111827)))
                    } else {
                        Brush.horizontalGradient(listOf(visual.gradientStart, visual.gradientEnd))
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(rowBrush)
                            .clickable { onOpenTool(tool.id) }
                            .testTag("tool_hub_row_${tool.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(visual.icon, contentDescription = tool.title, tint = Color.White, modifier = Modifier.size(26.dp))
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = tool.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color.Black.copy(alpha = 0.36f)
                                    ) {
                                        Text(
                                            text = statusText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = statusColor,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "(${tool.hindiLabel}) • ${tool.shortDescription}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = "Open ${tool.title}",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
