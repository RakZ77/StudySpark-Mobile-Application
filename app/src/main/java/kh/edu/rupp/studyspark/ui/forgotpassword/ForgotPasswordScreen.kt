package kh.edu.rupp.studyspark.ui.forgotpassword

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kh.edu.rupp.studyspark.R

private val Cream = Color(0xFFFFFBF2)
private val DeepGreen = Color(0xFF1F5A4A)
private val InkBlack = Color(0xFF1B1B1B)
private val Muted = Color(0xFF6B6B63)
private val FieldBg = Color(0xFFF3F1E8)
private val FieldBorder = Color(0xFFD9D6C8)
private val RingOuter = Color(0xFFEEF3EA)
private val RingInner = Color(0xFFE0EAD9)
private val RingBorder = Color(0xFFCFDDCB)
private val NoticeBg = Color(0xFFE6EFE6)
private val NoticeBorder = Color(0xFFCCDCCD)
private val BadgeBg = Color(0xFFCFE3CF)

@Composable
fun ForgotPasswordScreen(
    initialSent: Boolean = false,
    onSendResetLink: (email: String) -> Unit = {},
    onBackToLogin: () -> Unit = {}
) {
    var email by remember { mutableStateOf("") }
    var sent by remember { mutableStateOf(initialSent) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = FieldBg,
        unfocusedContainerColor = FieldBg,
        focusedBorderColor = DeepGreen,
        unfocusedBorderColor = FieldBorder,
        cursorColor = DeepGreen
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(56.dp))

        // TODO: HERO ILLUSTRATION
        // This is built from shapes and icons. If you have the artwork as an image,
        // delete this whole Box and use:
        //
        // Image(
        //     painter = painterResource(R.drawable.your_hero_name),
        //     contentDescription = null,
        //     modifier = Modifier.size(150.dp)
        // )
        //
        // Remember to import androidx.compose.foundation.Image
        Box(
            modifier = Modifier.size(150.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .clip(CircleShape)
                    .background(RingOuter)
                    .border(1.dp, RingBorder, CircleShape)
            )
            Box(
                modifier = Modifier
                    .size(118.dp)
                    .clip(CircleShape)
                    .background(RingInner)
                    .border(1.dp, RingBorder, CircleShape)
            )
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(DeepGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_key),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(38.dp)
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-14).dp, y = 14.dp)
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(BadgeBg)
                    .border(1.dp, RingBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_leaf),
                    contentDescription = null,
                    tint = DeepGreen,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = "Forgot your password?",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            color = InkBlack
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Don't worry. Enter your email and we'll help you reset your password.",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            textAlign = TextAlign.Center,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = Muted
        )

        Spacer(Modifier.height(28.dp))

        Text(
            text = "Email Address",
            modifier = Modifier.fillMaxWidth(),
            fontSize = 13.sp,
            color = InkBlack
        )
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("student@university.edu", color = Muted) },
            leadingIcon = {
                Icon(
                    painter = painterResource(R.drawable.ic_email),
                    contentDescription = null,
                    tint = Muted,
                    modifier = Modifier.size(22.dp)
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            colors = fieldColors
        )

        if (sent) {
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(NoticeBg)
                    .border(1.dp, NoticeBorder, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(BadgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_lock),
                        contentDescription = null,
                        tint = DeepGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "Reset link has been sent to your gmail.\nPlease check your inbox before it expires.",
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = InkBlack
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                sent = true
                onSendResetLink(email)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = DeepGreen)
        ) {
            Text("Send Reset Link", fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.width(8.dp))
            Icon(
                painter = painterResource(R.drawable.ic_arrow_forward),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { onBackToLogin() }
                .padding(horizontal = 8.dp, vertical = 6.dp),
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
                text = "Back to Login",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = DeepGreen
            )
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Preview(
    name = "Pixel 9 Pro",
    device = "id:pixel_9_pro",
    showSystemUi = true
)
@Composable
private fun ForgotPasswordScreenPreview() {
    ForgotPasswordScreen()
}

@Preview(
    name = "Pixel 9 Pro - link sent",
    device = "id:pixel_9_pro",
    showSystemUi = true
)
@Composable
private fun ForgotPasswordScreenSentPreview() {
    ForgotPasswordScreen(initialSent = true)
}