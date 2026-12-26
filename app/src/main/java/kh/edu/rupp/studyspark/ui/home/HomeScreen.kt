package kh.edu.rupp.studyspark.ui.home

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

private val Cream = Color(0xFFFFFBF2)
private val DeepGreen = Color(0xFF1F5A4A)
private val InkBlack = Color(0xFF1B1B1B)
private val Muted = Color(0xFF6B6B63)
private val CardBg = Color(0xFFF7F5EC)
private val CardBorder = Color(0xFFD9D6C8)
private val LightGreen = Color(0xFFDCE8D8)
private val RingTrack = Color(0xFFDCE6D9)
private val BottomBarBg = Color(0xFFF3F1E8)

private fun Modifier.card(): Modifier {
    val shape = RoundedCornerShape(24.dp)
    return this
        .clip(shape)
        .background(CardBg)
        .border(1.dp, CardBorder, shape)
}

@Composable
fun HomeScreen(
    userName: String = "Student",
    onAddMaterial: () -> Unit = {},
    onViewAll: () -> Unit = {},
    onOpenMaterial: () -> Unit = {},
    onSearchClick: () -> Unit = {},
    onTabSelected: (String) -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf("Home") }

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
            Spacer(Modifier.height(28.dp))

            Text(
                text = "Welcome back, $userName.",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = InkBlack
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Small steps. Lasting discoveries.",
                fontSize = 13.sp,
                color = DeepGreen
            )

            Spacer(Modifier.height(20.dp))

            // Search bar
            val searchShape = RoundedCornerShape(20.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(searchShape)
                    .background(CardBg)
                    .border(1.dp, CardBorder, searchShape)
                    .clickable { onSearchClick() }
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_search),
                    contentDescription = null,
                    tint = Muted,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "What would you like to learn?",
                    modifier = Modifier.weight(1f),
                    fontSize = 14.sp,
                    color = Muted
                )
                Icon(
                    painter = painterResource(R.drawable.ic_mic),
                    contentDescription = "Voice search",
                    tint = Muted,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            // Add material card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .card()
                    .clickable { onAddMaterial() },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(LightGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_upload_file),
                        contentDescription = null,
                        tint = DeepGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Add Material",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkBlack
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Upload study\ndocs",
                    textAlign = TextAlign.Center,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    color = Muted
                )
            }

            Spacer(Modifier.height(24.dp))

            // Weekly progress header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Weekly Learning Progress",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = InkBlack
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(LightGreen)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_fire),
                        contentDescription = null,
                        tint = DeepGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "5 day streak",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = DeepGreen
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Weekly goal card
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(236.dp)
                        .card()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Weekly Goal",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Muted
                        )
                        Icon(
                            painter = painterResource(R.drawable.ic_refresh),
                            contentDescription = null,
                            tint = DeepGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Box(
                        modifier = Modifier.size(104.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ProgressRing(progress = 0.78f, modifier = Modifier.fillMaxSize())
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "78%",
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = InkBlack
                            )
                            Text(text = "Achieved", fontSize = 11.sp, color = Muted)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "4.2 / 5.5 hrs",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Muted
                    )
                }

                // Stat cards
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        label = "Lessons",
                        iconRes = R.drawable.ic_check_circle,
                        value = "14",
                        unit = null,
                        caption = "Completed this week",
                        modifier = Modifier.height(112.dp)
                    )
                    StatCard(
                        label = "Study Time",
                        iconRes = R.drawable.ic_schedule,
                        value = "18.5",
                        unit = "hrs",
                        caption = "Total learning time",
                        modifier = Modifier.height(112.dp)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // Recent materials header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Recent Materials",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = InkBlack
                )
                Row(
                    modifier = Modifier.clickable { onViewAll() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "View All",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DeepGreen
                    )
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_right),
                        contentDescription = null,
                        tint = DeepGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Recent material row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .card()
                    .clickable { onOpenMaterial() }
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(LightGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_description),
                        contentDescription = null,
                        tint = DeepGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Introduction to Artificial Intelligence",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "Uploaded 2 hrs ago", fontSize = 11.sp, color = Muted)
                        Text(text = "  •  ", fontSize = 11.sp, color = Muted)
                        Text(
                            text = "68% read",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = DeepGreen
                        )
                    }
                }
                Icon(
                    painter = painterResource(R.drawable.ic_more_vert),
                    contentDescription = "More options",
                    tint = Muted,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.height(24.dp))
        }

        // Bottom navigation bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BottomBarBg)
                .navigationBarsPadding()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomItem(
                label = "Home",
                iconRes = R.drawable.ic_home,
                selected = selectedTab == "Home",
                onClick = {
                    selectedTab = "Home"
                    onTabSelected("Home")
                }
            )
            BottomItem(
                label = "Materials",
                iconRes = R.drawable.ic_materials,
                selected = selectedTab == "Materials",
                onClick = {
                    selectedTab = "Materials"
                    onTabSelected("Materials")
                }
            )
            BottomItem(
                label = "ME",
                iconRes = R.drawable.ic_person,
                selected = selectedTab == "ME",
                onClick = {
                    selectedTab = "ME"
                    onTabSelected("ME")
                }
            )
        }
    }
}

@Composable
private fun ProgressRing(progress: Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeWidth = 12.dp.toPx()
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
private fun StatCard(
    label: String,
    iconRes: Int,
    value: String,
    unit: String?,
    caption: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .card()
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Muted
            )
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = DeepGreen,
                modifier = Modifier.size(18.dp)
            )
        }
        Column {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = InkBlack
                )
                if (unit != null) {
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = unit,
                        fontSize = 12.sp,
                        color = Muted,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }
            }
            Text(text = caption, fontSize = 11.sp, color = InkBlack)
        }
    }
}

@Composable
private fun BottomItem(
    label: String,
    iconRes: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val tint = if (selected) DeepGreen else Muted
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .then(if (selected) Modifier.background(LightGreen) else Modifier)
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = tint
        )
    }
}

@Preview(
    name = "Pixel 9 Pro",
    device = "id:pixel_9_pro",
    showSystemUi = true
)
@Composable
private fun HomeScreenPreview() {
    HomeScreen()
}