package com.zamanyar.control.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zamanyar.control.data.AppRule
import com.zamanyar.control.data.InstalledAppInfo
import com.zamanyar.control.ui.components.AppIconView
import com.zamanyar.control.ui.components.NumberStepperRow
import com.zamanyar.control.ui.components.TimeStepperCard
import com.zamanyar.control.ui.components.WeekDaySelector
import com.zamanyar.control.ui.theme.BrandPrimary
import com.zamanyar.control.ui.theme.DangerBg
import com.zamanyar.control.ui.theme.DangerRed
import com.zamanyar.control.ui.theme.SoftBorder
import com.zamanyar.control.ui.theme.TextPrimary
import com.zamanyar.control.ui.theme.TextSecondary
import com.zamanyar.control.util.PersianFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppsScreen(
    apps: List<InstalledAppInfo>,
    rulesMap: Map<String, AppRule>,
    onSaveRule: (AppRule) -> Unit,
    onSaveRulesBatch: (Set<String>, AppRule) -> Unit,
    onRemoveRule: (String) -> Unit,
    onRemoveRulesBatch: (Set<String>) -> Unit,
    onRefreshApps: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var onlyRestricted by remember { mutableStateOf(false) }
    var editingApp by remember { mutableStateOf<InstalledAppInfo?>(null) }

    var isSelectionMode by remember { mutableStateOf(false) }
    var selectedPackages by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showBulkEditor by remember { mutableStateOf(false) }

    val filteredApps = remember(apps, rulesMap, searchQuery, onlyRestricted) {
        apps.filter { app ->
            val matchesQuery = searchQuery.isBlank() ||
                app.appName.contains(searchQuery, ignoreCase = true) ||
                app.packageName.contains(searchQuery, ignoreCase = true)
            val isRestricted = rulesMap[app.packageName]?.enabled == true
            matchesQuery && (!onlyRestricted || isRestricted)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("جستجوی برنامه...", fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "پاک کردن")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                IconButton(onClick = onRefreshApps) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "به‌روزرسانی لیست",
                        tint = BrandPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !onlyRestricted,
                        onClick = { onlyRestricted = false },
                        label = { Text("همه (${PersianFormat.num(apps.size)})", fontSize = 12.sp) }
                    )
                    val restrictedCount = rulesMap.values.count { it.enabled }
                    FilterChip(
                        selected = onlyRestricted,
                        onClick = { onlyRestricted = true },
                        label = { Text("محدودشده (${PersianFormat.num(restrictedCount)})", fontSize = 12.sp) }
                    )
                }

                FilterChip(
                    selected = isSelectionMode,
                    onClick = {
                        isSelectionMode = !isSelectionMode
                        if (!isSelectionMode) selectedPackages = emptySet()
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = if (isSelectionMode) Icons.Rounded.Close else Icons.Rounded.Checklist,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            text = if (isSelectionMode) "خروج" else "محدودیت جمعی",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                )
            }

            if (isSelectionMode) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFEFF6FF),
                    border = BorderStroke(1.dp, BrandPrimary.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${PersianFormat.num(selectedPackages.size)} برنامه انتخاب شده",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = BrandPrimary
                        )
                        val allVisiblePkgs = filteredApps.map { it.packageName }.toSet()
                        val allSelected = allVisiblePkgs.isNotEmpty() && selectedPackages.containsAll(allVisiblePkgs)
                        FilledTonalButton(
                            onClick = {
                                selectedPackages = if (allSelected) {
                                    selectedPackages - allVisiblePkgs
                                } else {
                                    selectedPackages + allVisiblePkgs
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DoneAll,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (allSelected) "لغو همه" else "انتخاب همه",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        if (filteredApps.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "برنامه‌ای یافت نشد",
                    color = TextSecondary,
                    fontSize = 15.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredApps, key = { it.packageName }) { app ->
                    val rule = rulesMap[app.packageName]
                    val isSelected = selectedPackages.contains(app.packageName)
                    AppItemCard(
                        app = app,
                        rule = rule,
                        isSelectionMode = isSelectionMode,
                        isSelected = isSelected,
                        onClick = {
                            if (isSelectionMode) {
                                selectedPackages = if (isSelected) {
                                    selectedPackages - app.packageName
                                } else {
                                    selectedPackages + app.packageName
                                }
                            } else {
                                editingApp = app
                            }
                        }
                    )
                }
            }
        }

        if (isSelectionMode && selectedPackages.isNotEmpty()) {
            Surface(
                color = Color.White,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onRemoveRulesBatch(selectedPackages)
                            selectedPackages = emptySet()
                            isSelectionMode = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f)),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = null,
                            tint = DangerRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("حذف محدودیت", color = DangerRed, fontSize = 13.sp)
                    }
                    Button(
                        onClick = { showBulkEditor = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = "تنظیم محدودیت (${PersianFormat.num(selectedPackages.size)} برنامه)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                    }
                }
            }
        }
    }

    editingApp?.let { selectedApp ->
        val existingRule = rulesMap[selectedApp.packageName] ?: AppRule(packageName = selectedApp.packageName)
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        ModalBottomSheet(
            onDismissRequest = { editingApp = null },
            sheetState = sheetState,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            AppRuleEditorSheet(
                title = selectedApp.appName,
                subtitle = "مصرف امروز: ${PersianFormat.formatMinutes(selectedApp.todayUsageMinutes)}",
                appIcon = selectedApp.icon,
                initialRule = existingRule,
                showDeleteButton = existingRule.enabled,
                saveButtonText = "ذخیره تنظیمات",
                onSave = { updated ->
                    onSaveRule(updated.copy(packageName = selectedApp.packageName))
                    editingApp = null
                },
                onDelete = {
                    onRemoveRule(selectedApp.packageName)
                    editingApp = null
                }
            )
        }
    }

    if (showBulkEditor && selectedPackages.isNotEmpty()) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showBulkEditor = false },
            sheetState = sheetState,
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            AppRuleEditorSheet(
                title = "محدودیت جمعی (${PersianFormat.num(selectedPackages.size)} برنامه)",
                subtitle = "این تنظیمات روی تمام برنامه‌های انتخاب‌شده اعمال می‌شود",
                appIcon = null,
                initialRule = AppRule(enabled = true),
                showDeleteButton = false,
                saveButtonText = "اعمال روی ${PersianFormat.num(selectedPackages.size)} برنامه",
                onSave = { templateRule ->
                    onSaveRulesBatch(selectedPackages, templateRule)
                    showBulkEditor = false
                    selectedPackages = emptySet()
                    isSelectionMode = false
                },
                onDelete = {}
            )
        }
    }
}

@Composable
private fun AppItemCard(
    app: InstalledAppInfo,
    rule: AppRule?,
    isSelectionMode: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val active = rule?.enabled == true
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelectionMode && isSelected) Color(0xFFEFF6FF) else Color.White
        ),
        border = BorderStroke(
            width = if (isSelectionMode && isSelected) 1.5.dp else 1.dp,
            color = when {
                isSelectionMode && isSelected -> BrandPrimary
                active -> BrandPrimary.copy(alpha = 0.45f)
                else -> SoftBorder
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isSelectionMode) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onClick() }
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            AppIconView(drawable = app.icon, size = 46.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.appName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "مصرف امروز: ${PersianFormat.formatMinutes(app.todayUsageMinutes)}",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
                if (active && rule != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (rule.blockInternet) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = DangerBg
                            ) {
                                Text(
                                    text = "اینترنت مسدود",
                                    color = DangerRed,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                        val parts = mutableListOf<String>()
                        if (rule.dailyLimitMinutes > 0) {
                            parts.add("سقف ${PersianFormat.formatMinutes(rule.dailyLimitMinutes)}")
                        }
                        if (rule.scheduleEnabled) {
                            parts.add(
                                "${PersianFormat.formatTime(rule.startHour, rule.startMinute)} تا ${
                                    PersianFormat.formatTime(rule.endHour, rule.endMinute)
                                }"
                            )
                        }
                        if (rule.allowedDays.size < 7) {
                            parts.add("${PersianFormat.num(rule.allowedDays.size)} روز هفته")
                        }
                        if (parts.isNotEmpty() || !rule.blockInternet) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFDBEAFE)
                            ) {
                                Text(
                                    text = if (parts.isEmpty()) "محدودیت فعال" else parts.joinToString(" • "),
                                    color = BrandPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (!isSelectionMode && active) {
                Icon(
                    imageVector = if (rule?.blockInternet == true) Icons.Rounded.WifiOff else Icons.Rounded.Lock,
                    contentDescription = "دارای محدودیت",
                    tint = if (rule?.blockInternet == true) DangerRed else BrandPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun AppRuleEditorSheet(
    title: String,
    subtitle: String,
    appIcon: android.graphics.drawable.Drawable?,
    initialRule: AppRule,
    showDeleteButton: Boolean,
    saveButtonText: String,
    onSave: (AppRule) -> Unit,
    onDelete: () -> Unit
) {
    var enabled by remember { mutableStateOf(true) }
    var blockInternet by remember { mutableStateOf(initialRule.blockInternet) }
    var dailyLimit by remember { mutableStateOf(initialRule.dailyLimitMinutes) }
    var scheduleEnabled by remember { mutableStateOf(initialRule.scheduleEnabled) }
    var startHour by remember { mutableStateOf(initialRule.startHour) }
    var startMinute by remember { mutableStateOf(initialRule.startMinute) }
    var endHour by remember { mutableStateOf(initialRule.endHour) }
    var endMinute by remember { mutableStateOf(initialRule.endMinute) }
    var allowedDays by remember { mutableStateOf(initialRule.allowedDays) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (appIcon != null) {
                AppIconView(drawable = appIcon, size = 48.dp)
                Spacer(modifier = Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 17.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 12.5.sp,
                    color = TextSecondary
                )
            }
            Switch(
                checked = enabled,
                onCheckedChange = { enabled = it }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = SoftBorder)
        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (blockInternet) DangerBg.copy(alpha = 0.55f) else Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, if (blockInternet) DangerRed.copy(alpha = 0.35f) else SoftBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WifiOff,
                        contentDescription = null,
                        tint = if (blockInternet) DangerRed else TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "قطع اینترنت (اینترنت مسدود)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = "دسترسی اینترنت این برنامه(ها) کاملاً قطع می‌شود",
                            fontSize = 11.5.sp,
                            color = TextSecondary
                        )
                    }
                }
                Switch(
                    checked = blockInternet,
                    onCheckedChange = { blockInternet = it }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "۱. سقف مدت‌زمان روزانه",
            fontWeight = FontWeight.Bold,
            fontSize = 14.5.sp,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))

        NumberStepperRow(
            title = "حداکثر استفاده در روز",
            valueText = if (dailyLimit == 0) "بدون سقف زمانی" else PersianFormat.formatMinutes(dailyLimit),
            onDecrease = { dailyLimit = (dailyLimit - 15).coerceAtLeast(0) },
            onIncrease = { dailyLimit = (dailyLimit + 15).coerceAtMost(720) }
        )

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(0 to "نامحدود", 30 to "۳۰ د", 60 to "۱ س", 120 to "۲ س").forEach { (mins, label) ->
                FilterChip(
                    selected = dailyLimit == mins,
                    onClick = { dailyLimit = mins },
                    label = { Text(label, fontSize = 12.sp) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "۲. روزهای مجاز هفته",
            fontWeight = FontWeight.Bold,
            fontSize = 14.5.sp,
            color = TextPrimary
        )
        Text(
            text = "برنامه در روزهای خاموش به صورت کامل قفل خواهد بود",
            fontSize = 12.sp,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))
        WeekDaySelector(
            selectedDays = allowedDays,
            onToggleDay = { day ->
                allowedDays = if (allowedDays.contains(day)) {
                    allowedDays - day
                } else {
                    (allowedDays + day).sorted()
                }
            }
        )

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "۳. بازه ساعتی مجاز",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                    color = TextPrimary
                )
                Text(
                    text = "فقط در این ساعات امکان باز کردن برنامه وجود دارد",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
            Switch(
                checked = scheduleEnabled,
                onCheckedChange = { scheduleEnabled = it }
            )
        }

        if (scheduleEnabled) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TimeStepperCard(
                    label = "از ساعت",
                    hour = startHour,
                    minute = startMinute,
                    onTimeChange = { h, m ->
                        startHour = h
                        startMinute = m
                    },
                    modifier = Modifier.weight(1f)
                )
                TimeStepperCard(
                    label = "تا ساعت",
                    hour = endHour,
                    minute = endMinute,
                    onTimeChange = { h, m ->
                        endHour = h
                        endMinute = m
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (showDeleteButton) {
                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f)),
                    modifier = Modifier.height(50.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = null,
                        tint = DangerRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("حذف", color = DangerRed)
                }
            }
            Button(
                onClick = {
                    onSave(
                        AppRule(
                            packageName = initialRule.packageName,
                            enabled = enabled,
                            blockInternet = blockInternet,
                            dailyLimitMinutes = dailyLimit,
                            scheduleEnabled = scheduleEnabled,
                            startHour = startHour,
                            startMinute = startMinute,
                            endHour = endHour,
                            endMinute = endMinute,
                            allowedDays = allowedDays
                        )
                    )
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Text(saveButtonText, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}
