package kh.edu.rupp.studyspark.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kh.edu.rupp.studyspark.R
import kh.edu.rupp.studyspark.core.ui.theme.BottomBarBg
import kh.edu.rupp.studyspark.core.ui.theme.DeepGreen
import kh.edu.rupp.studyspark.core.ui.theme.LightGreen
import kh.edu.rupp.studyspark.core.ui.theme.Muted

@Composable
fun StudySparkBottomBar(
    selectedTab: String,
    onTabSelected: (String) -> Unit
){
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BottomBarBg)
            .navigationBarsPadding()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomBarItem("Home", R.drawable.ic_home, selectedTab == "Home") { onTabSelected("Home") }
        BottomBarItem("Materials", R.drawable.ic_materials, selectedTab == "Materials") { onTabSelected("Materials") }
        BottomBarItem("ME", R.drawable.ic_person, selectedTab == "ME") { onTabSelected("ME") }
    }
}

@Composable
private fun BottomBarItem(label: String, iconRes: Int, selected: Boolean, onClick: () -> Unit) {
    val tint = if(selected) DeepGreen else Muted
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