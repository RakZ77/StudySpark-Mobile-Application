package kh.edu.rupp.studyspark.ui.airesponse

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kh.edu.rupp.studyspark.R

private val Cream = Color(0xFFFFFBF2)
private val DeepGreen = Color(0xFF1F5A4A)
private val InkBlack = Color(0xFF1B1B1B)
private val Muted = Color(0xFF6B6B63)
private val CardBg = Color(0xFFF7F5EC)
private val CardBorder = Color(0xFFD9D6C8)
private val LightGreen = Color(0xFFDCE8D8)
private val PanelGreen = Color(0xFFE6EFE6)
private val PanelBorder = Color(0xFFCCDCCD)

sealed interface ResponseItem {
    data class User(val text: String, val time: String) : ResponseItem

    data class Ai(
        val intro: String,
        val highlight: String,
        val principles: List<Pair<String, String>>,
        val analogy: String,
        val followUps: List<String>
    ) : ResponseItem
}

@Composable
fun AiResponseScreen(
    contextName: String = "Neural Networks",
    onBack: () -> Unit = {},
    onAttach: () -> Unit = {},
    onMic: () -> Unit = {},
    onSend: (String) -> Unit = {},
    onFollowUp: (String) -> Unit = {},
    onCopyAnswer: () -> Unit = {},
    onGenerateQuiz: () -> Unit = {},
    onCreateFlashcards: () -> Unit = {},
    onMore: () -> Unit = {}
) {
    val items = remember {
        mutableStateListOf<ResponseItem>(
            ResponseItem.User(
                text = "Can you explain backpropagation and gradient descent in simple terms?",
                time = "10:14 AM"
            ),
            ResponseItem.Ai(
                intro = "Think of backpropagation like adjusting recipe ingredients after tasting soup that's too salty. It works backwards to see which step contributed the most to the error.",
                highlight = "backpropagation",
                principles = listOf(
                    "Gradient Descent:" to "Calculates the downhill slope path to reach minimum prediction error.",
                    "Backpropagation:" to "Applies the mathematical chain rule to update synaptic weights backwards across each layer."
                ),
                analogy = "Rolling a marble down a foggy hill until it settles into the deepest possible valley.",
                followUps = listOf(
                    "Show mathematical formula",
                    "How does learning rate affect this?"
                )
            )
        )
    }
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // index 0 is the context header, so the last chat item sits at items.size
    LaunchedEffect(items.size) {
        listState.animateScrollToItem(items.size)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = "Back",
                tint = DeepGreen,
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onBack() }
            )
            Spacer(Modifier.width(20.dp))
            Text(
                text = "AI Assistant",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = InkBlack
            )
        }

        // Conversation
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Today, 10:12 AM · Active Context: $contextName",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    fontSize = 11.sp,
                    color = Muted
                )
            }
            items(items) { item ->
                when (item) {
                    is ResponseItem.User -> UserMessage(item)
                    is ResponseItem.Ai -> AiAnswer(
                        answer = item,
                        onFollowUp = onFollowUp,
                        onCopyAnswer = onCopyAnswer,
                        onGenerateQuiz = onGenerateQuiz,
                        onCreateFlashcards = onCreateFlashcards,
                        onMore = onMore
                    )
                }
            }
        }

        // Input bar
        val barShape = RoundedCornerShape(50)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .clip(barShape)
                .background(CardBg)
                .border(1.dp, CardBorder, barShape)
                .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_attach),
                contentDescription = "Attach file",
                tint = Muted,
                modifier = Modifier
                    .size(22.dp)
                    .clickable { onAttach() }
            )
            Spacer(Modifier.width(12.dp))
            BasicTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = TextStyle(fontSize = 14.sp, color = InkBlack),
                cursorBrush = SolidColor(DeepGreen),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (input.isEmpty()) {
                            Text(
                                text = "Ask anything about your materials",
                                fontSize = 14.sp,
                                color = Muted,
                                maxLines = 1
                            )
                        }
                        innerTextField()
                    }
                }
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                painter = painterResource(R.drawable.ic_mic),
                contentDescription = "Voice input",
                tint = Muted,
                modifier = Modifier
                    .size(22.dp)
                    .clickable { onMic() }
            )
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(DeepGreen)
                    .clickable {
                        val text = input.trim()
                        if (text.isNotEmpty()) {
                            items.add(ResponseItem.User(text = text, time = "Now"))
                            onSend(text)
                            input = ""
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_send),
                    contentDescription = "Send",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun UserMessage(message: ResponseItem.User) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(DeepGreen)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = message.text,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = Color.White
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = message.time, fontSize = 11.sp, color = Muted)
            Spacer(Modifier.width(4.dp))
            Icon(
                painter = painterResource(R.drawable.ic_done_all),
                contentDescription = null,
                tint = DeepGreen,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun AiAnswer(
    answer: ResponseItem.Ai,
    onFollowUp: (String) -> Unit,
    onCopyAnswer: () -> Unit,
    onGenerateQuiz: () -> Unit,
    onCreateFlashcards: () -> Unit,
    onMore: () -> Unit
) {
    val cardShape = RoundedCornerShape(24.dp)

    Column(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(CardBg)
                .border(1.dp, CardBorder, cardShape)
                .padding(16.dp)
        ) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(LightGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_sparkle),
                        contentDescription = null,
                        tint = DeepGreen,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "StudySpark AI",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkBlack
                )
                Text(text = "  •  ", fontSize = 11.sp, color = Muted)
                Text(text = "Just now", fontSize = 12.sp, color = Muted)
                Spacer(Modifier.weight(1f))
                Icon(
                    painter = painterResource(R.drawable.ic_more_vert),
                    contentDescription = "More options",
                    tint = Muted,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onMore() }
                )
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = highlighted(answer.intro, answer.highlight),
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = InkBlack
            )

            Spacer(Modifier.height(16.dp))

            // Key principles panel
            val panelShape = RoundedCornerShape(16.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(panelShape)
                    .background(PanelGreen)
                    .border(1.dp, PanelBorder, panelShape)
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_materials),
                        contentDescription = null,
                        tint = DeepGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Key Principles",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepGreen
                    )
                }
                Spacer(Modifier.height(10.dp))
                answer.principles.forEachIndexed { index, (label, description) ->
                    if (index > 0) Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .padding(top = 8.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(InkBlack)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                                    append(label)
                                }
                                append(" ")
                                append(description)
                            },
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = InkBlack
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Intuitive analogy panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(panelShape)
                    .background(Cream)
                    .border(1.dp, CardBorder, panelShape)
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_lightbulb),
                        contentDescription = null,
                        tint = InkBlack,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Intuitive Analogy",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkBlack
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = answer.analogy,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = InkBlack
                )
            }

            Spacer(Modifier.height(16.dp))

            // Suggested follow-ups
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_location),
                    contentDescription = null,
                    tint = Muted,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(text = "Suggested Follow-ups", fontSize = 12.sp, color = Muted)
            }
            Spacer(Modifier.height(8.dp))
            answer.followUps.forEachIndexed { index, text ->
                if (index > 0) Spacer(Modifier.height(8.dp))
                val chipShape = RoundedCornerShape(50)
                Row(
                    modifier = Modifier
                        .clip(chipShape)
                        .border(1.dp, CardBorder, chipShape)
                        .background(Cream)
                        .clickable { onFollowUp(text) }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = text,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = InkBlack
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_forward),
                        contentDescription = null,
                        tint = InkBlack,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Action chips (scroll sideways)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ActionChip(
                label = "Copy Answer",
                iconRes = R.drawable.ic_copy,
                container = Cream,
                content = InkBlack,
                borderColor = CardBorder,
                onClick = onCopyAnswer
            )
            ActionChip(
                label = "Generate Quiz",
                iconRes = R.drawable.ic_quiz,
                container = LightGreen,
                content = DeepGreen,
                borderColor = LightGreen,
                onClick = onGenerateQuiz
            )
            ActionChip(
                label = "Create Flashcards",
                iconRes = R.drawable.ic_flashcards,
                container = DeepGreen,
                content = Color.White,
                borderColor = DeepGreen,
                onClick = onCreateFlashcards
            )
        }
    }
}

@Composable
private fun ActionChip(
    label: String,
    iconRes: Int,
    container: Color,
    content: Color,
    borderColor: Color,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(container)
            .border(1.dp, borderColor, shape)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = content,
            maxLines = 1
        )
    }
}

private fun highlighted(text: String, word: String): AnnotatedString =
    buildAnnotatedString {
        val start = if (word.isEmpty()) -1 else text.indexOf(word, ignoreCase = true)
        if (start < 0) {
            append(text)
        } else {
            val end = start + word.length
            append(text.substring(0, start))
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = DeepGreen)) {
                append(text.substring(start, end))
            }
            append(text.substring(end))
        }
    }

@Preview(
    name = "Pixel 9 Pro",
    device = "id:pixel_9_pro",
    showSystemUi = true
)
@Composable
private fun AiResponseScreenPreview() {
    AiResponseScreen()
}