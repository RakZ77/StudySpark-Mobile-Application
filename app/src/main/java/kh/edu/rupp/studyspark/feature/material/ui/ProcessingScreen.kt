package kh.edu.rupp.studyspark.feature.material.ui

import kh.edu.rupp.studyspark.core.ui.theme.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kh.edu.rupp.studyspark.R
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle

private val RingTrack = Color(0xFFDCE6D9)
private val PendingText = Color(0xFFB4B2A6)
private val LineColor = Color(0xFFCFDCCB)

enum class StepState { DONE, ACTIVE, PENDING }

data class ProcessingStep(
    val title: String,
    val subtitle: String,
    val state: StepState
)

private val DefaultSteps = listOf(
    ProcessingStep("Uploading document", "Completed (0.8s)", StepState.DONE),
    ProcessingStep("Extracting text & diagrams", "24 pages parsed", StepState.DONE),
    ProcessingStep(
        "Understanding content & generating structure",
        "Analyzing semantic units & key topics...",
        StepState.ACTIVE
    ),
    ProcessingStep(
        "Preparing your study resources (Summary, Quiz, Flashcards)",
        "Pending completion of structure",
        StepState.PENDING
    )
)

@Composable
fun ProcessingScreen(
    fileName: String = "Introduction to Artificial Intelligence",
    fileMeta: String = "Size: 4.8 MB • 24 Pages",
    progress: Float = 0.72f,
    steps: List<ProcessingStep> = DefaultSteps,
    tip: String = "AI automatically extracts key formulas and definitions into flashcards.",
    errorMessage: String? = null,
    onRetry: (() -> Unit)? = null,
    onBack: () -> Unit = {},
    onProfile: () -> Unit = {}
) {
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
                tint = DeepGreen,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(24.dp)
                    .clickable { onBack() }
            )
            Text(
                text = "StudySpark",
                modifier = Modifier.align(Alignment.Center),
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = DeepGreen
            )
            Icon(
                painter = painterResource(R.drawable.ic_account_circle),
                contentDescription = "Profile",
                tint = DeepGreen,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(26.dp)
                    .clickable { onProfile() }
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(6.dp))

            // Top card: illustration, file chip, ring, title
            val cardShape = RoundedCornerShape(28.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(CardBg)
                    .border(1.dp, CardBorder, cardShape)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                DocumentIllustration()

                Spacer(Modifier.height(14.dp))

                FileChip(fileName = fileName, fileMeta = fileMeta)

                Spacer(Modifier.height(20.dp))

                Box(
                    modifier = Modifier.size(84.dp),
                    contentAlignment = Alignment.Center
                ) {
                    ProgressRing(progress = progress, modifier = Modifier.fillMaxSize())
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = InkBlack
                        )
                        Text(
                            text = "ACTIVE",
                            fontSize = 8.sp,
                            letterSpacing = 1.sp,
                            color = Muted
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "Preparing your material...",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = InkBlack
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Our AI is reading and organizing your study material.",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = Muted
                )
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(16.dp))

            // Steps card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(CardBg)
                    .border(1.dp, CardBorder, cardShape)
                    .padding(horizontal = 18.dp, vertical = 20.dp)
            ) {
                steps.forEachIndexed { index, step ->
                    if (index > 0) StepConnector()
                    StepRow(step)
                }
            }

            Spacer(Modifier.height(16.dp))

            if (errorMessage != null) {
                Text(text = errorMessage, color = ErrorRed, fontSize = 13.sp, textAlign = TextAlign.Center)
                if (onRetry != null) {
                    TextButton(onClick = onRetry) { Text("Try again", color = DeepGreen) }
                }
                Spacer(Modifier.height(12.dp))
            }

            // Study tip
            val tipShape = RoundedCornerShape(16.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(tipShape)
                    .background(PanelGreen)
                    .border(1.dp, PanelBorder, tipShape)
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(LightGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_lightbulb),
                        contentDescription = null,
                        tint = DeepGreen,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = buildTip(tip),
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = InkBlack
                )
            }

            Spacer(Modifier.height(16.dp))

            // Footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_shield),
                        contentDescription = null,
                        tint = Muted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(text = "End-to-end encrypted", fontSize = 11.sp, color = Muted)
                }
                Text(
                    text = "Background Processing",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepGreen
                )
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

// "Study Tip:" in bold, rest normal
private fun buildTip(tip: String) = buildAnnotatedString {
    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = DeepGreen)) {
        append("Study Tip: ")
    }
    append(tip)
}
@Composable
private fun DocumentIllustration() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp),
        contentAlignment = Alignment.Center
    ) {
        // Paper
        val paperShape = RoundedCornerShape(10.dp)
        Column(
            modifier = Modifier
                .size(width = 84.dp, height = 96.dp)
                .clip(paperShape)
                .background(PanelGreen)
                .border(1.dp, PanelBorder, paperShape)
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_description),
                    contentDescription = null,
                    tint = DeepGreen,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .height(5.dp)
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(DeepGreen.copy(alpha = 0.45f))
                )
            }
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(DeepGreen.copy(alpha = 0.7f))
            )
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(DeepGreen.copy(alpha = 0.7f))
            )
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(DeepGreen.copy(alpha = 0.7f))
            )
        }

        // Decorations around the paper
        Icon(
            painter = painterResource(R.drawable.ic_sparkle),
            contentDescription = null,
            tint = DeepGreen,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(x = 62.dp, y = 2.dp)
                .size(18.dp)
        )
        Icon(
            painter = painterResource(R.drawable.ic_leaf),
            contentDescription = null,
            tint = DeepGreen.copy(alpha = 0.7f),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = 78.dp, y = (-22).dp)
                .size(16.dp)
        )
        Icon(
            painter = painterResource(R.drawable.ic_star),
            contentDescription = null,
            tint = DeepGreen,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = (-78).dp, y = 20.dp)
                .size(12.dp)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(x = 34.dp, y = (-6).dp)
                .size(26.dp)
                .clip(CircleShape)
                .background(LightGreen)
                .border(1.dp, PanelBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_school),
                contentDescription = null,
                tint = DeepGreen,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun FileChip(fileName: String, fileMeta: String) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PanelGreen)
            .border(1.dp, PanelBorder, shape)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(LightGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_description),
                contentDescription = null,
                tint = DeepGreen,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = fileName,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = InkBlack,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(text = fileMeta, fontSize = 10.sp, color = Muted)
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            painter = painterResource(R.drawable.ic_lock),
            contentDescription = null,
            tint = Muted,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun ProgressRing(progress: Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeWidth = 8.dp.toPx()
        val inset = strokeWidth / 2
        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
        drawArc(
            color = RingTrack,
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = strokeWidth)
        )
        drawArc(
            color = DeepGreen,
            startAngle = -90f,
            sweepAngle = 360f * progress,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun StepConnector() {
    Box(
        modifier = Modifier
            .width(24.dp)
            .height(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(1.5.dp)
                .height(14.dp)
                .background(LineColor)
        )
    }
}

@Composable
private fun StepRow(step: ProcessingStep) {
    Row(verticalAlignment = Alignment.Top) {
        StepIndicator(step.state)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = step.title,
                fontSize = 14.sp,
                lineHeight = 19.sp,
                fontWeight = when (step.state) {
                    StepState.PENDING -> FontWeight.Medium
                    else -> FontWeight.Bold
                },
                color = when (step.state) {
                    StepState.DONE -> InkBlack
                    StepState.ACTIVE -> DeepGreen
                    StepState.PENDING -> PendingText
                }
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = step.subtitle,
                fontSize = 11.sp,
                color = if (step.state == StepState.PENDING) PendingText else Muted
            )
        }
    }
}

@Composable
private fun StepIndicator(state: StepState) {
    when (state) {
        StepState.DONE -> Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(DeepGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = "Done",
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
        }

        StepState.ACTIVE -> Canvas(modifier = Modifier.size(24.dp)) {
            val strokeWidth = 2.5.dp.toPx()
            val inset = strokeWidth / 2
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            drawArc(
                color = RingTrack,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth)
            )
            drawArc(
                color = DeepGreen,
                startAngle = -90f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        StepState.PENDING -> Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .border(1.5.dp, CardBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(CardBorder)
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
private fun ProcessingScreenPreview() {
    ProcessingScreen()
}