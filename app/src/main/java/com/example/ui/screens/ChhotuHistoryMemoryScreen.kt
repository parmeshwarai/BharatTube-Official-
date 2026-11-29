package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ChhotuChatSessionEntity
import com.example.data.model.ChhotuMemoryEntity
import com.example.ui.theme.ChhotuNavyBorder
import com.example.ui.theme.ChhotuNavyCard
import com.example.ui.theme.ChhotuNavyDeep
import com.example.ui.theme.LotusCoral
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonBlueGlow
import com.example.ui.theme.NeonMint
import com.example.ui.theme.NeonViolet
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChhotuHistoryMemoryScreen(
    sessions: List<ChhotuChatSessionEntity>,
    memories: List<ChhotuMemoryEntity>,
    memoryEnabled: Boolean,
    onOpenSession: (String) -> Unit,
    onRenameSession: (String, String) -> Unit,
    onDeleteSession: (String) -> Unit,
    onClearAllHistory: () -> Unit,
    onToggleMemoryEnabled: (Boolean) -> Unit,
    onSaveMemory: (title: String, content: String, memoryId: String?) -> Unit,
    onDeleteMemory: (String) -> Unit,
    onClearAllMemory: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    var searchQuery by remember { mutableStateOf("") }
    var renameTarget by remember { mutableStateOf<ChhotuChatSessionEntity?>(null) }
    var renameTitle by remember { mutableStateOf("") }
    var confirmClearHistory by remember { mutableStateOf(false) }
    var confirmClearMemory by remember { mutableStateOf(false) }
    var showMemoryManagerDialog by remember { mutableStateOf(false) }
    var editingMemory by remember { mutableStateOf<ChhotuMemoryEntity?>(null) }
    var memTitleInput by remember { mutableStateOf("") }
    var memContentInput by remember { mutableStateOf("") }

    val filteredSessions = remember(sessions, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) sessions else sessions.filter { it.title.lowercase().contains(q) }
    }

    val groupedSessions = remember(filteredSessions) {
        val todayStart = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val yesterdayStart = todayStart - 86_400_000L
        linkedMapOf(
            "Today" to filteredSessions.filter { it.updatedAt >= todayStart },
            "Yesterday" to filteredSessions.filter { it.updatedAt in yesterdayStart until todayStart },
            "Earlier" to filteredSessions.filter { it.updatedAt < yesterdayStart }
        ).filterValues { it.isNotEmpty() }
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
                        Icon(Icons.Filled.History, contentDescription = null, tint = NeonBlue)
                        Spacer(Modifier.width(10.dp))
                        Text("History & Memory", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ChhotuNavyDeep)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search your chats...", color = Color(0xFF8FA4CC)) },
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
                    modifier = Modifier.fillMaxWidth().testTag("history_search_input")
                )
            }

            item {
                Text("Recent Chats (${filteredSessions.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
            }

            if (filteredSessions.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ChhotuNavyCard,
                        border = BorderStroke(1.dp, ChhotuNavyBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No chats yet. Start asking Chhotu AI to build your history!",
                            color = Color(0xFFB5C7EA),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                groupedSessions.forEach { (dateGroup, list) ->
                    item {
                        Text(dateGroup, style = MaterialTheme.typography.labelLarge, color = NeonBlue, fontWeight = FontWeight.SemiBold)
                    }
                    items(list, key = { it.id }) { session ->
                        val dateTimeLabel = remember(session.updatedAt) {
                            SimpleDateFormat("dd MMM • hh:mm a", Locale.getDefault()).format(Date(session.updatedAt))
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ChhotuNavyCard,
                            border = BorderStroke(1.dp, ChhotuNavyBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenSession(session.id) }
                                .testTag("history_session_${session.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = NeonBlue, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = session.title,
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(dateTimeLabel, color = Color(0xFF91A3C8), style = MaterialTheme.typography.labelSmall)
                                }
                                IconButton(
                                    onClick = {
                                        renameTarget = session
                                        renameTitle = session.title
                                    },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = "Rename chat", tint = Color(0xFFB5C7EA), modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { onDeleteSession(session.id) },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete chat", tint = LotusCoral, modifier = Modifier.size(18.dp))
                                }
                                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Color(0xFF91A3C8))
                            }
                        }
                    }
                }
            }

            // Memory Settings Card matching Screen 4
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = ChhotuNavyCard),
                    border = BorderStroke(1.dp, NeonViolet.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.Memory, contentDescription = null, tint = Color(0xFFE879F9), modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Memory Settings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(
                                    "आपकी पसंद और जानकारी याद रखें (${memories.size} saved)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFB5C7EA)
                                )
                            }
                            Switch(
                                checked = memoryEnabled,
                                onCheckedChange = onToggleMemoryEnabled,
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NeonBlue),
                                modifier = Modifier.testTag("history_memory_toggle")
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { showMemoryManagerDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonBlueGlow),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("history_view_memory_btn")
                            ) {
                                Text("View Memory", fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { confirmClearMemory = true },
                                enabled = memories.isNotEmpty(),
                                colors = ButtonDefaults.buttonColors(containerColor = LotusCoral),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("history_clear_memory_btn")
                            ) {
                                Text("Clear Memory", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = { confirmClearHistory = true },
                    enabled = sessions.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = LotusCoral),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("history_clear_all_btn")
                ) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Clear History", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Rename Chat") },
            text = {
                OutlinedTextField(
                    value = renameTitle,
                    onValueChange = { renameTitle = it },
                    label = { Text("Chat Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRenameSession(target.id, renameTitle)
                        renameTarget = null
                    },
                    enabled = renameTitle.isNotBlank()
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text("Cancel") }
            }
        )
    }

    if (confirmClearHistory) {
        AlertDialog(
            onDismissRequest = { confirmClearHistory = false },
            title = { Text("Delete All Chat History?") },
            text = { Text("This deletes all Chhotu AI chat sessions and messages for your current profile.") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllHistory()
                        confirmClearHistory = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LotusCoral)
                ) { Text("Delete All") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearHistory = false }) { Text("Cancel") }
            }
        )
    }

    if (confirmClearMemory) {
        AlertDialog(
            onDismissRequest = { confirmClearMemory = false },
            title = { Text("Clear Saved Memory?") },
            text = { Text("Chhotu AI will forget saved preferences and facts in your memory list.") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllMemory()
                        confirmClearMemory = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LotusCoral)
                ) { Text("Clear Memory") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearMemory = false }) { Text("Cancel") }
            }
        )
    }

    if (showMemoryManagerDialog) {
        AlertDialog(
            onDismissRequest = { showMemoryManagerDialog = false },
            title = { Text("Saved Memories (${memories.size})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            editingMemory = ChhotuMemoryEntity(id = "", userId = "", title = "", content = "")
                            memTitleInput = ""
                            memContentInput = ""
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Add New Memory")
                    }
                    if (memories.isEmpty()) {
                        Text("No memory notes saved yet.")
                    } else {
                        memories.forEach { mem ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(mem.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                                        Text(mem.content, style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = {
                                        editingMemory = mem
                                        memTitleInput = mem.title
                                        memContentInput = mem.content
                                    }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit memory", tint = NeonBlue, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { onDeleteMemory(mem.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete memory", tint = LotusCoral, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMemoryManagerDialog = false }) { Text("Done") }
            }
        )
    }

    editingMemory?.let { target ->
        AlertDialog(
            onDismissRequest = { editingMemory = null },
            title = { Text(if (target.id.isBlank()) "Add Memory" else "Edit Memory") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = memTitleInput,
                        onValueChange = { memTitleInput = it },
                        label = { Text("Title (e.g. Preferred Tone)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = memContentInput,
                        onValueChange = { memContentInput = it },
                        label = { Text("Memory Detail") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveMemory(memTitleInput, memContentInput, target.id.ifBlank { null })
                        editingMemory = null
                    },
                    enabled = memTitleInput.isNotBlank() && memContentInput.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonMint)
                ) { Text("Save", color = Color.Black) }
            },
            dismissButton = {
                TextButton(onClick = { editingMemory = null }) { Text("Cancel") }
            }
        )
    }
}
