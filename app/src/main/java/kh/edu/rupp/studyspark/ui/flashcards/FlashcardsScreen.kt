package kh.edu.rupp.studyspark.ui.flashcards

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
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
private val TrackColor = Color(0xFFE3EADF)

@Composable
fun FlashcardsScreen(
    deckName: String = "Intro to AI",
    totalCards: Int = 28,
    cardNumber: Int = 4,
    masteredPercent: Int = 14,
    topic: String = "Optimization",
    question: String = "What is the role of the learning rate (α) in Gradient Descent?",
    answer: String = "The learning rate controls how big a step the algorithm takes toward the minimum of the loss function on each update. Too large and it overshoots, too small and training is very slow.",
    deckIndex: Int = 1,
    deckCount: Int = 3,
    initialFlipped: Boolean = false,
    onBack: () -> Unit = {},
    onStillLearning: () -> Unit = {},
    onMarkMastered: () -> Unit = {},
    onPrevious: () -> Unit = {},
    onNext: () -> Unit = {}
) {
    var flipped by remember(cardNumber) { mutableStateOf(initialFlipped) }
    val progress = cardNumber.toFloat() / totalCards.toFloat()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = "Back",
                tint = InkBlack,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(24.dp)
                    .clickable { onBack() }
            )
            Text(
                text = "Flashcards",
                modifier = Modifier.align(Alignment.Center),
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = InkBlack
            )
        }

        // Deck info and progress
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "$deckName • $totalCards terms",
                        fontSize = 11.sp,
                        color = Muted
                    )
                    Spacer(Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(DeepGreen)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Card $cardNumber of $totalCards",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkBlack
                        )
                    }
                }
                Text(
                    text = "$masteredPercent% Mastered",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = DeepGreen
                )
            }

            Spacer(Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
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
        }

        // Flashcard
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            val cardShape = RoundedCornerShape(24.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .clip(cardShape)
                    .background(Color.White)
                    .border(1.dp, CardBorder, cardShape)
                    .clickable { flipped = !flipped }
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val chipShape = RoundedCornerShape(50)
                    Box(
                        modifier = Modifier
                            .clip(chipShape)
                            .background(CardBg)
                            .border(1.dp, CardBorder, chipShape)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "Topic: $topic",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = Muted
                        )
                    }
                    Icon(
                        painter = painterResource(R.drawable.ic_touch),
                        contentDescription = null,
                        tint = Muted,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(Modifier.height(30.dp))

                Text(
                    text = if (flipped) "EXPLANATION" else "CONCEPT QUESTION",
                    fontSize = 11.sp,
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.Medium,
                    color = DeepGreen
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (flipped) answer else question,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (flipped) 17.sp else 24.sp,
                    lineHeight = if (flipped) 25.sp else 32.sp,
                    color = InkBlack
                )

                Spacer(Modifier.weight(1f))

                HorizontalDivider(color = CardBorder)
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(
                            if (flipped) R.drawable.ic_visibility_off
                            else R.drawable.ic_visibility
                        ),
                        contentDescription = null,
                        tint = Muted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (flipped) "Tap to see question" else "Tap to reveal explanation",
                        fontSize = 12.sp,
                        color = Muted
                    )
                }
            }
        }

        // Actions
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            val buttonShape = RoundedCornerShape(14.dp)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(buttonShape)
                    .background(PanelGreen)
                    .border(1.dp, PanelBorder, buttonShape)
                    .clickable { flipped = !flipped },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_flip),
                    contentDescription = null,
                    tint = DeepGreen,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Flip Card",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = DeepGreen
                )
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(buttonShape)
                        .background(Cream)
                        .border(1.dp, CardBorder, buttonShape)
                        .clickable { onStillLearning() },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_refresh),
                        contentDescription = null,
                        tint = InkBlack,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Still Learning",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = InkBlack
                    )
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .clip(buttonShape)
                        .background(DeepGreen)
                        .clickable { onMarkMastered() },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check_circle),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Mark Mastered",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Deck navigation
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onPrevious() }
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_left),
                    contentDescription = null,
                    tint = DeepGreen,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Previous",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = DeepGreen
                )
            }
            Text(
                text = "DECK $deckIndex OF $deckCount",
                fontSize = 10.sp,
                letterSpacing = 1.sp,
                color = Muted
            )
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onNext() }
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Next",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = DeepGreen
                )
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_right),
                    contentDescription = null,
                    tint = DeepGreen,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Preview(
    name = "Pixel 9 Pro",
    device = "id:pixel_9_pro",
    showSystemUi = true
)
@Composable
private fun FlashcardsScreenPreview() {
    FlashcardsScreen()
}

@Preview(
    name = "Pixel 9 Pro - flipped",
    device = "id:pixel_9_pro",
    showSystemUi = true
)
@Composable
private fun FlashcardsScreenFlippedPreview() {
    FlashcardsScreen(initialFlipped = true)
}
