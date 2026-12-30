package ir.forsat.app.ui.planner

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import ir.forsat.app.data.TaskEntity
import ir.forsat.app.ui.theme.ForsatPalette
import ir.forsat.app.util.JalaliDate
import ir.forsat.app.util.formatMinutesAsClock
import ir.forsat.app.util.toPersianDigits
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun DailyTimelineView(
    selectedEpoch: Long,
    dayTasks: List<TaskEntity>,
    onSelectDate: (Long) -> Unit,
    onHourSlotClick: (hour: Int) -> Unit,
    onTaskClick: (TaskEntity) -> Unit
) {
    val todayEpoch = remember { LocalDate.now().toEpochDay() }
    val isToday = selectedEpoch == todayEpoch
    val hourHeight = 64.dp
    val scrollState = rememberScrollState()
    val density = LocalDensity.current

    // اسکرول خودکار اولیه به ساعت ۷ صبح (یا ساعت فعلی)
    LaunchedEffect(Unit) {
        val targetHour = if (isToday) (LocalTime.now().hour - 1).coerceAtLeast(6) else 7
        val px = with(density) { (hourHeight * targetHour).toPx().toInt() }
        scrollState.scrollTo(px)
    }

    val untimedTasks = remember(dayTasks) { dayTasks.filter { it.timeMinutes == null } }
    val timedTasks = remember(dayTasks) { dayTasks.filter { it.timeMinutes != null } }

    Column(modifier = Modifier.fillMaxSize()) {
        // هدر تاریخ روزانه
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { onSelectDate(selectedEpoch - 1) }) {
                Icon(Icons.Outlined.ChevronRight, contentDescription = "روز قبل")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = JalaliDate.fromEpochDay(selectedEpoch).formatWithWeekday(),
                    style = MaterialTheme.typography.titleMedium
                )
                if (!isToday) {
                    Text(
                        text = "بازگشت به امروز",
                        style = MaterialTheme.typography.labelMedium,
                        color = ForsatPalette.TealPrimary,
                        modifier = Modifier.clickable { onSelectDate(todayEpoch) }
                    )
                }
            }
            IconButton(onClick = { onSelectDate(selectedEpoch + 1) }) {
                Icon(Icons.Outlined.ChevronLeft, contentDescription = "روز بعد")
            }
        }

        // کارهای بدون ساعتِ امروز در یک ردیف فشرده بالا
        if (untimedTasks.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text(
                        "کارهای بدون ساعت:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    untimedTasks.forEach { t ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onTaskClick(t) }
                                .padding(vertical = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (t.isDone) ForsatPalette.MintFresh else ForsatPalette.IndigoSoft)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = t.title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    textDecoration = if (t.isDone) TextDecoration.LineThrough else TextDecoration.None
                                )
                            )
                        }
                    }
                }
            }
        }

        // تایم‌لاین ۲۴ ساعته شبیه تقویم گوگل
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
        ) {
            // خطوط ساعت ۰ تا ۲۳
            Column(modifier = Modifier.fillMaxWidth()) {
                for (hour in 0..23) {
                    val label = "${hour.toString().padStart(2, '0')}:00".toPersianDigits()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(hourHeight)
                            .clickable { onHourSlotClick(hour) },
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(48.dp).padding(top = 2.dp)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            HorizontalDivider(
                                thickness = 0.7.dp,
                                color = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }

            // بلوک‌های رنگی برنامه‌های ساعت‌دار
            timedTasks.forEachIndexed { idx, task ->
                val startMin = task.timeMinutes ?: return@forEachIndexed
                val durMin = task.durationMinutes.coerceIn(30, 360)
                val topDp = hourHeight * (startMin / 60f) + 8.dp
                val blockHeightDp = (hourHeight * (durMin / 60f) - 4.dp).coerceAtLeast(38.dp)
                val blockColor = ForsatPalette.accentAt(task.colorIndex + idx)

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (task.isDone) blockColor.copy(alpha = 0.55f) else blockColor,
                    modifier = Modifier
                        .padding(start = 52.dp, end = 4.dp)
                        .offset(y = topDp)
                        .fillMaxWidth()
                        .height(blockHeightDp)
                        .clickable { onTaskClick(task) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val endMin = (startMin + durMin).coerceAtMost(23 * 60 + 59)
                            Text(
                                text = "${formatMinutesAsClock(startMin)} - ${formatMinutesAsClock(endMin)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                        if (task.isDone) {
                            Icon(
                                Icons.Outlined.Check,
                                contentDescription = "انجام شد",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // خط مرجانی-قرمز زمان فعلی (دقیقاً روی ساعت الان)
            if (isToday) {
                val now = LocalTime.now()
                val nowMinutes = now.hour * 60 + now.minute
                val lineOffset = hourHeight * (nowMinutes / 60f) + 8.dp
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = lineOffset - 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatMinutesAsClock(nowMinutes),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = ForsatPalette.CoralSoft,
                        modifier = Modifier.width(44.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(ForsatPalette.CoralSoft)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(ForsatPalette.CoralSoft)
                    )
                }
            }
        }
    }
}
