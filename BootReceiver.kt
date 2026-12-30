package ir.forsat.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import ir.forsat.app.data.ForsatDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val dao = ForsatDatabase.getInstance(context).alarmDao()
                    val scheduler = AlarmScheduler(context)
                    dao.getEnabledAlarmsOnce().forEach { scheduler.schedule(it) }
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
