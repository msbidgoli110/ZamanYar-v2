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
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zamanyar.control.data.DailyInternetUsage
import com.zamanyar.control.data.InternetRule
import com.zamanyar.control.ui.components.NumberStepperRow
import com.zamanyar.control.ui.components.TimeStepperCard
import com.zamanyar.control.ui.components.WeekDaySelector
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
import com.zamanyar.control.util.PersianFormat

@Composable
fun InternetScreen(
    rule: InternetRule,
    usage: DailyInternetUsage,
    blockReason: String,
    hasVpnPermission: Boolean,
    onUpdateRule: (InternetRule) -> Unit,
    onRequestVpnPermission: () -> Unit,
    onResetTodayUsage: () -> Unit
) {
    val usedMb = usage.usedBytes / (1024f * 1024f)
    val usedMins = (usage.usedSeconds / 60L).toInt()
    val dataProgress = if (rule.dailyDataLimitMb > 0) {
        (usedMb / rule.dailyDataLimitMb).coerceIn(0f, 1f)
    } else 0f
    val timeProgress = if (rule.dailyTimeLimitMinutes > 0) {
        (usedMins.toFloat() / rule.dailyTimeLimitMinutes).coerceIn(0f, 1f)
    } else 0f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!hasVpnPermission) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = WarningBg),
                    border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.VpnKey,
                                contentDescription = null,
                                tint = WarningAmber
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "مجوز کنترل اینترنت (VPN محلی)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                color = TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "برای اینکه برنامه بتواند در زمان رسیدن به سقف مصرف اینترنت را قطع کند، یک‌بار تایید VPN داخلی اندروید لازم است.",
                            fontSize = 12.5.sp,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onRequestVpnPermission,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("تایید مجوز کنترل اینترنت", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            val isBlocked = blockReason.isNotEmpty() && rule.enabled
            Card(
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
                                imageVector = if (isBlocked) Icons.Rounded.WifiOff else Icons.Rounded.Wifi,
                                contentDescription = null,
                                tint = if (isBlocked) DangerRed else BrandPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "مصرف اینترنت امروز",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = TextPrimary
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isBlocked) DangerBg else SuccessBg
                        ) {
                            Text(
                                text = if (isBlocked) "قطع شده" else "متصل",
                                color = if (isBlocked) DangerRed else SuccessGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (isBlocked) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = blockReason, color = DangerRed, fontSize = 12.5.sp)
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("حجم مصرفی", fontSize = 13.sp, color = TextSecondary)
                        Text(
                            text = PersianFormat.formatBytesMb(usage.usedBytes),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = TextPrimary
                        )
                    }
                    if (rule.dailyDataLimitMb > 0) {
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

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("زمان استفاده", fontSize = 13.sp, color = TextSecondary)
                        Text(
                            text = PersianFormat.formatMinutes(usedMins),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = TextPrimary
                        )
                    }
                    if (rule.dailyTimeLimitMinutes > 0) {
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

                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = onResetTodayUsage,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("صفر کردن مصرف امروز", fontSize = 13.sp)
                    }
                }
            }
        }

        item {
            Card(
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "فعال‌سازی کنترل اینترنت",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = "اعمال سقف حجم، مدت‌زمان و ساعت اینترنت",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                        Switch(
                            checked = rule.enabled,
                            onCheckedChange = { onUpdateRule(rule.copy(enabled = it)) }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = SoftBorder)
                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            onUpdateRule(
                                rule.copy(
                                    enabled = true,
                                    forceBlockNow = !rule.forceBlockNow
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (rule.forceBlockNow) SuccessGreen else DangerRed
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = if (rule.forceBlockNow) Icons.Rounded.Wifi else Icons.Rounded.Block,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (rule.forceBlockNow) "وصل مجدد اینترنت" else "قطع فوری اینترنت همین الان",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SoftBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "سقف حجم مصرفی روزانه",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    NumberStepperRow(
                        title = "حداکثر حجم مجاز (وای‌فای و همراه)",
                        valueText = if (rule.dailyDataLimitMb == 0) {
                            "نامحدود"
                        } else {
                            "${PersianFormat.num(rule.dailyDataLimitMb)} مگابایت"
                        },
                        onDecrease = {
                            onUpdateRule(rule.copy(dailyDataLimitMb = (rule.dailyDataLimitMb - 50).coerceAtLeast(0)))
                        },
                        onIncrease = {
                            onUpdateRule(rule.copy(dailyDataLimitMb = (rule.dailyDataLimitMb + 50).coerceAtMost(20000)))
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(0 to "نامحدود", 250 to "۲۵۰ مگ", 500 to "۵۰۰ مگ", 1024 to "۱ گیگ").forEach { (mb, label) ->
                            FilterChip(
                                selected = rule.dailyDataLimitMb == mb,
                                onClick = { onUpdateRule(rule.copy(dailyDataLimitMb = mb)) },
                                label = { Text(label, fontSize = 11.5.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    HorizontalDivider(color = SoftBorder)
                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "سقف مدت‌زمان اینترنت روزانه",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    NumberStepperRow(
                        title = "حداکثر زمان اتصال در روز",
                        valueText = if (rule.dailyTimeLimitMinutes == 0) {
                            "نامحدود"
                        } else {
                            PersianFormat.formatMinutes(rule.dailyTimeLimitMinutes)
                        },
                        onDecrease = {
                            onUpdateRule(
                                rule.copy(dailyTimeLimitMinutes = (rule.dailyTimeLimitMinutes - 15).coerceAtLeast(0))
                            )
                        },
                        onIncrease = {
                            onUpdateRule(
                                rule.copy(dailyTimeLimitMinutes = (rule.dailyTimeLimitMinutes + 15).coerceAtMost(720))
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(0 to "نامحدود", 60 to "۱ ساعت", 120 to "۲ ساعت", 180 to "۳ ساعت").forEach { (mins, label) ->
                            FilterChip(
                                selected = rule.dailyTimeLimitMinutes == mins,
                                onClick = { onUpdateRule(rule.copy(dailyTimeLimitMinutes = mins)) },
                                label = { Text(label, fontSize = 11.5.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SoftBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "روزهای مجاز اینترنت",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    WeekDaySelector(
                        selectedDays = rule.allowedDays,
                        onToggleDay = { day ->
                            val updatedDays = if (rule.allowedDays.contains(day)) {
                                rule.allowedDays - day
                            } else {
                                (rule.allowedDays + day).sorted()
                            }
                            onUpdateRule(rule.copy(allowedDays = updatedDays))
                        }
                    )

                    Spacer(modifier = Modifier.height(18.dp))
                    HorizontalDivider(color = SoftBorder)
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "محدودیت بازه ساعتی اینترنت",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = "خارج از این ساعت‌ها اینترنت خودکار قطع می‌شود",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                        Switch(
                            checked = rule.scheduleEnabled,
                            onCheckedChange = { onUpdateRule(rule.copy(scheduleEnabled = it)) }
                        )
                    }

                    if (rule.scheduleEnabled) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TimeStepperCard(
                                label = "از ساعت",
                                hour = rule.startHour,
                                minute = rule.startMinute,
                                onTimeChange = { h, m ->
                                    onUpdateRule(rule.copy(startHour = h, startMinute = m))
                                },
                                modifier = Modifier.weight(1f)
                            )
                            TimeStepperCard(
                                label = "تا ساعت",
                                hour = rule.endHour,
                                minute = rule.endMinute,
                                onTimeChange = { h, m ->
                                    onUpdateRule(rule.copy(endHour = h, endMinute = m))
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}
