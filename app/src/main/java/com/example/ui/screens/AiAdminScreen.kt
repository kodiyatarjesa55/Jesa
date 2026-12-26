package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.AiChatMessage
import com.example.data.model.AppLanguage
import com.example.ui.components.GlassCard
import com.example.ui.components.LuxuryBackdrop
import com.example.ui.components.NoticeBanner
import com.example.ui.components.jesaTextFieldColors
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.*

@Composable
fun AiAdminScreen(
    language: AppLanguage,
    messages: List<AiChatMessage>,
    isThinking: Boolean,
    onSendMessage: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val quickPrompts = remember(language) {
        when (language) {
            AppLanguage.ENGLISH -> listOf("Pending fees", "Expiring memberships", "Monthly profit report")
            AppLanguage.HINDI -> listOf("बकाया फीस", "रिन्यूअल सूची", "मासिक रिपोर्ट")
            AppLanguage.GUJARATI -> listOf("બાકી ફી", "રિન્યુઅલ યાદી", "માસિક રિપોર્ટ")
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val context = LocalContext.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_ai_admin_emblem)
    } else null
    val emblemImageRequest = remember(context) {
        ImageRequest.Builder(context)
            .data(R.drawable.img_ai_admin_emblem)
            .allowHardware(false)
            .crossfade(true)
            .build()
    }

    LuxuryBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AsyncImage(
                                model = emblemImageRequest,
                                contentDescription = "AI Admin Emblem",
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .border(1.2.dp, ElectricBlue500.copy(alpha = 0.6f), CircleShape)
                            )
                            Column {
                                Text(strings.navAi, style = MaterialTheme.typography.headlineSmall)
                                Text(
                                    strings.aiScopeNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item {
                    NoticeBanner(
                        title = strings.aiNoticeTitle,
                        body = strings.aiNoticeBody,
                        icon = Icons.Rounded.CloudOff,
                        tint = ElectricBlue400
                    )
                }

                items(messages, key = { it.id }) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                    ) {
                        if (msg.isUser) {
                            Box(
                                modifier = Modifier
                                    .widthIn(max = 310.dp)
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 20.dp,
                                            topEnd = 20.dp,
                                            bottomStart = 20.dp,
                                            bottomEnd = 4.dp
                                        )
                                    )
                                    .background(Brush.horizontalGradient(listOf(ElectricBlue400, ElectricBlue600)))
                                    .padding(14.dp)
                            ) {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PureWhite
                                )
                            }
                        } else {
                            GlassCard(
                                modifier = Modifier.widthIn(max = 310.dp),
                                shape = RoundedCornerShape(
                                    topStart = 20.dp,
                                    topEnd = 20.dp,
                                    bottomStart = 4.dp,
                                    bottomEnd = 20.dp
                                ),
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    if (msg.isSampleResponse) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                tint = ElectricBlue400,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = "SAMPLE RESPONSE",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ElectricBlue400
                                            )
                                        }
                                    }
                                    Text(
                                        text = msg.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                if (isThinking) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = ElectricBlue400
                            )
                            Text(
                                "Preparing sample response...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Surface(
                color = MatteBlack.copy(alpha = 0.92f),
                border = BorderStroke(0.85.dp, ElectricBlue500.copy(alpha = 0.32f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickPrompts) { prompt ->
                            SuggestionChip(
                                onClick = { onSendMessage(prompt) },
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    containerColor = Navy900.copy(alpha = 0.85f),
                                    labelColor = CrispInk
                                ),
                                border = BorderStroke(0.85.dp, ElectricBlue400.copy(alpha = 0.38f)),
                                label = { Text(prompt, maxLines = 1) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = input,
                            onValueChange = { input = it },
                            placeholder = { Text(strings.aiInputPlaceholder) },
                            singleLine = true,
                            shape = RoundedCornerShape(50),
                            colors = jesaTextFieldColors(ElectricBlue500),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_prompt_input")
                        )
                        FilledIconButton(
                            onClick = {
                                if (input.isNotBlank()) {
                                    onSendMessage(input)
                                    input = ""
                                }
                            },
                            enabled = input.isNotBlank() && !isThinking,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = ElectricBlue500,
                                contentColor = PureWhite,
                                disabledContainerColor = Navy800,
                                disabledContentColor = Slate500
                            ),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("ai_send_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send"
                            )
                        }
                    }
                }
            }
        }
    }
}
