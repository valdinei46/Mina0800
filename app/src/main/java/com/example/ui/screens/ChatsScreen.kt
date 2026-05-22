package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.CandidateProfile
import com.example.data.database.Message
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.DatingViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ChatsScreen(
    viewModel: DatingViewModel,
    modifier: Modifier = Modifier
) {
    val currentScreen by viewModel.currentScreen.collectAsState()

    when (val screen = currentScreen) {
        is AppScreen.ChatRoom -> {
            ChatRoomLayout(
                candidateId = screen.candidateId,
                viewModel = viewModel,
                modifier = modifier
            )
        }
        else -> {
            ConversationsListLayout(
                viewModel = viewModel,
                modifier = modifier
            )
        }
    }
}

// 1. Lists active conversations
@Composable
fun ConversationsListLayout(
    viewModel: DatingViewModel,
    modifier: Modifier = Modifier
) {
    val candidates by viewModel.allCandidates.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.ChatBubbleOutline,
                contentDescription = "Relações",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Minas Disponíveis",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
        }

        Text(
            text = "Conecte-se com garotas de ${userProfile?.city ?: "sua região"} com base nos mesmos hobbies!",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(candidates, key = { it.id }) { candidate ->
                ConversationItemRow(
                    candidate = candidate,
                    onClick = {
                        viewModel.navigateTo(AppScreen.ChatRoom(candidate.id))
                    }
                )
            }
        }
    }
}

@Composable
fun ConversationItemRow(
    candidate: CandidateProfile,
    onClick: () -> Unit
) {
    val themeColor = Color(android.graphics.Color.parseColor(candidate.colorHex))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .shadow(2.dp, RoundedCornerShape(12.dp))
            .testTag("conversation_row_${candidate.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StylizedProfileImage(
                name = candidate.name,
                backgroundColorHex = candidate.colorHex,
                isVerified = candidate.isVerified,
                size = 56.dp,
                showBorder = false
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${candidate.name}, ${candidate.age}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(Color(0xFF4CAF50), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Online",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF4CAF50)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = candidate.bio,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Hobbies sub-row
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    candidate.hobbies.split(",").forEach { hobby ->
                        Box(
                            modifier = Modifier
                                .background(themeColor.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = hobby.trim(),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeColor
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Abrir conversa",
                tint = themeColor
            )
        }
    }
}


// 2. Chat Room layout with active messaging support
@Composable
fun ChatRoomLayout(
    candidateId: Int,
    viewModel: DatingViewModel,
    modifier: Modifier = Modifier
) {
    val activeCandidate by viewModel.activeCandidate.collectAsState()
    val messages by viewModel.activeChatMessages.collectAsState()
    val isSending by viewModel.isSendingMessage.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    var messageText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    // Error Alert Dialog logic for Drexcoin depletion
    var showNoCoinsDialog by remember { mutableStateOf(false) }

    // Scroll to bottom on load or new messages
    LaunchedEffect(messages.size, isSending) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    if (activeCandidate == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val candidate = activeCandidate!!
    val themeColor = Color(android.graphics.Color.parseColor(candidate.colorHex))

    // Alert Dialog for Coin Recharge
    if (showNoCoinsDialog) {
        AlertDialog(
            onDismissRequest = { showNoCoinsDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DrexcoinCoin(size = 24.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Drexcoins Esgotados 😢")
                }
            },
            text = {
                Text(
                    text = "Cada mensagem enviada custa 5 Drexcoins (DXC).\n\n" +
                            "Seu saldo atual é de ${userProfile?.drexcoins ?: 0} DXC.\n\n" +
                            "Deseja recarregar o saldo via PIX agora por apenas R$ 5,00?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showNoCoinsDialog = false
                        viewModel.navigateTo(AppScreen.Wallet)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFB300)
                    )
                ) {
                    Text("Recarregar no PIX", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNoCoinsDialog = false }) {
                    Text("Voltar")
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // Chat Header with details
        Surface(
            modifier = Modifier.fillMaxWidth(),
            tonalElevation = 8.dp,
            shadowElevation = 4.dp,
            color = MaterialTheme.colorScheme.surfaceColorAtElevation(4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateTo(AppScreen.ChatsList) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar"
                    )
                }

                StylizedProfileImage(
                    name = candidate.name,
                    backgroundColorHex = candidate.colorHex,
                    isVerified = candidate.isVerified,
                    size = 44.dp,
                    showBorder = false
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = candidate.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "Ativa em ${candidate.city}",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Header menu to clear history
                var expandedMenu by remember { mutableStateOf(false) }
                Box {
                    IconButton(onClick = { expandedMenu = true }) {
                        Icon(imageVector = Icons.Default.MoreVert, contentDescription = "Menu")
                    }
                    DropdownMenu(
                        expanded = expandedMenu,
                        onDismissRequest = { expandedMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Limpar Conversa") },
                            onClick = {
                                expandedMenu = false
                                viewModel.clearChat(candidate.id)
                            },
                            leadingIcon = { Icon(Icons.Default.DeleteSweep, contentDescription = null) }
                        )
                    }
                }
            }
        }

        // Chat info banner warning on coin cost
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFFFF9C4))
                .padding(vertical = 4.dp, horizontal = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DrexcoinCoin(size = 14.dp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Cada mensagem custa 5 Drexcoins no Mina 0800",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF57F17)
                    )
                }
                Text(
                    text = "Saldo: ${userProfile?.drexcoins ?: 0} DXC",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFF57F17)
                )
            }
        }

        // Message stream list
        if (messages.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ChatBubbleOutline,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = themeColor.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Diga oi para ${candidate.name.split(" ").firstOrNull()}! 👋",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Ela tem hobbies em \"${candidate.hobbies}\" e adora conversar sobre isso!",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    if (userProfile?.drexcoins ?: 0 < 5) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Atenção: Seu saldo é insuficiente para enviar mensagens. Recarregue clicando na aba Carteira da barra inferior!",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Red,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(top = 10.dp, bottom = 10.dp)
            ) {
                items(messages, key = { it.id }) { message ->
                    MessageBubble(message = message, themeColor = themeColor)
                }

                // If candidate is simulated as typing
                if (isSending) {
                    item {
                        TypingIndicatorRow(candidateName = candidate.name, color = themeColor)
                    }
                }
            }
        }

        // Lower Message input Panel
        Surface(
            modifier = Modifier.fillMaxWidth(),
            tonalElevation = 12.dp,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    placeholder = { Text("Escreva uma mensagem...", fontSize = 14.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_text_field"),
                    shape = RoundedCornerShape(24.dp),
                    maxLines = 3,
                    trailingIcon = {
                        Text(
                            "-5 DXC",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if ((userProfile?.drexcoins ?: 0) >= 5) Color.Gray else Color.Red,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                    }
                )

                Spacer(modifier = Modifier.width(6.dp))

                FloatingActionButton(
                    onClick = {
                        val textToSend = messageText
                        if (textToSend.isNotBlank()) {
                            viewModel.sendChatMessage(
                                candidateId = candidate.id,
                                text = textToSend,
                                onNoCoins = {
                                    showNoCoinsDialog = true
                                }
                            )
                            messageText = ""
                            focusManager.clearFocus()
                        }
                    },
                    shape = CircleShape,
                    containerColor = themeColor,
                    contentColor = Color.White,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("send_message_fab")
                ) {
                    Icon(imageVector = Icons.Default.Send, contentDescription = "Enviar")
                }
            }
        }
    }
}

@Composable
fun MessageBubble(
    message: Message,
    themeColor: Color
) {
    val formatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val timeString = formatter.format(Date(message.timestamp))

    val alignment = if (message.isUser) Alignment.End else Alignment.Start
    val containerColor = if (message.isUser) {
        themeColor
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    val textColor = if (message.isUser) {
        Color.White
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    val shape = if (message.isUser) {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 2.dp)
    } else {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 2.dp, bottomEnd = 16.dp)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(if (message.isUser) "message_user" else "message_candidate"),
        horizontalAlignment = alignment
    ) {
        Surface(
            color = containerColor,
            shape = shape,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = message.text,
                    color = textColor,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = timeString,
                    color = textColor.copy(alpha = 0.6f),
                    fontSize = 9.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}

// Typing spinner indicator
@Composable
fun TypingIndicatorRow(
    candidateName: String,
    color: Color
) {
    val infiniteTransition = rememberInfiniteTransition(label = "typing")
    val animFactor by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "anim"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "$candidateName está digitando",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
                
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(modifier = Modifier.size(4.dp).background(color.copy(alpha = animFactor), CircleShape))
                    Box(modifier = Modifier.size(4.dp).background(color.copy(alpha = if (animFactor > 0.6f) 0.3f else 1f), CircleShape))
                    Box(modifier = Modifier.size(4.dp).background(color.copy(alpha = animFactor), CircleShape))
                }
            }
        }
    }
}
