package com.zamanyar.control.service

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.zamanyar.control.data.ControlRepository
import com.zamanyar.control.util.CalendarDateHelper
import com.zamanyar.control.util.PermissionHelper
import com.zamanyar.control.util.PersianFormat
import java.util.Calendar

class LockOverlayManager(private val context: Context) {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val mainHandler = Handler(Looper.getMainLooper())
    private var overlayView: View? = null
    private var blockedPackage: String? = null
    private var shownCustomMessage: String = ""

    fun show(packageName: String, appName: String, reason: String, customMessage: String) {
        if (!PermissionHelper.hasOverlayPermission(context)) return

        mainHandler.post {
            if (overlayView != null && blockedPackage == packageName && shownCustomMessage == customMessage) {
                return@post
            }
            dismissInternal()

            val repo = ControlRepository(context)
            val todayTasks = repo.getTodayTasks()
            var completedIds = repo.getTodayCompletedTaskIds()
            val calendarType = repo.getCalendarType()
            val todayDateStr = CalendarDateHelper.formatDateFull(Calendar.getInstance(), calendarType)

            val dp = context.resources.displayMetrics.density
            fun Int.dpPx(): Int = (this * dp).toInt()

            val root = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                layoutDirection = View.LAYOUT_DIRECTION_RTL
                setBackgroundColor(Color.parseColor("#F20F172A"))
                setPadding(22.dpPx(), 28.dpPx(), 22.dpPx(), 28.dpPx())
            }

            val scrollView = ScrollView(context).apply {
                isVerticalScrollBarEnabled = false
                isFillViewport = false
            }

            val card = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                layoutDirection = View.LAYOUT_DIRECTION_RTL
                setPadding(22.dpPx(), 26.dpPx(), 22.dpPx(), 24.dpPx())
                background = GradientDrawable().apply {
                    setColor(Color.WHITE)
                    cornerRadius = 26f * dp
                }
                elevation = 12f * dp
            }

            val badge = TextView(context).apply {
                text = "🔒"
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 38f)
                gravity = Gravity.CENTER
                setPadding(16.dpPx(), 10.dpPx(), 16.dpPx(), 10.dpPx())
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#EFF6FF"))
                    cornerRadius = 22f * dp
                }
            }

            val title = TextView(context).apply {
                text = "برنامه «$appName» قفل شده است"
                setTextColor(Color.parseColor("#0F172A"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 18.5f)
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                setPadding(0, 14.dpPx(), 0, 6.dpPx())
            }

            val subtitle = TextView(context).apply {
                text = reason
                setTextColor(Color.parseColor("#64748B"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                gravity = Gravity.CENTER
                setLineSpacing(5f, 1.15f)
                setPadding(0, 0, 0, 14.dpPx())
            }

            card.addView(badge)
            card.addView(title)
            card.addView(subtitle)

            // Custom Parent Message Box
            if (customMessage.isNotBlank()) {
                val customMsgBox = TextView(context).apply {
                    text = customMessage
                    setTextColor(Color.parseColor("#1E3A8A"))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                    setTypeface(null, Typeface.BOLD)
                    gravity = Gravity.CENTER
                    setLineSpacing(6f, 1.2f)
                    setPadding(16.dpPx(), 12.dpPx(), 16.dpPx(), 12.dpPx())
                    background = GradientDrawable().apply {
                        setColor(Color.parseColor("#EFF6FF"))
                        cornerRadius = 16f * dp
                        setStroke(1.dpPx(), Color.parseColor("#BFDBFE"))
                    }
                }
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = 16.dpPx()
                }
                card.addView(customMsgBox, lp)
            }

            // Daily Checklist Section (derived from Weekly Plan)
            if (todayTasks.isNotEmpty()) {
                val checklistBox = LinearLayout(context).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutDirection = View.LAYOUT_DIRECTION_RTL
                    setPadding(14.dpPx(), 14.dpPx(), 14.dpPx(), 10.dpPx())
                    background = GradientDrawable().apply {
                        setColor(Color.parseColor("#F8FAFC"))
                        cornerRadius = 18f * dp
                        setStroke(1.dpPx(), Color.parseColor("#E2E8F0"))
                    }
                }

                val headerRow = LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    layoutDirection = View.LAYOUT_DIRECTION_RTL
                    setPadding(0, 0, 0, 4.dpPx())
                }

                val checklistTitle = TextView(context).apply {
                    text = "چک‌لیست امروز"
                    setTextColor(Color.parseColor("#0F172A"))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f)
                    setTypeface(null, Typeface.BOLD)
                }

                val progressBadge = TextView(context).apply {
                    val doneCount = todayTasks.count { completedIds.contains(it.id) }
                    text = "${PersianFormat.num(doneCount)} از ${PersianFormat.num(todayTasks.size)}"
                    setTextColor(Color.parseColor("#16A34A"))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                    setTypeface(null, Typeface.BOLD)
                    setPadding(10.dpPx(), 3.dpPx(), 10.dpPx(), 3.dpPx())
                    background = GradientDrawable().apply {
                        setColor(Color.parseColor("#DCFCE7"))
                        cornerRadius = 12f * dp
                    }
                }

                headerRow.addView(
                    checklistTitle,
                    LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                )
                headerRow.addView(progressBadge)

                val dateLabel = TextView(context).apply {
                    text = todayDateStr
                    setTextColor(Color.parseColor("#64748B"))
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f)
                    setPadding(0, 0, 0, 10.dpPx())
                }

                checklistBox.addView(headerRow)
                checklistBox.addView(dateLabel)

                todayTasks.forEach { task ->
                    val row = LinearLayout(context).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        layoutDirection = View.LAYOUT_DIRECTION_RTL
                        setPadding(10.dpPx(), 9.dpPx(), 10.dpPx(), 9.dpPx())
                    }

                    val checkIcon = TextView(context).apply {
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                        gravity = Gravity.CENTER
                        setPadding(0, 0, 0, 0)
                    }

                    val textCol = LinearLayout(context).apply {
                        orientation = LinearLayout.VERTICAL
                        layoutDirection = View.LAYOUT_DIRECTION_RTL
                        setPadding(10.dpPx(), 0, 10.dpPx(), 0)
                    }

                    val taskTitleView = TextView(context).apply {
                        text = task.title
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
                    }
                    textCol.addView(taskTitleView)

                    if (task.hasTime) {
                        val timeText = "${PersianFormat.formatTime(task.startHour, task.startMinute)} تا ${
                            PersianFormat.formatTime(task.endHour, task.endMinute)
                        }"
                        val timeView = TextView(context).apply {
                            text = timeText
                            setTextColor(Color.parseColor("#64748B"))
                            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                        }
                        textCol.addView(timeView)
                    }

                    fun applyRowStyle(isDone: Boolean) {
                        row.background = GradientDrawable().apply {
                            setColor(if (isDone) Color.parseColor("#F0FDF4") else Color.WHITE)
                            cornerRadius = 12f * dp
                            setStroke(
                                1.dpPx(),
                                if (isDone) Color.parseColor("#BBF7D0") else Color.parseColor("#E2E8F0")
                            )
                        }
                        checkIcon.text = if (isDone) "✅" else "⬜"
                        taskTitleView.setTextColor(
                            if (isDone) Color.parseColor("#16A34A") else Color.parseColor("#0F172A")
                        )
                        taskTitleView.paintFlags = if (isDone) {
                            taskTitleView.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                        } else {
                            taskTitleView.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                        }
                    }

                    applyRowStyle(completedIds.contains(task.id))

                    row.setOnClickListener {
                        completedIds = repo.toggleTaskCompletedToday(task.id)
                        applyRowStyle(completedIds.contains(task.id))
                        val doneCount = todayTasks.count { completedIds.contains(it.id) }
                        progressBadge.text = "${PersianFormat.num(doneCount)} از ${PersianFormat.num(todayTasks.size)}"
                    }

                    row.addView(checkIcon)
                    row.addView(
                        textCol,
                        LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    )

                    val rowLp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        bottomMargin = 6.dpPx()
                    }
                    checklistBox.addView(row, rowLp)
                }

                val boxLp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = 18.dpPx()
                }
                card.addView(checklistBox, boxLp)
            }

            val homeBtn = Button(context).apply {
                text = "بازگشت به صفحه اصلی"
                setTextColor(Color.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                setTypeface(null, Typeface.BOLD)
                isAllCaps = false
                setPadding(28.dpPx(), 14.dpPx(), 28.dpPx(), 14.dpPx())
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#2563EB"))
                    cornerRadius = 16f * dp
                }
                setOnClickListener {
                    goHome()
                    dismissInternal()
                }
            }

            card.addView(
                homeBtn,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )

            scrollView.addView(
                card,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )

            root.addView(
                scrollView,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )

            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_FULLSCREEN,
                PixelFormat.TRANSLUCENT
            )

            try {
                windowManager.addView(root, params)
                overlayView = root
                blockedPackage = packageName
                shownCustomMessage = customMessage
            } catch (_: Exception) {
                overlayView = null
                blockedPackage = null
                shownCustomMessage = ""
            }
        }
    }

    fun dismiss() {
        mainHandler.post { dismissInternal() }
    }

    private fun dismissInternal() {
        overlayView?.let { view ->
            try {
                windowManager.removeView(view)
            } catch (_: Exception) {
            }
        }
        overlayView = null
        blockedPackage = null
        shownCustomMessage = ""
    }

    private fun goHome() {
        try {
            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(homeIntent)
        } catch (_: Exception) {
        }
    }
}
