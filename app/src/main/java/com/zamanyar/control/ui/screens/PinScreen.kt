package com.zamanyar.control.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zamanyar.control.ui.theme.BrandPrimary
import com.zamanyar.control.ui.theme.DangerRed
import com.zamanyar.control.ui.theme.SuccessGreen
import com.zamanyar.control.ui.theme.SurfaceBackground
import com.zamanyar.control.ui.theme.TextPrimary
import com.zamanyar.control.ui.theme.TextSecondary
import com.zamanyar.control.ui.theme.WarningAmber
import com.zamanyar.control.util.PersianFormat

@Composable
fun PinScreen(
    isSetupMode: Boolean,
    canCancelSetup: Boolean = false,
    onCancelSetup: () -> Unit = {},
    onPinVerified: () -> Unit,
    onVerifyPin: (String) -> Boolean,
    onSaveNewPin: (String) -> Unit
) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(isSetupMode) {
        try {
            focusRequester.requestFocus()
        } catch (_: Exception) {
        }
    }

    fun evaluateStrength(pw: String): Triple<String, Color, Float> {
        if (pw.isEmpty()) return Triple("", Color.Transparent, 0f)
        val hasLetter = pw.any { it.isLetter() }
        val hasDigit = pw.any { it.isDigit() }
        val hasSymbol = pw.any { !it.isLetterOrDigit() }
        val hasUpperAndLower = pw.any { it.isUpperCase() } && pw.any { it.isLowerCase() }

        var score = 0
        if (pw.length >= 4) score++
        if (pw.length >= 8) score++
        if (pw.length >= 12) score++
        if (hasLetter && hasDigit) score++
        if (hasSymbol || hasUpperAndLower) score++

        return when {
            pw.length < 4 -> Triple("خیلی کوتاه (حداقل ۴ کاراکتر)", DangerRed, 0.2f)
            score <= 2 -> Triple("امنیت معمولی", WarningAmber, 0.45f)
            score == 3 -> Triple("امنیت خوب", BrandPrimary, 0.75f)
            else -> Triple("امنیت بسیار قوی", SuccessGreen, 1.0f)
        }
    }

    fun handleSubmit() {
        if (isSetupMode) {
            if (password.length < 4) {
                errorMsg = "رمز عبور باید حداقل ۴ کاراکتر باشد"
                return
            }
            if (password != confirmPassword) {
                errorMsg = "رمز عبور و تکرار آن یکسان نیستند"
                return
            }
            onSaveNewPin(password)
            onPinVerified()
        } else {
            if (password.isEmpty()) {
                errorMsg = "لطفاً رمز عبور را وارد کنید"
                return
            }
            if (onVerifyPin(password)) {
                onPinVerified()
            } else {
                errorMsg = "رمز عبور اشتباه است"
                password = ""
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBackground)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFFDBEAFE),
            modifier = Modifier.size(76.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isSetupMode) Icons.Rounded.Shield else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = BrandPrimary,
                    modifier = Modifier.size(38.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = if (isSetupMode) "تعیین رمز عبور ZamanYar" else "ورود به ZamanYar",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (isSetupMode) {
                "می‌توانید ترکیبی از حروف، اعداد و علائم بدون محدودیت طول (مثلاً ۱۵ کاراکتر یا بیشتر) انتخاب کنید"
            } else {
                "برای دسترسی به تنظیمات، رمز عبور والدین را وارد کنید"
            },
            fontSize = 13.5.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(26.dp))

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    errorMsg = ""
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                singleLine = true,
                textStyle = TextStyle(fontSize = 17.sp),
                shape = RoundedCornerShape(16.dp),
                placeholder = {
                    Text(
                        text = if (isSetupMode) "رمز دلخواه (حروف + عدد + علامت)" else "رمز عبور...",
                        fontSize = 14.sp
                    )
                },
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = if (isSetupMode) ImeAction.Next else ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { if (!isSetupMode) handleSubmit() }
                ),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) {
                                Icons.Rounded.VisibilityOff
                            } else {
                                Icons.Rounded.Visibility
                            },
                            contentDescription = if (passwordVisible) "مخفی کردن رمز" else "نمایش رمز"
                        )
                    }
                }
            )
        }

        if (isSetupMode) {
            val (strengthLabel, strengthColor, strengthProgress) = evaluateStrength(password)
            if (password.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strengthLabel,
                        fontSize = 12.sp,
                        color = strengthColor,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${PersianFormat.num(password.length)} کاراکتر",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                LinearProgressIndicator(
                    progress = { strengthProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = strengthColor,
                    trackColor = Color(0xFFE2E8F0)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        errorMsg = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 17.sp),
                    shape = RoundedCornerShape(16.dp),
                    placeholder = {
                        Text(text = "تکرار رمز عبور...", fontSize = 14.sp)
                    },
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { handleSubmit() }
                    )
                )
            }
        }

        if (errorMsg.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = errorMsg,
                color = DangerRed,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Button(
            onClick = { handleSubmit() },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                text = if (isSetupMode) "ذخیره رمز و ورود" else "ورود به برنامه",
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp
            )
        }

        if (canCancelSetup) {
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = onCancelSetup) {
                Text(text = "انصراف", color = TextSecondary, fontSize = 14.sp)
            }
        }
    }
}
