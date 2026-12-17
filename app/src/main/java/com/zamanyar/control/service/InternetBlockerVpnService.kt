package com.zamanyar.control.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.core.app.NotificationCompat
import com.zamanyar.control.R
import com.zamanyar.control.data.ControlRepository
import com.zamanyar.control.util.PersianFormat
import java.io.FileInputStream
import java.nio.ByteBuffer

class InternetBlockerVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null
    private var drainThread: Thread? = null
    private var currentBlockAll: Boolean = false
    private var currentBlockedPackages: Set<String> = emptySet()

    companion object {
        const val ACTION_UPDATE = "com.zamanyar.control.VPN_UPDATE"
        const val ACTION_STOP = "com.zamanyar.control.VPN_STOP"
        const val EXTRA_BLOCK_ALL = "extra_block_all"
        const val EXTRA_BLOCKED_PACKAGES = "extra_blocked_packages"
        private const val CHANNEL_ID = "zamanyar_vpn_channel"
        private const val NOTIFICATION_ID = 2002

        @Volatile
        var isRunning: Boolean = false
            private set

        @Volatile
        var isBlockingAll: Boolean = false
            private set

        fun updateBlocking(context: Context, blockAll: Boolean, blockedPackages: Set<String>) {
            if (!blockAll && blockedPackages.isEmpty()) {
                stopBlocking(context)
                return
            }
            if (prepare(context) != null) return
            val intent = Intent(context, InternetBlockerVpnService::class.java).apply {
                action = ACTION_UPDATE
                putExtra(EXTRA_BLOCK_ALL, blockAll)
                putStringArrayListExtra(EXTRA_BLOCKED_PACKAGES, ArrayList(blockedPackages))
            }
            context.startForegroundService(intent)
        }

        fun stopBlocking(context: Context) {
            if (!isRunning) return
            val intent = Intent(context, InternetBlockerVpnService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopVpn()
                return START_NOT_STICKY
            }
            else -> {
                val blockAll = intent?.getBooleanExtra(EXTRA_BLOCK_ALL, true) ?: true
                val pkgs = intent?.getStringArrayListExtra(EXTRA_BLOCKED_PACKAGES)?.toSet() ?: emptySet()
                applyVpnConfig(blockAll, pkgs)
                return START_STICKY
            }
        }
    }

    private fun applyVpnConfig(blockAll: Boolean, blockedPackages: Set<String>) {
        createChannel()
        val notification = buildNotification(blockAll, blockedPackages.size)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        if (!blockAll && blockedPackages.isEmpty()) {
            stopVpn()
            return
        }

        if (vpnInterface != null && isRunning &&
            currentBlockAll == blockAll &&
            currentBlockedPackages == blockedPackages
        ) {
            return
        }

        closeInterfaceOnly()

        try {
            val builder = Builder()
                .setSession("ZamanYar Internet Control")
                .addAddress("10.10.10.2", 32)
                .addRoute("0.0.0.0", 0)
                .addDnsServer("10.10.10.1")
                .setBlocking(true)

            try {
                builder.addAddress("fd00:1:fd00:1:fd00:1:fd00:1", 128)
                builder.addRoute("::", 0)
            } catch (_: Exception) {
            }

            if (!blockAll) {
                var addedAny = false
                for (pkg in blockedPackages) {
                    try {
                        builder.addAllowedApplication(pkg)
                        addedAny = true
                    } catch (_: Exception) {
                    }
                }
                if (!addedAny) {
                    stopVpn()
                    return
                }
            }

            vpnInterface = builder.establish()
            isRunning = vpnInterface != null
            isBlockingAll = isRunning && blockAll
            currentBlockAll = blockAll
            currentBlockedPackages = blockedPackages

            vpnInterface?.let { pfd ->
                drainThread = Thread {
                    val buffer = ByteBuffer.allocate(32767)
                    try {
                        val input = FileInputStream(pfd.fileDescriptor)
                        while (!Thread.currentThread().isInterrupted && isRunning) {
                            val read = input.read(buffer.array())
                            if (read < 0) break
                            buffer.clear()
                        }
                    } catch (_: Exception) {
                    }
                }.apply {
                    isDaemon = true
                    start()
                }
            }
        } catch (_: Exception) {
            stopVpn()
        }
    }

    private fun closeInterfaceOnly() {
        isRunning = false
        isBlockingAll = false
        drainThread?.interrupt()
        drainThread = null
        try {
            vpnInterface?.close()
        } catch (_: Exception) {
        }
        vpnInterface = null
    }

    private fun stopVpn() {
        closeInterfaceOnly()
        currentBlockAll = false
        currentBlockedPackages = emptySet()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onRevoke() {
        stopVpn()
        super.onRevoke()
    }

    override fun onDestroy() {
        stopVpn()
        super.onDestroy()
    }

    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "مسدودسازی اینترنت",
            NotificationManager.IMPORTANCE_LOW
        )
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(channel)
    }

    private fun buildNotification(blockAll: Boolean, blockedCount: Int): Notification {
        val customMsg = ControlRepository(this).getCustomLockMessage()
        val title = if (blockAll) {
            "اینترنت موقتاً مسدود است"
        } else {
            "محدودیت اینترنت برای ${PersianFormat.num(blockedCount)} برنامه فعال است"
        }
        val body = if (blockAll && customMsg.isNotBlank()) {
            customMsg
        } else if (blockAll) {
            "سقف مصرف یا بازه مجاز اینترنت به پایان رسیده است."
        } else {
            "دسترسی اینترنت برنامه‌های انتخاب‌شده محدود شده است."
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }
}
