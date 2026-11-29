package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.chhotuai.AiApiSettingsState
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.LotusCoral
import com.example.ui.theme.SaffronFlame

/**
 * Admin-only OpenAI API Key management & connection-test card.
 * - Never displays or receives the raw saved API key (shows only masked preview).
 * - Immediately clears local input text after saving to the backend encrypted vault.
 */
@Composable
fun AdminAiApiSettingsCard(
    isAdmin: Boolean,
    apiState: AiApiSettingsState,
    isTesting: Boolean,
    onSaveKey: (rawKey: String, onSuccessClear: () -> Unit) -> Unit,
    onTestConnection: (candidateKeyOrNull: String?) -> Unit,
    onClearKey: () -> Unit,
    darkOwnerStyle: Boolean = false
) {
    if (!isAdmin) return

    var keyInput by remember { mutableStateOf("") }
    var revealTypedInput by remember { mutableStateOf(false) }
    var confirmRemoveDialog by remember { mutableStateOf(false) }

    val containerColor = if (darkOwnerStyle) Color(0xFF151823) else MaterialTheme.colorScheme.surface
    val primaryTextColor = if (darkOwnerStyle) Color.White else MaterialTheme.colorScheme.onSurface
    val mutedTextColor = if (darkOwnerStyle) Color(0xFFA0A5B8) else MaterialTheme.colorScheme.onSurfaceVariant
    val borderStroke = BorderStroke(
        width = 1.dp,
        color = if (apiState.isConfigured) EmeraldVerified.copy(alpha = 0.45f) else SaffronFlame.copy(alpha = 0.45f)
    )

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = borderStroke,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_ai_api_settings_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Key, contentDescription = null, tint = SaffronFlame)
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AI API Settings (OpenAI)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = primaryTextColor
                    )
                    Text(
                        text = "Admin-only • Encrypted backend vault",
                        style = MaterialTheme.typography.labelSmall,
                        color = mutedTextColor
                    )
                }
                val statusColor = if (apiState.isConfigured) EmeraldVerified else AmberGold
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = statusColor.copy(alpha = 0.16f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (apiState.isConfigured) "CONFIGURED" else "NOT SET",
                            color = statusColor,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (darkOwnerStyle) Color(0xFF0E1016) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Source: ${apiState.sourceLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = primaryTextColor
                    )
                    Text(
                        text = if (apiState.maskedKeyPreview.isNotBlank()) {
                            "Stored Key: ${apiState.maskedKeyPreview} (never exposed publicly)"
                        } else {
                            "No OpenAI key active. Built-in Chhotu AI continues normally."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = mutedTextColor
                    )
                }
            }

            if (apiState.lastTestSuccess != null && apiState.lastTestMessage.isNotBlank()) {
                val testOk = apiState.lastTestSuccess
                val bannerColor = if (testOk) EmeraldVerified else LotusCoral
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = bannerColor.copy(alpha = 0.14f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_ai_test_status_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (testOk) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                            contentDescription = null,
                            tint = bannerColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = apiState.lastTestMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = bannerColor,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            OutlinedTextField(
                value = keyInput,
                onValueChange = { keyInput = it },
                label = {
                    Text(
                        if (apiState.hasAdminOverrideKey) "Replace OpenAI API Key" else "Add OpenAI API Key",
                        color = mutedTextColor
                    )
                },
                placeholder = { Text("sk-...", color = mutedTextColor.copy(alpha = 0.7f)) },
                singleLine = true,
                visualTransformation = if (revealTypedInput) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    autoCorrect = false
                ),
                trailingIcon = {
                    IconButton(onClick = { revealTypedInput = !revealTypedInput }) {
                        Icon(
                            imageVector = if (revealTypedInput) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = if (revealTypedInput) "Hide entered key" else "Show entered key",
                            tint = mutedTextColor
                        )
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = primaryTextColor,
                    unfocusedTextColor = primaryTextColor,
                    focusedBorderColor = SaffronFlame,
                    unfocusedBorderColor = if (darkOwnerStyle) Color(0xFF2D3244) else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_ai_api_key_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val toSave = keyInput.trim()
                        onSaveKey(toSave) {
                            keyInput = ""
                            revealTypedInput = false
                        }
                    },
                    enabled = keyInput.isNotBlank() && !isTesting,
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronFlame),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_ai_save_key_btn")
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (apiState.hasAdminOverrideKey) "Update Key" else "Save Key",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = {
                        val candidate = keyInput.trim().takeIf { it.isNotEmpty() }
                        onTestConnection(candidate)
                    },
                    enabled = !isTesting && (keyInput.isNotBlank() || apiState.isConfigured),
                    border = BorderStroke(1.dp, EmeraldVerified.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("admin_ai_test_conn_btn")
                ) {
                    if (isTesting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = EmeraldVerified
                        )
                    } else {
                        Icon(
                            Icons.Filled.NetworkCheck,
                            contentDescription = null,
                            tint = EmeraldVerified,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isTesting) "Testing..." else "Test Connection",
                        color = EmeraldVerified,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            if (apiState.hasAdminOverrideKey) {
                OutlinedButton(
                    onClick = { confirmRemoveDialog = true },
                    enabled = !isTesting,
                    border = BorderStroke(1.dp, LotusCoral.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_ai_clear_key_btn")
                ) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = LotusCoral, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (apiState.hasSecretsKey) "Remove Admin Key (Use Secrets Default)" else "Remove Saved API Key",
                        color = LotusCoral,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    if (confirmRemoveDialog) {
        AlertDialog(
            onDismissRequest = { confirmRemoveDialog = false },
            title = { Text("Remove Admin OpenAI Key?") },
            text = {
                Text(
                    if (apiState.hasSecretsKey) {
                        "This removes the Admin vault key and reverts Chhotu AI to the AI Studio Secrets key."
                    } else {
                        "This removes the OpenAI API key from the encrypted backend vault. Built-in Chhotu AI will remain active."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmRemoveDialog = false
                        onClearKey()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LotusCoral)
                ) {
                    Text("Remove", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmRemoveDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
