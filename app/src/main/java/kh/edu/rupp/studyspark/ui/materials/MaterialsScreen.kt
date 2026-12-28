package kh.edu.rupp.studyspark.ui.materials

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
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
private val BottomBarBg = Color(0xFFF3F1E8)
private val DashColor = Color(0xFFB9C9B6)

data class MaterialItem(
    val title: String,
    val meta: String,
    val statusLabel: String,
    val actionLabel: String = "",
    val featured: Boolean = false
)

private val Filters = listOf("All (8)", "PDFs (4)", "Images (2)", "Notes (2)")

private val DefaultMaterials = listOf(
    MaterialItem(
        title = "Introduction to Artificial Intelligence",
        meta = "PDF • 24 Pages • Uploaded 2 hrs ago",
        statusLabel = "Ready • AI Analyzed",
        featured = true
    ),
    MaterialItem(
        title = "Database Management Systems",
        meta = "PDF • 18 Pages • Uploaded yesterday",
        statusLabel = "Summary Ready",
        actionLabel = "View Study Deck"
    ),
    MaterialItem(
        title = "Computer Networks.pdf",
        meta = "PDF • 42 Pages • Uploaded Oct 12",
        statusLabel = "Ready",
        actionLabel = "Generate Quiz"
    ),
    MaterialItem(
        title = "Software Engineering.pdf",
        meta = "PDF • 30 Pages • Uploaded Oct 8",
        statusLabel = "Ready",
        actionLabel = "Study Flashcards"
    )
)

@Composable
fun MaterialsScreen(
    materials: List<MaterialItem> = DefaultMaterials,
    onBack: () -> Unit = {},
    onAddMaterial: () -> Unit = {},
    onDropZone: () -> Unit = {},
    onOpenMaterial: (MaterialItem) -> Unit = {},
    onMore: (MaterialItem) -> Unit = {},
    onAction: (MaterialItem, String) -> Unit = { _, _ -> },
    onBrowseArchive: () -> Unit = {},
    onTabSelected: (String) -> Unit = {}
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(Filters.first()) }
    var selectedTab by remember { mutableStateOf("Materials") }

    val visible = materials.filter { it.title.contains(query, ignoreCase = true) }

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

            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = "Back",
                tint = DeepGreen,
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onBack() }
            )

            Spacer(Modifier.height(14.dp))

            // Title row + Add Material button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "My Materials",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        color = InkBlack
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Your learning resources in one place.",
                        fontSize = 12.sp,
                        color = Muted
                    )
                }
                Spacer(Modifier.width(12.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(DeepGreen)
                        .clickable { onAddMaterial() }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Add\nMaterial",
                        fontSize = 12.sp,
                        lineHeight = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Search bar
            val searchShape = RoundedCornerShape(20.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(searchShape)
                    .background(CardBg)
                    .border(1.dp, CardBorder, searchShape)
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
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 14.sp, color = InkBlack),
                    cursorBrush = SolidColor(DeepGreen),
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (query.isEmpty()) {
                                Text(
                                    text = "Search your materials...",
                                    fontSize = 14.sp,
                                    color = Muted
                                )
                            }
                            innerTextField()
                        }
                    }
                )
            }

            Spacer(Modifier.height(14.dp))

            // Filter chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Filters.forEach { label ->
                    FilterChip(
                        label = label,
                        selected = label == filter,
                        onClick = { filter = label }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Drop zone
            val dropShape = RoundedCornerShape(18.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(dropShape)
                    .background(PanelGreen.copy(alpha = 0.5f))
                    .clickable { onDropZone() }
                    .drawBehind {
                        drawRoundRect(
                            color = DashColor,
                            cornerRadius = CornerRadius(18.dp.toPx()),
                            style = Stroke(
                                width = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
                            )
                        )
                    }
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_cloud_upload),
                    contentDescription = null,
                    tint = DeepGreen,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Drop lecture slides or syllabus here",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkBlack
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Supports PDF, DOCX, or scans up to 50MB",
                        fontSize = 11.sp,
                        color = Muted
                    )
                }
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_right),
                    contentDescription = null,
                    tint = Muted,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            // Material cards
            if (visible.isEmpty()) {
                Text(
                    text = "No materials found.",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    textAlign = TextAlign.Center,
                    fontSize = 14.sp,
                    color = Muted
                )
            } else {
                visible.forEachIndexed { index, item ->
                    if (index > 0) Spacer(Modifier.height(14.dp))
                    if (item.featured) {
                        FeaturedMaterialCard(
                            item = item,
                            onClick = { onOpenMaterial(item) },
                            onMore = { onMore(item) },
                            onAction = { name -> onAction(item, name) }
                        )
                    } else {
                        MaterialCard(
                            item = item,
                            onClick = { onOpenMaterial(item) },
                            onMore = { onMore(item) },
                            onAction = { onAction(item, item.actionLabel) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Archive footer
            Text(
                text = buildAnnotatedString {
                    append("Looking for archived semesters? ")
                    withStyle(
                        SpanStyle(
                            color = DeepGreen,
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.Underline
                        )
                    ) { append("Browse Archive") }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onBrowseArchive() },
                textAlign = TextAlign.Center,
                fontSize = 12.sp,
                color = Muted
            )

            Spacer(Modifier.height(20.dp))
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
private fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Box(
        modifier = Modifier
            .clip(shape)
            .background(if (selected) DeepGreen else Cream)
            .border(1.dp, if (selected) DeepGreen else CardBorder, shape)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = if (selected) Color.White else InkBlack,
            maxLines = 1
        )
    }
}

@Composable
private fun FeaturedMaterialCard(
    item: MaterialItem,
    onClick: () -> Unit,
    onMore: () -> Unit,
    onAction: (String) -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(CardBg)
            .border(1.dp, CardBorder, shape)
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        CardHeader(
            item = item,
            iconBg = DeepGreen,
            iconTint = Color.White,
            onMore = onMore
        )

        Spacer(Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            StatusChip(
                label = item.statusLabel,
                iconRes = R.drawable.ic_sparkle
            )
            Spacer(Modifier.width(10.dp))
            Text(text = "High comprehension", fontSize = 11.sp, color = Muted)
        }

        Spacer(Modifier.height(14.dp))
        HorizontalDivider(color = CardBorder)
        Spacer(Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ToolChip("Summary", R.drawable.ic_description) { onAction("Summary") }
            ToolChip("Quiz (15 Qs)", R.drawable.ic_quiz) { onAction("Quiz") }
            ToolChip("Flashcards", R.drawable.ic_flashcards) { onAction("Flashcards") }
        }
    }
}

@Composable
private fun MaterialCard(
    item: MaterialItem,
    onClick: () -> Unit,
    onMore: () -> Unit,
    onAction: () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(CardBg)
            .border(1.dp, CardBorder, shape)
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        CardHeader(
            item = item,
            iconBg = LightGreen,
            iconTint = DeepGreen,
            onMore = onMore
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StatusChip(
                label = item.statusLabel,
                iconRes = R.drawable.ic_check_circle
            )
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onAction() }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.actionLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepGreen
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_forward),
                    contentDescription = null,
                    tint = DeepGreen,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun CardHeader(
    item: MaterialItem,
    iconBg: Color,
    iconTint: Color,
    onMore: () -> Unit
) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_description),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = InkBlack,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Text(text = item.meta, fontSize = 11.sp, color = Muted)
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            painter = painterResource(R.drawable.ic_more_vert),
            contentDescription = "More options",
            tint = Muted,
            modifier = Modifier
                .size(20.dp)
                .clickable { onMore() }
        )
    }
}

@Composable
private fun StatusChip(label: String, iconRes: Int) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(LightGreen)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = DeepGreen,
            modifier = Modifier.size(14.dp)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = DeepGreen,
            maxLines = 1
        )
    }
}

@Composable
private fun ToolChip(label: String, iconRes: Int, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(PanelGreen)
            .border(1.dp, PanelBorder, shape)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = DeepGreen,
            modifier = Modifier.size(14.dp)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = InkBlack,
            maxLines = 1
        )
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
private fun MaterialsScreenPreview() {
    MaterialsScreen()
}