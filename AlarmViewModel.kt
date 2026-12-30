package ir.forsat.app.ui.alarms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import ir.forsat.app.alarm.AlarmScheduler
import ir.forsat.app.data.AlarmDao
import ir.forsat.app.data.AlarmEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AlarmViewModel(
    private val alarmDao: AlarmDao,
    private val scheduler: AlarmScheduler
) : ViewModel() {

    val allAlarms: StateFlow<List<AlarmEntity>> = alarmDao
        .getAllAlarms()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addAlarm(
        hour: Int,
        minute: Int,
        label: String,
        groupName: String,
        isOneShotChime: Boolean,
        soundUri: String?,
        volume: Float,
        vibrate: Boolean,
        linkedTaskId: Long? = null
    ) {
        viewModelScope.launch {
            val entity = AlarmEntity(
                hour = hour.coerceIn(0, 23),
                minute = minute.coerceIn(0, 59),
                label = label.trim(),
                groupName = groupName.trim().ifBlank { "عمومی" },
                isEnabled = true,
                isOneShotChime = isOneShotChime,
                soundUri = soundUri,
                volume = volume,
                vibrate = vibrate,
                linkedTaskId = linkedTaskId
            )
            val id = alarmDao.insert(entity)
            scheduler.schedule(entity.copy(id = id))
        }
    }

    fun addIntervalAlarms(
        startHour: Int,
        endHour: Int,
        intervalMinutes: Int,
        groupName: String,
        volume: Float
    ) {
        if (intervalMinutes <= 0) return
        viewModelScope.launch {
            var currentMin = startHour.coerceIn(0, 23) * 60
            val endMin = endHour.coerceIn(0, 23) * 60
            while (currentMin <= endMin) {
                val h = currentMin / 60
                val m = currentMin % 60
                val entity = AlarmEntity(
                    hour = h,
                    minute = m,
                    label = "یادآور بازه‌ای",
                    groupName = groupName.trim().ifBlank { "روتین روزانه" },
                    isEnabled = true,
                    isOneShotChime = true,
                    volume = volume,
                    vibrate = true
                )
                val id = alarmDao.insert(entity)
                scheduler.schedule(entity.copy(id = id))
                currentMin += intervalMinutes
            }
        }
    }

    fun toggleAlarm(alarm: AlarmEntity) {
        viewModelScope.launch {
            val updated = alarm.copy(isEnabled = !alarm.isEnabled)
            alarmDao.update(updated)
            if (updated.isEnabled) scheduler.schedule(updated) else scheduler.cancel(updated.id)
        }
    }

    fun toggleGroup(groupName: String, enabled: Boolean) {
        viewModelScope.launch {
            alarmDao.setGroupEnabled(groupName, enabled)
            val list = alarmDao.getAlarmsByGroupOnce(groupName)
            list.forEach {
                if (enabled) scheduler.schedule(it.copy(isEnabled = true))
                else scheduler.cancel(it.id)
            }
        }
    }

    fun deleteAlarm(alarm: AlarmEntity) {
        viewModelScope.launch {
            scheduler.cancel(alarm.id)
            alarmDao.delete(alarm)
        }
    }

    class Factory(
        private val dao: AlarmDao,
        private val scheduler: AlarmScheduler
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AlarmViewModel(dao, scheduler) as T
    }
}
