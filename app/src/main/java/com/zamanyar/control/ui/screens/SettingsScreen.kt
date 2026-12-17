package com.zamanyar.control.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zamanyar.control.data.CalendarType
import com.zamanyar.control.ui.theme.BrandPrimary
import com.zamanyar.control.ui.theme.SoftBorder
import com.zamanyar.control.ui.theme.SuccessBg
import com.zamanyar.control.ui.theme.SuccessGreen
import com.zamanyar.control.ui.theme.TextPrimary
import com.zamanyar.control.ui.theme.TextSecondary
import com.zamanyar.control.util.CalendarDateHelper
import java.util.Calendar

@Composable
fun SettingsScreen(
    customLockMessage: String,
    calendarType: CalendarType,
    hasUsagePermission: Boolean,
    hasOverlayPermission: Boolean,
    hasVpnPermission: Boolean,
    hasNotificationPermission: Boolean,
    ignoringBatteryOptimizations: Boolean,
    onSaveCustomLockMessage: (String) -> Unit,
    onChangeCalendarType: (CalendarType) -> Unit,
    onRequestUsagePermission: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onRequestVpnPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onRequestBatteryOptimization: () -> Unit,
    onChangePinClick: () -> Unit
) {
    var messageDraft by remember(customLockMessage) { mutableStateOf(customLockMessage) }
    var savedNotice by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Calendar Type Setting Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SoftBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = BrandPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "تقویم برنامه‌ریزی و چک‌لیست",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "نمایش تاریخ در صفحه برنامه‌ریزی، خانه و چک‌لیست صفحه قفل:",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = calendarType == CalendarType.SHAMSI,
                            onClick = { onChangeCalendarType(CalendarType.SHAMSI) },
                            label = { Text("شمسی", fontSize = 12.5.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = calendarType == CalendarType.GREGORIAN,
                            onClick = { onChangeCalendarType(CalendarType.GREGORIAN) },
                            label = { Text("میلادی", fontSize = 12.5.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = calendarType == CalendarType.BOTH,
                            onClick = { onChangeCalendarType(CalendarType.BOTH) },
                            label = { Text("هر دو", fontSize = 12.5.sp, fontWeight = FontWeight.Bold) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, SoftBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "پیش‌نمایش امروز: ${CalendarDateHelper.formatDateFull(Calendar.getInstance(), calendarType)}",
                            fontSize = 12.5.sp,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Custom Lock Message Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SoftBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Message,
                            contentDescription = null,
                            tint = BrandPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "پیام دلخواه هنگام اتمام مهلت",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "این پیام هنگام قفل شدن برنامه (همراه با چک‌لیست روزانه) به مخاطب نمایش داده می‌شود.",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = messageDraft,
                        onValueChange = {
                            messageDraft = it
                            savedNotice = false
                        },
                        placeholder = {
                            Text(
                                text = "مثلاً: عزیزم وقت استفاده تمام شد، کمی استراحت کن!",
                                fontSize = 13.sp
                            )
                        },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            onSaveCustomLockMessage(messageDraft)
                            savedNotice = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (savedNotice) "پیام ذخیره شد ✓" else "ذخیره پیام",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "مجوزهای مورد نیاز اندروید ۱۴",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.padding(bottom = 2.dp)
            )
            Text(
                text = "این مجوزها فقط یک‌بار هنگام راه‌اندازی اولیه لازم هستند.",
                fontSize = 12.5.sp,
                color = TextSecondary
            )
        }

        item {
            PermissionRowCard(
                title = "دسترسی آمار استفاده برنامه‌ها",
                subtitle = "برای تشخیص برنامه باز و محاسبه زمان روزانه",
                icon = Icons.Rounded.BarChart,
                granted = hasUsagePermission,
                onGrant = onRequestUsagePermission
            )
        }

        item {
            PermissionRowCard(
                title = "نمایش روی سایر برنامه‌ها",
                subtitle = "برای نمایش صفحه قفل و چک‌لیست هنگام پایان مهلت",
                icon = Icons.Rounded.Layers,
                granted = hasOverlayPermission,
                onGrant = onRequestOverlayPermission
            )
        }

        item {
            PermissionRowCard(
                title = "مجوز VPN محلی کنترل اینترنت",
                subtitle = "برای قطع اینترنت هنگام رسیدن به سقف حجم یا ساعت",
                icon = Icons.Rounded.VpnKey,
                granted = hasVpnPermission,
                onGrant = onRequestVpnPermission
            )
        }

        item {
            PermissionRowCard(
                title = "مجوز نمایش اعلان‌ها",
                subtitle = "برای پایداری سرویس محافظت در پس‌زمینه",
                icon = Icons.Rounded.Notifications,
                granted = hasNotificationPermission,
                onGrant = onRequestNotificationPermission
            )
        }

        item {
            PermissionRowCard(
                title = "غیرفعال کردن محدودیت باتری (مهم در شیائومی)",
                subtitle = "جلوگیری از بسته شدن خودکار برنامه در پس‌زمینه",
                icon = Icons.Rounded.BatteryChargingFull,
                granted = ignoringBatteryOptimizations,
                onGrant = onRequestBatteryOptimization
            )
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SoftBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = BrandPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "امنیت برنامه",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onChangePinClick,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("تغییر رمز عبور (حروف و اعداد نامحدود)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionRowCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    granted: Boolean,
    onGrant: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, if (granted) SuccessGreen.copy(alpha = 0.35f) else SoftBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (granted) SuccessGreen else BrandPrimary,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (granted) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SuccessBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = SuccessGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "فعال",
                            color = SuccessGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                FilledTonalButton(
                    onClick = onGrant,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("فعالسازی", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
