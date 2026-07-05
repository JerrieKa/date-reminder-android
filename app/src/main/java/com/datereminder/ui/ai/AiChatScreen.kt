package com.datereminder.ui.ai

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.datereminder.ui.theme.AppTheme

@Composable
fun AiChatScreen(
    onBack: () -> Unit,
    viewModel: AiChatViewModel
) {
    val state by viewModel.state.collectAsState()
    val colors = AppTheme.colors
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        viewModel.init()
    }

    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.size)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.pageBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.cardBg)
                .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, "Back", tint = colors.text)
            }
            Text(
                "AI Assistant",
                fontSize = 18.sp,
                fontWeight = FontWeight.Semibold,
                color = colors.text
            )
        }

        if (state.messages.isEmpty() && !state.isLoading) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("\uD83E\uDD16", fontSize = 48.sp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Hi! I'm your AI assistant.",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.text
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "I can help you add and find dates.",
                        fontSize = 14.sp,
                        color = colors.textSecondary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Try: \"Add mom's birthday on July 4th\"",
                        fontSize = 13.sp,
                        color = colors.textSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                state = listState
            ) {
                items(state.messages) { msg ->
                    ChatBubble(message = msg)
                }

                if (state.isLoading) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Card(
                                shape = RoundedCornerShape(4.dp, 16.dp, 16.dp, 16.dp),
                                colors = CardDefaults.cardColors(containerColor = colors.cardBg)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = colors.textSecondary
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("Thinking...", fontSize = 13.sp, color = colors.textSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.cardBg)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = state.inputText,
                onValueChange = { viewModel.setInputText(it) },
                placeholder = { Text("Ask me anything...") },
                singleLine = true,
                enabled = !state.isLoading,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.border,
                    cursorColor = colors.primary
                )
            )
            Spacer(Modifier.width(4.dp))
            IconButton(
                onClick = { viewModel.sendMessage() },
                enabled = state.inputText.isNotBlank() && !state.isLoading
            ) {
                Icon(
                    Icons.Default.Send, "Send",
                    tint = if (state.inputText.isNotBlank() && !state.isLoading) colors.primary
                    else colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    val colors = AppTheme.colors
    val isUser = message.role == "user"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Card(
            shape = if (isUser) RoundedCornerShape(16.dp, 4.dp, 16.dp, 16.dp)
            else RoundedCornerShape(4.dp, 16.dp, 16.dp, 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isUser) colors.primaryBtn else colors.cardBg
            ),
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {
            Text(
                text = message.content,
                color = if (isUser) Color.White else colors.text,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}
