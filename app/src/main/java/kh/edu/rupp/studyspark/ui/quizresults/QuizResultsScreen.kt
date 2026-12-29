package kh.edu.rupp.studyspark.ui.quizresults

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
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
private val HeroBg = Color(0xFFDDEBDD)
private val HeroCircle = Color(0xFFC9DDC9)
private val IncorrectRed = Color(0xFFB3261E)
private val IncorrectBg = Color(0xFFF6DAD7)

@Composable
fun QuizResultsScreen(
    topic: String = "NEURAL NETWORKS • MODULE 4",
    userName: String = "Elena",
    scorePercent: Int = 90,
    correct: Int = 9,
    total: Int = 10,
    timeTaken: String = "06:15 min",
    streak: String = "+5 Days Streak",
    masteryGained: String = "+4.2%",
    difficulty: String = "Hard",
    onClose: () -> Unit = {},
    onReviewAnswers: () -> Unit = {},
    onTryAgain: () -> Unit = {},
    onBackToMaterials: () -> Unit = {}
) {
    val incorrect = total - correct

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
                .padding(horizontal = 14.dp)
        ) {
            Spacer(Modifier.height(16.dp))

            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(DeepGreen)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Quiz Results",
                    modifier = Modifier.weight(1f),
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = InkBlack
                )
                Icon(
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = "Close",
                    tint = InkBlack,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onClose() }
                )
            }

            Spacer(Modifier.height(16.dp))

            // Hero card
            val heroShape = RoundedCornerShape(24.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(heroShape)
                    .background(HeroBg)
                    .border(1.dp, PanelBorder, heroShape)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 24.dp, y = 24.dp)
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(HeroCircle)
                )
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_school),
                            contentDescription = null,
                            tint = InkBlack,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(R.drawable.ic_check_circle),
                                contentDescription = null,
                                tint = DeepGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = topic,
                                fontSize = 10.sp,
                                letterSpacing = 0.5.sp,
                                color = Muted
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Great Work, $userName!",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = InkBlack
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "You achieved mastery benchmark in this topic.",
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = Muted
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Overall score card
            val cardShape = RoundedCornerShape(24.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(Color.White)
                    .border(1.dp, CardBorder, cardShape)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Overall Score", fontSize = 12.sp, color = InkBlack)
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$scorePercent%",
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 34.sp,
                                color = DeepGreen
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "($correct / $total Correct)",
                                fontSize = 12.sp,
                                color = Muted,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(PanelGreen)
                            .border(3.dp, DeepGreen, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_sparkle),
                            contentDescription = null,
                            tint = DeepGreen,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    InfoTile(
                        iconRes = R.drawable.ic_timer,
                        label = "Time Taken",
                        value = timeTaken,
                        modifier = Modifier.weight(1f)
                    )
                    InfoTile(
                        iconRes = R.drawable.ic_fire,
                        label = "Current Streak",
                        value = streak,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Correct / Incorrect / Accuracy
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatBox(
                    iconRes = R.drawable.ic_check,
                    iconBg = DeepGreen,
                    iconTint = Color.White,
                    label = "Correct",
                    value = correct.toString(),
                    valueColor = DeepGreen,
                    modifier = Modifier.weight(1f)
                )
                StatBox(
                    iconRes = R.drawable.ic_cancel,
                    iconBg = IncorrectBg,
                    iconTint = IncorrectRed,
                    label = "Incorrect",
                    value = incorrect.toString(),
                    valueColor = IncorrectRed,
                    modifier = Modifier.weight(1f)
                )
                StatBox(
                    iconRes = R.drawable.ic_percent,
                    iconBg = LightGreen,
                    iconTint = DeepGreen,
                    label = "Accuracy",
                    value = "$scorePercent%",
                    valueColor = InkBlack,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(14.dp))

            // Performance summary
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(Color.White)
                    .border(1.dp, CardBorder, cardShape)
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_trending_up),
                        contentDescription = null,
                        tint = DeepGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Performance Summary",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkBlack
                    )
                }

                Spacer(Modifier.height(12.dp))

                val panelShape = RoundedCornerShape(14.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(panelShape)
                        .background(PanelGreen)
                        .border(1.dp, PanelBorder, panelShape)
                        .padding(14.dp)
                ) {
                    Text(
                        text = buildAnnotatedString {
                            append("Strong understanding of ")
                            withStyle(
                                SpanStyle(fontWeight = FontWeight.Bold, color = DeepGreen)
                            ) { append("Optimization Algorithms & Backpropagation") }
                            append(". Review question 7 on ")
                            withStyle(
                                SpanStyle(textDecoration = TextDecoration.Underline)
                            ) { append("Stochastic Gradient Descent") }
                            append(".")
                        },
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = InkBlack
                    )
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(R.drawable.ic_lightbulb),
                            contentDescription = null,
                            tint = Muted,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "Estimated mastery gained: $masteryGained",
                            fontSize = 10.sp,
                            color = Muted
                        )
                    }
                    Text(
                        text = "Difficulty: $difficulty",
                        fontSize = 10.sp,
                        color = DeepGreen
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
        }

        // Bottom actions
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Cream)
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val buttonShape = RoundedCornerShape(16.dp)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(buttonShape)
                    .background(DeepGreen)
                    .clickable { onReviewAnswers() },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Review Answers",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_forward),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(buttonShape)
                    .background(PanelGreen)
                    .border(1.dp, CardBorder, buttonShape)
                    .clickable { onTryAgain() },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_refresh),
                    contentDescription = null,
                    tint = DeepGreen,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Try Again",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = DeepGreen
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onBackToMaterials() }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_materials),
                    contentDescription = null,
                    tint = Muted,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Back to Materials",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Muted
                )
            }
        }
    }
}

@Composable
private fun InfoTile(
    iconRes: Int,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(CardBg)
            .border(1.dp, CardBorder, shape)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White)
                .border(1.dp, CardBorder, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = DeepGreen,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(text = label, fontSize = 10.sp, color = Muted)
            Text(
                text = value,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = DeepGreen
            )
        }
    }
}

@Composable
private fun StatBox(
    iconRes: Int,
    iconBg: Color,
    iconTint: Color,
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Color.White)
            .border(1.dp, CardBorder, shape)
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(14.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            textAlign = TextAlign.Center,
            fontSize = 11.sp,
            color = Muted
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = valueColor
        )
    }
}

@Preview(
    name = "Pixel 9 Pro",
    device = "id:pixel_9_pro",
    showSystemUi = true
)
@Composable
private fun QuizResultsScreenPreview() {
    QuizResultsScreen()
}