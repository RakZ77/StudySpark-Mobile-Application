package kh.edu.rupp.studyspark.ui.quiz

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
private val SelectedBg = Color(0xFFDDEBDD)
private val TrackColor = Color(0xFFDCE6D9)

data class QuizOption(
    val letter: String,
    val text: String
)

private val DefaultOptions = listOf(
    QuizOption("A", "Random weight perturbation"),
    QuizOption("B", "Backpropagation through layers"),
    QuizOption("C", "Maximum likelihood estimation"),
    QuizOption("D", "Linear discriminant analysis")
)

@Composable
fun QuizScreen(
    quizTitle: String = "AI & Neural Networks Quiz",
    questionNumber: Int = 3,
    totalQuestions: Int = 10,
    timeRemaining: String = "08:45 remaining",
    topic: String = "OPTIMIZATION ALGORITHMS",
    question: String = "Which technique is primarily used in neural networks to calculate the gradient of the loss function with respect to weights?",
    options: List<QuizOption> = DefaultOptions,
    initialSelected: Int? = 1,
    onClose: () -> Unit = {},
    onBookmark: () -> Unit = {},
    onAnswerSelected: (Int) -> Unit = {},
    onPrevious: () -> Unit = {},
    onNext: (selectedIndex: Int?) -> Unit = {},
    onSubmitEarly: () -> Unit = {}
) {
    var selected by remember(questionNumber) { mutableStateOf(initialSelected) }
    val progress = questionNumber.toFloat() / totalQuestions.toFloat()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(16.dp))

            // Top bar
            Box(modifier = Modifier.fillMaxWidth()) {
                Icon(
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = "Close quiz",
                    tint = InkBlack,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(24.dp)
                        .clickable { onClose() }
                )
                Text(
                    text = quizTitle,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 40.dp),
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = InkBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    painter = painterResource(R.drawable.ic_bookmark),
                    contentDescription = "Bookmark question",
                    tint = Muted,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(24.dp)
                        .clickable { onBookmark() }
                )
            }

            Spacer(Modifier.height(16.dp))

            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(TrackColor)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(DeepGreen)
                )
            }

            Spacer(Modifier.height(12.dp))

            // Question counter and timer
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Question $questionNumber / $totalQuestions",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkBlack
                )
                val pillShape = RoundedCornerShape(50)
                Row(
                    modifier = Modifier
                        .clip(pillShape)
                        .background(PanelGreen)
                        .border(1.dp, PanelBorder, pillShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_timer),
                        contentDescription = null,
                        tint = DeepGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = timeRemaining,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = DeepGreen
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Question card
            val cardShape = RoundedCornerShape(24.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(CardBg)
                    .border(1.dp, CardBorder, cardShape)
                    .padding(20.dp)
            ) {
                val topicShape = RoundedCornerShape(50)
                Box(
                    modifier = Modifier
                        .clip(topicShape)
                        .background(PanelGreen)
                        .border(1.dp, PanelBorder, topicShape)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "TOPIC: $topic",
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.Medium,
                        color = DeepGreen
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = question,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 28.sp,
                    color = InkBlack
                )
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(16.dp))

            // Answer options
            options.forEachIndexed { index, option ->
                if (index > 0) Spacer(Modifier.height(10.dp))
                AnswerOption(
                    option = option,
                    selected = selected == index,
                    onClick = {
                        selected = index
                        onAnswerSelected(index)
                    }
                )
            }

            Spacer(Modifier.height(20.dp))
        }

        // Bottom actions
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Cream)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val buttonShape = RoundedCornerShape(16.dp)
                Row(
                    modifier = Modifier
                        .weight(0.8f)
                        .height(52.dp)
                        .clip(buttonShape)
                        .background(Cream)
                        .border(1.dp, CardBorder, buttonShape)
                        .clickable { onPrevious() },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = null,
                        tint = DeepGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Previous",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = DeepGreen
                    )
                }
                Row(
                    modifier = Modifier
                        .weight(1.2f)
                        .height(52.dp)
                        .clip(buttonShape)
                        .background(DeepGreen)
                        .clickable { onNext(selected) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Next Question",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_forward),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSubmitEarly() }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Submit Quiz Early", fontSize = 12.sp, color = Muted)
                Spacer(Modifier.width(5.dp))
                Icon(
                    painter = painterResource(R.drawable.ic_flag),
                    contentDescription = null,
                    tint = Muted,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun AnswerOption(
    option: QuizOption,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) SelectedBg else CardBg)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) DeepGreen else CardBorder,
                shape = shape
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Letter badge
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(if (selected) DeepGreen else Cream)
                .border(
                    width = 1.dp,
                    color = if (selected) DeepGreen else CardBorder,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = option.letter,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else Muted
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = option.text,
            modifier = Modifier.weight(1f),
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) DeepGreen else InkBlack
        )
        Spacer(Modifier.width(8.dp))
        // Check or empty circle
        if (selected) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(DeepGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = "Selected",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, CardBorder, CircleShape)
            )
        }
    }
}

@Preview(
    name = "Pixel 9 Pro",
    device = "id:pixel_9_pro",
    showSystemUi = true
)
@Composable
private fun QuizScreenPreview() {
    QuizScreen()
}

@Preview(
    name = "Pixel 9 Pro - nothing selected",
    device = "id:pixel_9_pro",
    showSystemUi = true
)
@Composable
private fun QuizScreenUnselectedPreview() {
    QuizScreen(initialSelected = null)
}