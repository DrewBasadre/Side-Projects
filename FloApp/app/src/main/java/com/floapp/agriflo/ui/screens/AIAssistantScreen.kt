package com.floapp.agriflo.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.floapp.agriflo.ai.AITier
import com.floapp.agriflo.ui.components.LeafLoadingIndicator
import com.floapp.agriflo.ui.viewmodel.AIAssistantViewModel
import kotlinx.coroutines.launch

// ── Data model ─────────────────────────────────────────────────────────────────
// Kept in the same file to avoid breaking AIAssistantViewModel's import.
data class ChatMessage(val text: String, val isUser: Boolean, val tier: AITier? = null)

// ── Screen ─────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIAssistantScreen(viewModel: AIAssistantViewModel = hiltViewModel()) {
    var inputText by remember { mutableStateOf("") }
    val messages  by viewModel.messages.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val listState      = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // Quick-ask shortcuts
    val quickQuestions = listOf(
        "When should I plant rice?",
        "How do I fertilize properly?",
        "How do I identify a pest?",
        "What is my estimated profit?",
        "What crops suit my soil?",
        "How do I manage irrigation?"
    )

    // Auto-scroll to latest message
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            coroutineScope.launch { listState.animateScrollToItem(messages.size - 1) }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Avatar bubble
                        Box(
                            Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.tertiary
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🌾", style = MaterialTheme.typography.bodyLarge)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                "Flo AI",
                                style      = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (viewModel.isOnline) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.outline
                                        )
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    if (viewModel.isOnline) "Online · Cloud AI" else "Offline · Local AI",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (viewModel.isOnline) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            // ── Quick Questions — horizontally scrollable LazyRow ──────────────
            AnimatedVisibility(
                visible = messages.isEmpty(),
                enter   = fadeIn() + expandVertically(),
                exit    = fadeOut() + shrinkVertically()
            ) {
                Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp)) {
                    Text(
                        "Quick Questions",
                        style      = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color      = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding        = PaddingValues(end = 16.dp)
                    ) {
                        items(quickQuestions) { question ->
                            ElevatedFilterChip(
                                selected = false,
                                onClick  = { viewModel.sendMessage(question) },
                                label    = {
                                    Text(
                                        question,
                                        style  = MaterialTheme.typography.bodySmall,
                                        maxLines = 2
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Filled.Lightbulb,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.widthIn(max = 180.dp)
                            )
                        }
                    }
                }
            }

            // ── Welcome hint when empty ───────────────────────────────────────
            AnimatedVisibility(visible = messages.isEmpty()) {
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("🌾", style = MaterialTheme.typography.displayMedium)
                        Text(
                            "Ask Flo anything",
                            style      = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Your AI farming assistant is ready.\nTap a quick question or type your own.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            // ── Chat message list ─────────────────────────────────────────────
            if (messages.isNotEmpty()) {
                LazyColumn(
                    state             = listState,
                    modifier          = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding    = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(messages) { message ->
                        ChatBubble(message)
                    }

                    // Typing indicator — leaf animation
                    if (isLoading) {
                        item {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment     = Alignment.CenterVertically
                            ) {
                                AiAvatar()
                                Spacer(Modifier.width(6.dp))
                                Surface(
                                    shape  = RoundedCornerShape(
                                        topStart    = 4.dp,
                                        topEnd      = 18.dp,
                                        bottomStart = 18.dp,
                                        bottomEnd   = 18.dp
                                    ),
                                    color      = MaterialTheme.colorScheme.surfaceVariant,
                                    shadowElevation = 1.dp
                                ) {
                                    Box(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                                        LeafLoadingIndicator(size = 26.dp, label = "Flo AI is thinking…")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ── Input area ────────────────────────────────────────────────────
            Surface(
                shadowElevation = 12.dp,
                color           = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value         = inputText,
                        onValueChange = { inputText = it },
                        placeholder   = {
                            Text(
                                "Ask Flo anything…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                            )
                        },
                        modifier = Modifier.weight(1f),
                        shape    = RoundedCornerShape(28.dp),  // Pill shape
                        maxLines = 4,
                        trailingIcon = {
                            // Circular send button lives inside the trailing icon slot
                            FilledIconButton(
                                onClick  = {
                                    if (inputText.isNotBlank()) {
                                        viewModel.sendMessage(inputText.trim())
                                        inputText = ""
                                    }
                                },
                                enabled  = inputText.isNotBlank() && !isLoading,
                                modifier = Modifier.size(36.dp),
                                shape    = CircleShape,
                                colors   = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor   = MaterialTheme.colorScheme.onPrimary,
                                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send",
                                    modifier           = Modifier.size(18.dp)
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor   = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    )
                }
            }
        }
    }
}

// ── Chat bubble ────────────────────────────────────────────────────────────────

@Composable
private fun ChatBubble(message: ChatMessage) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment     = Alignment.Bottom
    ) {
        if (!message.isUser) {
            AiAvatar()
            Spacer(Modifier.width(6.dp))
        }

        Surface(
            shape = RoundedCornerShape(
                topStart    = if (message.isUser) 18.dp else 4.dp,
                topEnd      = if (message.isUser) 4.dp  else 18.dp,
                bottomStart = 18.dp,
                bottomEnd   = 18.dp
            ),
            color           = if (message.isUser)
                                  MaterialTheme.colorScheme.primary
                              else
                                  MaterialTheme.colorScheme.surfaceVariant,
            shadowElevation = if (message.isUser) 3.dp else 1.dp,
            modifier        = Modifier.widthIn(max = 280.dp)
        ) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(
                    message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (message.isUser) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurface
                )
                message.tier?.let { tier ->
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (tier == AITier.LOCAL) "📱 Offline AI" else "☁️ Cloud AI",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (message.isUser)
                                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.65f)
                                else
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                    )
                }
            }
        }

        if (message.isUser) {
            Spacer(Modifier.width(6.dp))
            UserAvatar()
        }
    }
}

// ── Avatar helpers ─────────────────────────────────────────────────────────────

@Composable
private fun AiAvatar() {
    Box(
        Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text("🌾", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun UserAvatar() {
    Box(
        Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.Filled.Person,
            contentDescription = null,
            tint     = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(18.dp)
        )
    }
}
