package ir.forsat.app.ui.planner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.forsat.app.ui.theme.ForsatPalette
import ir.forsat.app.util.JalaliDate
import ir.forsat.app.util.toPersian
import java.time.LocalDate

@Composable
fun AnnualCalendarView(
    year: Int,
    taskDaysSet: Set<Long>,
    totalYearTasks: Int,
    activeCountdownsCount: Int,
    onShiftYear: (Int) -> Unit,
    onMonthClick: (month: Int) -> Unit
) {
    val todayEpoch = remember { LocalDate.now().toEpochDay() }

    Column(modifier = Modifier.fillMaxSize()) {
        // نوار انتخاب سال شمسی
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { onShiftYear(-1) }) {
                Icon(Icons.Outlined.ChevronRight, contentDescription = "سال قبل")
            }
            Text(
                text = "سال ${year.toPersian()} شمسی",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = { onShiftYear(1) }) {
                Icon(Icons.Outlined.ChevronLeft, contentDescription = "سال بعد")
            }
        }

        // شبکه ۱۲ ماه شمسی به ترتیب (۳ ستون × ۴ ردیف)
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 10.dp)
        ) {
            items(12) { index ->
                val month = index + 1
                MiniMonthCard(
                    year = year,
                    month = month,
                    todayEpoch = todayEpoch,
                    taskDaysSet = taskDaysSet,
                    onClick = { onMonthClick(month) }
                )
            }
        }

        // نوار خلاصه پایین سال
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(ForsatPalette.AnnualBannerGradient)
                .padding(vertical = 10.dp, horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${totalYearTasks.toPersian()} رویداد ثبت‌شده  •  ${activeCountdownsCount.toPersian()} روزشمار فعال",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun MiniMonthCard(
    year: Int,
    month: Int,
    todayEpoch: Long,
    taskDaysSet: Set<Long>,
    onClick: () -> Unit
) {
    val firstDayLocal = remember(year, month) { JalaliDate(year, month, 1).toLocalDate() }
    val startOffset = (firstDayLocal.dayOfWeek.value + 1) % 7
    val daysCount = remember(year, month) { JalaliDate.daysInMonth(year, month) }
    val totalCells = startOffset + daysCount
    val rows = (totalCells + 6) / 7

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(7.dp)) {
            Text(
                text = JalaliDate.MONTH_NAMES[month - 1],
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = ForsatPalette.TealPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(4.dp))

            for (r in 0 until rows) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (c in 0 until 7) {
                        val cellIdx = r * 7 + c
                        val dayNum = cellIdx - startOffset + 1
                        if (dayNum in 1..daysCount) {
                            val epoch = JalaliDate(year, month, dayNum).toEpochDay()
                            val isToday = epoch == todayEpoch
                            val hasTask = epoch in taskDaysSet

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(16.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isToday -> ForsatPalette.TealPrimary
                                            hasTask -> ForsatPalette.IndigoTint
                                            else -> Color.Transparent
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dayNum.toPersian(),
                                    fontSize = 8.sp,
                                    lineHeight = 9.sp,
                                    color = when {
                                        isToday -> Color.White
                                        hasTask -> ForsatPalette.IndigoSoft
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f).height(16.dp))
                        }
                    }
                }
            }
        }
    }
}
