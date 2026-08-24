package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.KhiterDarkBackground
import com.example.ui.theme.KhiterDarkBorder
import com.example.ui.theme.KhiterDarkCard
import com.example.ui.theme.KhiterDarkSurfaceElevated
import com.example.ui.theme.KhiterGold
import com.example.ui.theme.KhiterGoldLight
import com.example.ui.theme.KhiterSerif
import com.example.ui.theme.KhiterTextMuted
import com.example.ui.theme.KhiterTextPrimary
import com.example.ui.theme.KhiterTextSecondary

@Composable
fun AuthScreen(
    isArabic: Boolean,
    onAuthSuccess: () -> Unit,
    onGuestLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isSignUp by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KhiterDarkBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Logo Crest
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF13192B))
                    .border(2.dp, KhiterGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "K",
                    fontFamily = KhiterSerif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 40.sp,
                    color = KhiterGoldLight
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "KHITER STORE",
                fontFamily = KhiterSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = Color.White,
                letterSpacing = 2.sp
            )

            Text(
                text = if (isSignUp) {
                    if (isArabic) "إنشاء حساب قارئ جديد" else "Create your reader account"
                } else {
                    if (isArabic) "مرحباً بعودتك إلى مكتبتك" else "Welcome back to your library"
                },
                fontSize = 14.sp,
                color = KhiterTextSecondary,
                modifier = Modifier.padding(top = 6.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Form Inputs
            if (isSignUp) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(if (isArabic) "الاسم الكامل" else "Full Name") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Name",
                            tint = KhiterGold
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = KhiterDarkCard,
                        unfocusedContainerColor = KhiterDarkCard,
                        focusedBorderColor = KhiterGold,
                        unfocusedBorderColor = KhiterDarkBorder,
                        focusedTextColor = KhiterTextPrimary,
                        unfocusedTextColor = KhiterTextPrimary,
                        focusedLabelColor = KhiterGold,
                        unfocusedLabelColor = KhiterTextMuted
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth().testTag("auth_email_input"),
                label = { Text(if (isArabic) "البريد الإلكتروني" else "Email Address") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "Email",
                        tint = KhiterGold
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = KhiterDarkCard,
                    unfocusedContainerColor = KhiterDarkCard,
                    focusedBorderColor = KhiterGold,
                    unfocusedBorderColor = KhiterDarkBorder,
                    focusedTextColor = KhiterTextPrimary,
                    unfocusedTextColor = KhiterTextPrimary,
                    focusedLabelColor = KhiterGold,
                    unfocusedLabelColor = KhiterTextMuted
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth().testTag("auth_password_input"),
                label = { Text(if (isArabic) "كلمة المرور" else "Password") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Password",
                        tint = KhiterGold
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Toggle password",
                            tint = KhiterTextMuted
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = KhiterDarkCard,
                    unfocusedContainerColor = KhiterDarkCard,
                    focusedBorderColor = KhiterGold,
                    unfocusedBorderColor = KhiterDarkBorder,
                    focusedTextColor = KhiterTextPrimary,
                    unfocusedTextColor = KhiterTextPrimary,
                    focusedLabelColor = KhiterGold,
                    unfocusedLabelColor = KhiterTextMuted
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Primary Action Button (Gold Pill)
            Button(
                onClick = onAuthSuccess,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("auth_submit_button"),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = KhiterGold,
                    contentColor = Color.Black
                )
            ) {
                Text(
                    text = if (isSignUp) {
                        if (isArabic) "إنشاء الحساب والمتابعة" else "Create Account"
                    } else {
                        if (isArabic) "تسجيل الدخول" else "Sign In"
                    },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Toggle between login and sign up
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isSignUp) {
                        if (isArabic) "لديك حساب بالفعل؟ " else "Already have an account? "
                    } else {
                        if (isArabic) "ليس لديك حساب؟ " else "Don't have an account? "
                    },
                    fontSize = 13.sp,
                    color = KhiterTextSecondary
                )
                Text(
                    text = if (isSignUp) {
                        if (isArabic) "تسجيل الدخول" else "Sign In"
                    } else {
                        if (isArabic) "إنشاء حساب" else "Sign Up"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = KhiterGold,
                    modifier = Modifier
                        .clickable { isSignUp = !isSignUp }
                        .padding(4.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Divider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = KhiterDarkBorder)
                Text(
                    text = if (isArabic) " أو عبر " else " OR CONTINUE WITH ",
                    fontSize = 10.sp,
                    color = KhiterTextMuted,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = KhiterDarkBorder)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Social Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(KhiterDarkSurfaceElevated)
                        .border(1.dp, KhiterDarkBorder, RoundedCornerShape(12.dp))
                        .clickable { onAuthSuccess() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Google",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(KhiterDarkSurfaceElevated)
                        .border(1.dp, KhiterDarkBorder, RoundedCornerShape(12.dp))
                        .clickable { onAuthSuccess() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Apple",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Guest Mode
        Text(
            text = if (isArabic) "تصفح كزائر بدون حساب" else "Continue as Guest",
            fontSize = 13.sp,
            color = KhiterTextSecondary,
            modifier = Modifier
                .clickable { onGuestLogin() }
                .padding(vertical = 12.dp)
                .testTag("guest_login_link")
        )
    }
}
