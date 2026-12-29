package kh.edu.rupp.studyspark.ui.profile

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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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

private val MintBg = Color(0xFFEAF6EA)
private val DeepGreen = Color(0xFF1F5A4A)
private val InkBlack = Color(0xFF1B1B1B)
private val Muted = Color(0xFF6B6B63)
private val CardBorder = Color(0xFFD5DDD2)
private val LightGreen = Color(0xFFDCE8D8)
private val BottomBarBg = Color(0xFFE3F0E3)
private val SelectedPill = Color(0xFFD3E2CF)
private val LogoutRed = Color(0xFFB3261E)
private val LogoutBorder = Color(0xFFE2B9B5)

@Composable
fun ProfileScreen(
    userName: String = "Elena Vance",
    initialDarkMode: Boolean = false,
    onNotifications: () -> Unit = {},
    onDarkModeChange: (Boolean) -> Unit = {},
    onHelp: () -> Unit = {},
    onLogOut: () -> Unit = {},
    onTabSelected: (String) -> Unit = {}
) {
    var darkMode by remember { mutableStateOf(initialDarkMode) }
    var selectedTab by remember { mutableStateOf("ME") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MintBg)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(18.dp))

            Text(
                text = "Profile",
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = InkBlack
            )

            Spacer(Modifier.height(22.dp))

            // Profile card
            val cardShape = RoundedCornerShape(24.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(Color.White)
                    .border(1.dp, CardBorder, cardShape)
                    .padding(vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.size(100.dp)) {
                    // TODO: PROFILE PHOTO PLACEHOLDER
                    // Replace the inner Box with your own photo from the drawable folder:
                    //
                    // Image(
                    //     painter = painterResource(R.drawable.profile_photo),
                    //     contentDescription = "Profile photo",
                    //     modifier = Modifier.fillMaxSize().clip(CircleShape),
                    //     contentScale = ContentScale.Crop
                    // )
                    //
                    // Remember to import androidx.compose.foundation.Image and
                    // androidx.compose.ui.layout.ContentScale
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(LightGreen)
                            .border(3.dp, CardBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_person),
                            contentDescription = null,
                            tint = DeepGreen,
                            modifier = Modifier.size(46.dp)
                        )
                    }
                    // Verified badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(DeepGreen)
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = "Verified",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = userName,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = InkBlack
                )
            }

            Spacer(Modifier.height(22.dp))

            Text(
                text = "SETTINGS",
                modifier = Modifier.padding(start = 4.dp),
                fontSize = 11.sp,
                letterSpacing = 1.2.sp,
                fontWeight = FontWeight.Medium,
                color = Muted
            )

            Spacer(Modifier.height(10.dp))

            // Settings card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(Color.White)
                    .border(1.dp, CardBorder, cardShape)
            ) {
                SettingsRow(
                    iconRes = R.drawable.ic_notifications,
                    title = "Notifications",
                    subtitle = "Daily study reminders",
                    onClick = onNotifications,
                    trailing = {
                        Icon(
                            painter = painterResource(R.drawable.ic_chevron_right),
                            contentDescription = null,
                            tint = Muted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                )
                HorizontalDivider(color = CardBorder)
                SettingsRow(
                    iconRes = R.drawable.ic_palette,
                    title = "Dark Mode / Appearance",
                    subtitle = "Sage Academic",
                    onClick = {
                        darkMode = !darkMode
                        onDarkModeChange(darkMode)
                    },
                    trailing = {
                        Switch(
                            checked = darkMode,
                            onCheckedChange = {
                                darkMode = it
                                onDarkModeChange(it)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = DeepGreen,
                                uncheckedThumbColor = Color(0xFF8C8C84),
                                uncheckedTrackColor = Color(0xFFE6E8E3),
                                uncheckedBorderColor = CardBorder
                            )
                        )
                    }
                )
                HorizontalDivider(color = CardBorder)
                SettingsRow(
                    iconRes = R.drawable.ic_help,
                    title = "Help & Support",
                    subtitle = "FAQs and student guides",
                    onClick = onHelp,
                    trailing = {
                        Icon(
                            painter = painterResource(R.drawable.ic_chevron_right),
                            contentDescription = null,
                            tint = Muted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                )
            }

            Spacer(Modifier.height(22.dp))

            // Log out
            val logoutShape = RoundedCornerShape(16.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(logoutShape)
                    .background(Color.White.copy(alpha = 0.6f))
                    .border(1.dp, LogoutBorder, logoutShape)
                    .clickable { onLogOut() },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_logout),
                    contentDescription = null,
                    tint = LogoutRed,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Log Out",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = LogoutRed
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
private fun SettingsRow(
    iconRes: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    trailing: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(LightGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = DeepGreen,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = InkBlack
            )
            Spacer(Modifier.height(2.dp))
            Text(text = subtitle, fontSize = 11.sp, color = Muted)
        }
        Spacer(Modifier.width(8.dp))
        trailing()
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
            .then(if (selected) Modifier.background(SelectedPill) else Modifier)
            .clickable { onClick() }
            .padding(horizontal = 22.dp, vertical = 8.dp),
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
private fun ProfileScreenPreview() {
    ProfileScreen()
}