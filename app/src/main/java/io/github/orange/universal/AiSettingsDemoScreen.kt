package io.github.orange.universal

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

private data class DemoMessage(val text: String, val fromUser: Boolean)

@Composable
fun AiSettingsDemoScreen() {
    var page by remember { mutableStateOf("chat") }
    var prompt by remember { mutableStateOf("") }
    var provider by remember { mutableStateOf("OpenAI") }
    var model by remember { mutableStateOf("GPT-4.1") }
    var agentMode by remember { mutableStateOf(true) }
    var permission by remember { mutableStateOf("Ask before changes") }
    var notice by remember { mutableStateOf("") }
    val messages = remember {
        mutableStateListOf(
            DemoMessage("Hi! I'm Xed AI. I can help you understand, write and improve code. What are we working on?", false)
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                Text("✦", modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.titleLarge)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Xed AI", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Coding assistant · Demo workspace", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = { page = if (page == "settings") "chat" else "settings" }) {
                Text(if (page == "settings") "Chat" else "Settings")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = page == "chat", onClick = { page = "chat" }, label = { Text("Agent chat") })
            FilterChip(selected = page == "settings", onClick = { page = "settings" }, label = { Text("Configuration") })
        }
        if (page == "settings") {
            AiDemoSettings(
                modifier = Modifier.weight(1f),
                provider = provider,
                onProvider = { provider = it },
                model = model,
                onModel = { model = it },
                agentMode = agentMode,
                onAgentMode = { agentMode = it },
                permission = permission,
                onPermission = { permission = it },
                notice = notice,
                onNotice = { notice = it }
            )
        } else {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("New conversation", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("$provider · $model", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = {
                        messages.clear()
                        messages.add(DemoMessage("New chat started. What would you like to build?", false))
                        notice = "Started a new demo conversation."
                    }) { Text("+ New") }
                    TextButton(onClick = { notice = "Conversation history is a visual demo in this build." }) { Text("History") }
                }
                Divider()
                if (messages.size == 1 && !messages.first().fromUser) {
                    Column(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("✦", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        Text("What can I help you build?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Text("Ask about your code or choose a starting point.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(18.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Explain this project", "Find and fix a bug", "Create a new feature", "Review my code").forEach { idea ->
                                AssistChip(onClick = { prompt = idea }, label = { Text(idea) })
                            }
                        }
                    }
                } else {
                    LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(messages) { message -> MessageBubble(message) }
                        item {
                            if (!messages.last().fromUser) {
                                ToolActivityCard()
                            }
                        }
                    }
                }
                if (notice.isNotBlank()) {
                    Text(notice, color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.labelSmall)
                }
                if (agentMode) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("✦ Agent mode", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                        Text("·", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Plan and use tools (demo)", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                    }
                }
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Message Xed AI…") },
                    minLines = 2,
                    maxLines = 5,
                    shape = RoundedCornerShape(20.dp),
                    trailingIcon = {
                        TextButton(
                            onClick = {
                                val text = prompt.trim()
                                if (text.isNotEmpty()) {
                                    messages.add(DemoMessage(text, true))
                                    messages.add(DemoMessage("This is a UI demonstration. Your prompt was received locally, but no AI provider is connected yet. In the full version, I would inspect the project context, explain the plan, and ask permission before applying file changes.", false))
                                    prompt = ""
                                    notice = "Demo response generated locally — no network request was made."
                                }
                            },
                            enabled = prompt.isNotBlank()
                        ) { Text("Send ↑") }
                    }
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { notice = "File attachment is not connected in the UI demo." }) { Text("＋ Attach file") }
                    Spacer(Modifier.weight(1f))
                    Text("Enter to send · Demo only", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Text(
            "Prototype only · No API calls, file edits or real agent actions",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MessageBubble(message: DemoMessage) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start) {
        Card(
            modifier = Modifier.fillMaxWidth(if (message.fromUser) 0.88f else 1f),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (message.fromUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(if (message.fromUser) "You" else "✦ Xed AI", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Text(message.text, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun ToolActivityCard() {
    var activityNotice by remember { mutableStateOf("") }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Agent activity · Preview", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("✓", color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text("Inspect project files", style = MaterialTheme.typography.bodySmall)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("◷", color = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.width(8.dp))
                Text("Prepare a change plan", style = MaterialTheme.typography.bodySmall)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { activityNotice = "Demo approval recorded. No files were changed." }) { Text("Approve") }
                TextButton(onClick = { activityNotice = "Diff preview is a visual placeholder in this demo." }) { Text("Review diff") }
            }
            if (activityNotice.isNotBlank()) Text(activityNotice, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            Text("Sample activity only; these actions do not execute.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AiDemoSettings(
    modifier: Modifier = Modifier,
    provider: String,
    onProvider: (String) -> Unit,
    model: String,
    onModel: (String) -> Unit,
    agentMode: Boolean,
    onAgentMode: (Boolean) -> Unit,
    permission: String,
    onPermission: (String) -> Unit,
    notice: String,
    onNotice: (String) -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsGroup("Provider & model", "Choose which AI service the future agent will use.") {
            OutlinedTextField(value = provider, onValueChange = onProvider, modifier = Modifier.fillMaxWidth(), label = { Text("Provider") }, singleLine = true)
            OutlinedTextField(value = model, onValueChange = onModel, modifier = Modifier.fillMaxWidth(), label = { Text("Model") }, singleLine = true)
            OutlinedTextField(value = "", onValueChange = {}, modifier = Modifier.fillMaxWidth(), label = { Text("API key · visual placeholder") }, singleLine = true, readOnly = true)
        }
        SettingsGroup("Agent behavior", "Control how the coding agent should work.") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Agent mode", fontWeight = FontWeight.Medium)
                    Text("Enable multi-step planning and tool workflow.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = agentMode, onCheckedChange = onAgentMode)
            }
            Divider()
            Text("Permission mode", fontWeight = FontWeight.Medium)
            listOf("Ask before changes", "Read-only", "Allow workspace edits").forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { onPermission(item) }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (permission == item) "◉" else "○", color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Text(item, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        SettingsGroup("System prompt", "Set the assistant's default behavior.") {
            var systemPrompt by remember { mutableStateOf("You are a helpful coding assistant. Explain changes and preserve the project's existing conventions.") }
            OutlinedTextField(value = systemPrompt, onValueChange = { systemPrompt = it }, modifier = Modifier.fillMaxWidth(), minLines = 3, label = { Text("Custom instructions") })
        }
        SettingsGroup("Tools & context", "Preview of planned agent capabilities.") {
            listOf("Read project files", "Search in workspace", "Create and edit files", "Run build / tests", "Show diff before applying").forEach {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("✓", color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Text(it, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        SettingsGroup("Memory", "Conversation memory controls will be implemented later.") {
            Text("Remember project preferences", style = MaterialTheme.typography.bodyMedium)
            Text("Demo setting · not saved", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (notice.isNotBlank()) Text(notice, color = MaterialTheme.colorScheme.secondary)
        Button(onClick = { onNotice("Demo settings updated in the current screen only.") }, modifier = Modifier.fillMaxWidth()) {
            Text("Save demo settings")
        }
    }
}

@Composable
private fun SettingsGroup(title: String, description: String, content: @Composable () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            content()
        }
    }
}
