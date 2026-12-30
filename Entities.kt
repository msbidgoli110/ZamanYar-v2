package ir.forsat.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val colorIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "project_steps")
data class ProjectStepEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val title: String,
    val stepOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val dateEpochDay: Long,
    val timeMinutes: Int? = null,
    val durationMinutes: Int = 60,
    val colorIndex: Int = 0,
    val isDone: Boolean = false,
    val projectId: Long? = null,
    val stepId: Long? = null,
    val stepOrder: Int = 0,
    val isStepActive: Boolean = true, // تعیین می‌کند آیا در لیست «امروز/تقویم» هم نمایش داده شود یا نه (هرگز قفل نمی‌کند)
    val completedDateEpoch: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hour: Int,
    val minute: Int,
    val label: String = "",
    val groupName: String = "عمومی",
    val isEnabled: Boolean = true,
    val repeatDaysMask: Int = 0,
    val isOneShotChime: Boolean = true,
    val soundUri: String? = null,
    val volume: Float = 0.5f,
    val vibrate: Boolean = true,
    val linkedTaskId: Long? = null
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String = "",
    val content: String = "",
    val audioPath: String? = null,
    val imagePaths: String = "",
    val isPinned: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "countdowns")
data class CountdownEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val targetEpochDay: Long,
    val isAnnualJalali: Boolean = false
)
