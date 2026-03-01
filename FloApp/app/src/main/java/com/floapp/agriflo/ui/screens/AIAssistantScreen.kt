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
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.border
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.floapp.agriflo.ai.AITier
import com.floapp.agriflo.ui.components.LeafLoadingIndicator
import com.floapp.agriflo.ui.viewmodel.AIAssistantViewModel
import kotlinx.coroutines.launch

// ── Shared Agri Brand Colors ──────────────────────────────────────────────────
private val AgriGreen    = Color(0xFF1B5E20)   // Dark forest green
private val AgriGold     = Color(0xFFFFD600)   // Bright gold accent
private val AgriGreenL   = Color(0xFF2E7D32)   // Mid green
private val AgriSurface  = Color(0xFFE8F5E9)   // Soft green backgrounds
private val AgriTextDark = Color(0xFF1E1E1E)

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
            com.floapp.agriflo.ui.theme.BrandHeader(
                title = "Agri AI",
                subtitle = if (viewModel.isOnline) "Online · Cloud AI" else "Offline · Local AI",
                leadingIconEmoji = "🌾",
                showAvatar = false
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
                        color      = AgriGreenL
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
                                        color  = AgriGreenL,
                                        maxLines = 2
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Filled.Lightbulb,
                                        contentDescription = null,
                                        tint = AgriGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.widthIn(max = 180.dp),
                                colors = FilterChipDefaults.elevatedFilterChipColors(
                                    containerColor = AgriSurface
                                )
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
                            "Ask Agri anything",
                            style      = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Your AI farming assistant is ready.\nTap a quick question or type your own.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AgriGreenL.copy(alpha = 0.8f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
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
                                    color      = AgriSurface,
                                    shadowElevation = 1.dp
                                ) {
                                    Box(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                                        LeafLoadingIndicator(size = 26.dp, label = "Agri AI is thinking…")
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
                                "Ask Agri anything…",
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
                                    containerColor = AgriGreen,
                                    contentColor   = Color.White,
                                    disabledContainerColor = Color(0xFFE0E0E0)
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
                            focusedBorderColor   = AgriGreen,
                            unfocusedBorderColor = Color(0xFFBDBDBD),
                            cursorColor          = AgriGreen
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
            color           = if (message.isUser) AgriGreen else AgriSurface,
            shadowElevation = if (message.isUser) 3.dp else 1.dp,
            modifier        = Modifier.widthIn(max = 280.dp)
        ) {
            Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(
                    text = parseSimpleMarkdown(message.text),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (message.isUser) Color.White else AgriTextDark
                )
                message.tier?.let { tier ->
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (tier == AITier.LOCAL) "📱 Offline AI" else "☁️ Cloud AI",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (message.isUser)
                                    Color.White.copy(alpha = 0.65f)
                                else
                                    AgriTextDark.copy(alpha = 0.5f)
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
            .background(Color.White)
            .border(1.dp, AgriSurface, CircleShape),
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
            .background(AgriGreen),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.Filled.Person,
            contentDescription = null,
            tint     = Color.White,
            modifier = Modifier.size(18.dp)
        )
    }
}

// ── Markdown Parser ────────────────────────────────────────────────────────────

@Composable
fun parseSimpleMarkdown(text: String): AnnotatedString {
    return buildAnnotatedString {
        var currentIndex = 0
        // Match **bold**, *italic*, and `code`
        val pattern = Regex("(\\*\\*.*?\\*\\*|\\*[^*]+\\*|`.*?`)")
        val matches = pattern.findAll(text)

        for (match in matches) {
            append(text.substring(currentIndex, match.range.first))
            val matchText = match.value
            when {
                matchText.startsWith("**") && matchText.endsWith("**") -> {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(matchText.drop(2).dropLast(2))
                    }
                }
                matchText.startsWith("*") && matchText.endsWith("*") -> {
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                        append(matchText.drop(1).dropLast(1))
                    }
                }
                matchText.startsWith("`") && matchText.endsWith("`") -> {
                    withStyle(SpanStyle(
                        fontFamily = FontFamily.Monospace,
                        background = MaterialTheme.colorScheme.surfaceVariant,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )) {
                        append(matchText.drop(1).dropLast(1))
                    }
                }
                else -> append(matchText)
            }
            currentIndex = match.range.last + 1
        }
        append(text.substring(currentIndex, text.length))
    }
}
