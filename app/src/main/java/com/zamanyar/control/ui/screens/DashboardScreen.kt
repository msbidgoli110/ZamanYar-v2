package com.zamanyar.control.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zamanyar.control.data.CalendarType
import com.zamanyar.control.data.DailyInternetUsage
import com.zamanyar.control.data.InternetRule
import com.zamanyar.control.ui.theme.BrandPrimary
import com.zamanyar.control.ui.theme.BrandSecondary
import com.zamanyar.control.ui.theme.DangerBg
import com.zamanyar.control.ui.theme.DangerRed
import com.zamanyar.control.ui.theme.SoftBorder
import com.zamanyar.control.ui.theme.SuccessBg
import com.zamanyar.control.ui.theme.SuccessGreen
import com.zamanyar.control.ui.theme.TextPrimary
import com.zamanyar.control.ui.theme.TextSecondary
import com.zamanyar.control.ui.theme.WarningAmber
import com.zamanyar.control.ui.theme.WarningBg
import com.zamanyar.control.util.CalendarDateHelper
import com.zamanyar.control.util.PersianFormat
import java.util.Calendar

@Composable
fun DashboardScreen(
    protectionEnabled: Boolean,
    calendarType: CalendarType,
    todayTasksTotal: Int,
    todayTasksDone: Int,
    restrictedAppsCount: Int,
    internetBlockedAppsCount: Int,
    totalScreenMinutesToday: Int,
    internetRule: InternetRule,
    internetUsage: DailyInternetUsage,
    internetBlockReason: String,
    missingPermissionsCount: Int,
    onToggleProtection: (Boolean) -> Unit,
    onOpenSettingsTab: () -> Unit,
    onOpenInternetTab: () -> Unit,
    onOpenAppsTab: () -> Unit,
    onOpenPlannerTab: () -> Unit
) {
    val todayDateStr = CalendarDateHelper.formatDateFull(Calendar.getInstance(), calendarType)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            val gradientColors = if (protectionEnabled) {
                listOf(Color(0xFF1D4ED8), Color(0xFF2563EB))
            } else {
                listOf(Color(0xFF475569), Color(0xFF64748B))
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.horizontalGradient(gradientColors))
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = todayDateStr,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (protectionEnabled) "محافظت فعال است" else "محافظت خاموش است",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (protectionEnabled) {
                                    "محدودیت برنامه‌ها و اینترنت در حال اجراست"
                                } else {
                                    "برای اعمال محدودیت‌ها، محافظت را روشن کنید"
                                },
                                color = Color.White.copy(alpha = 0.88f),
                                fontSize = 13.sp
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.2f),
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = { onToggleProtection(!protectionEnabled) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = if (protectionEnabled) DangerRed else BrandPrimary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = if (protectionEnabled) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (protectionEnabled) "توقف محافظت" else "شروع محافظت",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        if (missingPermissionsCount > 0) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = WarningBg),
                    border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = WarningAmber,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${PersianFormat.num(missingPermissionsCount)} مجوز سیستمی ناقص است",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = "برای عملکرد دقیق قفل برنامه‌ها و اینترنت، مجوزها را فعال کنید.",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        FilledTonalButton(
                            onClick = onOpenSettingsTab,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(text = "تنظیم", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Daily Checklist Quick Summary Card
        item {
            val checklistProgress = if (todayTasksTotal > 0) {
                (todayTasksDone.toFloat() / todayTasksTotal).coerceIn(0f, 1f)
            } else 0f

            Card(
                onClick = onOpenPlannerTab,
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SoftBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Checklist,
                                contentDescription = null,
                                tint = BrandSecondary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "چک‌لیست روزانه",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = TextPrimary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (todayTasksTotal > 0 && todayTasksDone == todayTasksTotal) SuccessBg else Color(0xFFF1F5F9)
                        ) {
                            Text(
                                text = if (todayTasksTotal == 0) {
                                    "تنظیم برنامه"
                                } else {
                                    "${PersianFormat.num(todayTasksDone)} از ${PersianFormat.num(todayTasksTotal)} انجام شد"
                                },
                                color = if (todayTasksTotal > 0 && todayTasksDone == todayTasksTotal) SuccessGreen else TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (todayTasksTotal > 0) {
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { checklistProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = SuccessGreen,
                            trackColor = Color(0xFFE2E8F0)
                        )
                    } else {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "برای تعریف کارهای هفتگی و نمایش خودکار چک‌لیست در صفحه قفل کلیک کنید.",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatSmallCard(
                    title = "استفاده کل امروز",
                    value = PersianFormat.formatMinutes(totalScreenMinutesToday),
                    icon = Icons.Rounded.AccessTime,
                    tint = BrandPrimary,
                    onClick = onOpenAppsTab,
                    modifier = Modifier.weight(1f)
                )
                StatSmallCard(
                    title = "برنامه‌های محدود",
                    value = "${PersianFormat.num(restrictedAppsCount)} برنامه",
                    icon = Icons.Rounded.Apps,
                    tint = BrandSecondary,
                    onClick = onOpenAppsTab,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            val isGloballyBlocked = internetBlockReason.isNotEmpty() && protectionEnabled && internetRule.enabled
            val hasPerAppNetBlock = !isGloballyBlocked && protectionEnabled && internetBlockedAppsCount > 0
            val usedMb = internetUsage.usedBytes / (1024f * 1024f)
            val usedMins = (internetUsage.usedSeconds / 60L).toInt()
            val dataProgress = if (internetRule.dailyDataLimitMb > 0) {
                (usedMb / internetRule.dailyDataLimitMb).coerceIn(0f, 1f)
            } else 0f
            val timeProgress = if (internetRule.dailyTimeLimitMinutes > 0) {
                (usedMins.toFloat() / internetRule.dailyTimeLimitMinutes).coerceIn(0f, 1f)
            } else 0f

            Card(
                onClick = onOpenInternetTab,
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SoftBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isGloballyBlocked) Icons.Rounded.WifiOff else Icons.Rounded.Wifi,
                                contentDescription = null,
                                tint = if (isGloballyBlocked) DangerRed else BrandPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "وضعیت اینترنت امروز",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = TextPrimary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = when {
                                isGloballyBlocked -> DangerBg
                                hasPerAppNetBlock -> WarningBg
                                else -> SuccessBg
                            }
                        ) {
                            Text(
                                text = when {
                                    isGloballyBlocked -> "مسدود"
                                    hasPerAppNetBlock -> "${PersianFormat.num(internetBlockedAppsCount)} برنامه مسدود"
                                    else -> "آزاد"
                                },
                                color = when {
                                    isGloballyBlocked -> DangerRed
                                    hasPerAppNetBlock -> WarningAmber
                                    else -> SuccessGreen
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (isGloballyBlocked) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = internetBlockReason,
                            color = DangerRed,
                            fontSize = 12.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.DataUsage,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("حجم مصرفی", fontSize = 13.sp, color = TextSecondary)
                        }
                        val limitStr = if (internetRule.dailyDataLimitMb > 0) {
                            "از ${PersianFormat.num(internetRule.dailyDataLimitMb)} مگابایت"
                        } else "(نامحدود)"
                        Text(
                            text = "${PersianFormat.formatBytesMb(internetUsage.usedBytes)} $limitStr",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }
                    if (internetRule.dailyDataLimitMb > 0) {
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { dataProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = if (dataProgress >= 0.9f) DangerRed else BrandPrimary,
                            trackColor = Color(0xFFE2E8F0)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AccessTime,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("مدت استفاده اینترنت", fontSize = 13.sp, color = TextSecondary)
                        }
                        val limitStr = if (internetRule.dailyTimeLimitMinutes > 0) {
                            "از ${PersianFormat.formatMinutes(internetRule.dailyTimeLimitMinutes)}"
                        } else "(نامحدود)"
                        Text(
                            text = "${PersianFormat.formatMinutes(usedMins)} $limitStr",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }
                    if (internetRule.dailyTimeLimitMinutes > 0) {
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { timeProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = if (timeProgress >= 0.9f) DangerRed else BrandSecondary,
                            trackColor = Color(0xFFE2E8F0)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatSmallCard(
    title: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, SoftBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = tint.copy(alpha = 0.12f),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = title, fontSize = 12.sp, color = TextSecondary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }
    }
}
