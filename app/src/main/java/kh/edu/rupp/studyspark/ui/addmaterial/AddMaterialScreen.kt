package kh.edu.rupp.studyspark.ui.addmaterial

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.AlertDialog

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

enum class MaterialSource { PDF, IMAGE, TEXT }

@Composable
fun AddMaterialScreen(
    initialSelected: MaterialSource? = null,
    contextName: String = "Introduction to Artificial Intelligence",
    onClose: () -> Unit = {},
    onChangeContext: () -> Unit = {},
    onContinue: (MaterialSource) -> Unit = {},
    onCancel: () -> Unit = {}
) {
    var selected by remember { mutableStateOf(initialSelected) }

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

            // Close button
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Cream)
                    .border(1.dp, CardBorder, CircleShape)
                    .clickable { onClose() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = "Close",
                    tint = InkBlack,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.height(28.dp))

            Text(
                text = "Add new material",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = InkBlack
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Choose how you want to add your study resources.",
                fontSize = 14.sp,
                color = Muted
            )

            Spacer(Modifier.height(20.dp))

            MaterialOption(
                iconRes = R.drawable.ic_pdf,
                title = "Upload PDF",
                description = "Select PDF documents, lecture slides, syllabus, or academic papers.",
                tag = "Up to 50MB",
                selected = selected == MaterialSource.PDF,
                contextName = contextName,
                onChangeContext = onChangeContext,
                onClick = { selected = MaterialSource.PDF }
            )
            Spacer(Modifier.height(14.dp))
            MaterialOption(
                iconRes = R.drawable.ic_add_photo,
                title = "Upload Image",
                description = "Upload photos of handwritten notes, textbook pages, or whiteboards.",
                tag = "JPG, PNG • OCR Enabled",
                selected = selected == MaterialSource.IMAGE,
                contextName = contextName,
                onChangeContext = onChangeContext,
                onClick = { selected = MaterialSource.IMAGE }
            )
            Spacer(Modifier.height(14.dp))
            MaterialOption(
                iconRes = R.drawable.ic_edit_note,
                title = "Add Text",
                description = "Write or paste study notes, lecture transcripts, or articles manually.",
                tag = "Plain text or Markdown",
                selected = selected == MaterialSource.TEXT,
                contextName = contextName,
                onChangeContext = onChangeContext,
                onClick = { selected = MaterialSource.TEXT }
            )

            Spacer(Modifier.height(18.dp))

            // Info notice
            val noticeShape = RoundedCornerShape(16.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(noticeShape)
                    .background(PanelGreen)
                    .border(1.dp, PanelBorder, noticeShape)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_sparkle),
                    contentDescription = null,
                    tint = DeepGreen,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "Materials are automatically partitioned into active study cards and practice flashcards.",
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = InkBlack
                )
            }

            Spacer(Modifier.height(24.dp))
        }

        // Bottom actions
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(BottomBarBg)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = { selected?.let(onContinue) },
                enabled = selected != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepGreen,
                    disabledContainerColor = DeepGreen.copy(alpha = 0.55f),
                    disabledContentColor = Color.White.copy(alpha = 0.85f)
                )
            ) {
                Text("Continue", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.width(8.dp))
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_forward),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Cancel",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Muted,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onCancel() }
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun MaterialOption(
    iconRes: Int,
    title: String,
    description: String,
    tag: String,
    selected: Boolean,
    contextName: String,
    onChangeContext: () -> Unit,
    onClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        MaterialOptionCard(
            iconRes = iconRes,
            title = title,
            description = description,
            tag = tag,
            selected = selected,
            onClick = onClick
        )
        if (selected) {
            Spacer(Modifier.height(10.dp))
            ContextStrip(
                contextName = contextName,
                onChange = onChangeContext
            )
        }
    }
}

@Composable
private fun ContextStrip(
    contextName: String,
    onChange: () -> Unit
) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(PanelGreen)
            .border(1.dp, PanelBorder, shape)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_description),
            contentDescription = null,
            tint = DeepGreen,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "Context: $contextName",
            modifier = Modifier.weight(1f),
            fontSize = 12.sp,
            color = InkBlack,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "Change",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = DeepGreen,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { onChange() }
        )
    }
    Text(
        text = "",
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = DeepGreen,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onChange() }
    )
}

@Composable
private fun MaterialOptionCard(
    iconRes: Int,
    title: String,
    description: String,
    tag: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(CardBg)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) DeepGreen else CardBorder,
                shape = shape
            )
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(LightGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = DeepGreen,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = InkBlack
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = description,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = Muted
            )
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(LightGreen)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = tag,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = DeepGreen
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        SelectionMark(selected = selected)
    }
}

@Composable
private fun SelectionMark(selected: Boolean) {
    if (selected) {
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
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
                .padding(top = 2.dp)
                .size(22.dp)
                .clip(CircleShape)
                .border(1.5.dp, CardBorder, CircleShape)
        )
    }
}

@Preview(
    name = "Pixel 9 Pro",
    device = "id:pixel_9_pro",
    showSystemUi = true
)
@Composable
private fun AddMaterialScreenPreview() {
    AddMaterialScreen()
}

@Preview(
    name = "Pixel 9 Pro - PDF selected",
    device = "id:pixel_9_pro",
    showSystemUi = true
)
@Composable
private fun AddMaterialScreenSelectedPreview() {
    AddMaterialScreen(initialSelected = MaterialSource.PDF)
}