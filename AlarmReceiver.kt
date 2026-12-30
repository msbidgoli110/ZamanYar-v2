package ir.forsat.app.alarm

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import ir.forsat.app.R

object AlarmSoundPlayer {
    private var activePlayer: MediaPlayer? = null

    fun play(context: Context, uriStr: String?, volume: Float, isOneShot: Boolean) {
        stop()
        try {
            activePlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                if (!uriStr.isNullOrBlank()) {
                    setDataSource(context, Uri.parse(uriStr))
                } else {
                    val afd = context.resources.openRawResourceFd(R.raw.soft_ding)
                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    afd.close()
                }
                isLooping = !isOneShot
                val clamped = volume.coerceIn(0.05f, 1f)
                setVolume(clamped, clamped)
                prepare()
                if (isOneShot) {
                    setOnCompletionListener { stop() }
                }
                start()
            }
        } catch (_: Exception) {
            stop()
        }
    }

    fun stop() {
        try {
            activePlayer?.stop()
            activePlayer?.release()
        } catch (_: Exception) {
        } finally {
            activePlayer = null
        }
    }
}

class AlarmReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_STOP_ALARM = "ir.forsat.app.ACTION_STOP_ALARM"
        private const val CHANNEL_ID = "forsat_alarms_channel"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_STOP_ALARM) {
            AlarmSoundPlayer.stop()
            val nm = context.getSystemService(NotificationManager::class.java)
            nm?.cancel(intent.getIntExtra("NOTIF_ID", 1001))
            return
        }

        val alarmId = intent.getLongExtra("ALARM_ID", 0L)
        val label = intent.getStringExtra("LABEL").orEmpty().ifBlank { "یادآور فرصت" }
        val isOneShot = intent.getBooleanExtra("IS_ONE_SHOT", true)
        val soundUriString = intent.getStringExtra("SOUND_URI")
        val volume = intent.getFloatExtra("VOLUME", 0.5f)
        val vibrate = intent.getBooleanExtra("VIBRATE", true)

        if (vibrate) triggerSoftVibration(context)
        AlarmSoundPlayer.play(context, soundUriString, volume, isOneShot)
        showNotification(context, alarmId.toInt(), label, isOneShot)
    }

    private fun showNotification(context: Context, notifId: Int, label: String, isOneShot: Boolean) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "آلارم‌های فرصت",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            setSound(null, null)
        }
        nm.createNotificationChannel(channel)

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("فرصت")
            .setContentText(label)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        if (!isOneShot) {
            val stopIntent = Intent(context, AlarmReceiver::class.java).apply {
                action = ACTION_STOP_ALARM
                putExtra("NOTIF_ID", notifId)
            }
            val stopPi = PendingIntent.getBroadcast(
                context,
                notifId + 50000,
                stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.addAction(0, "توقف صدا", stopPi)
        }

        try {
            nm.notify(notifId, builder.build())
        } catch (_: SecurityException) {
        }
    }

    private fun triggerSoftVibration(context: Context) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        vibrator?.vibrate(VibrationEffect.createOneShot(120, VibrationEffect.DEFAULT_AMPLITUDE))
    }
}
