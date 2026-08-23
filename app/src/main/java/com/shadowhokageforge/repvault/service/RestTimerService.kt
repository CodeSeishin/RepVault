package com.shadowhokageforge.repvault.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.shadowhokageforge.repvault.MainActivity
import com.shadowhokageforge.repvault.R
import com.shadowhokageforge.repvault.RepVaultApplication
import com.shadowhokageforge.repvault.core.format.Formatters
import com.shadowhokageforge.repvault.session.RestTimerPhase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

private const val CHANNEL_ID = "rest_timer"
private const val NOTIFICATION_ID = 4201
const val ACTION_SKIP_REST_TIMER = "com.shadowhokageforge.repvault.action.SKIP_REST_TIMER"

/**
 * Foreground service keeping the rest timer alive with the app backgrounded (plan §3). The
 * timer's actual state lives in [com.shadowhokageforge.repvault.session.RestTimerStore] (shared
 * via [RepVaultApplication.container]) - this service is purely a reactive presenter over that
 * one [RestTimerStore.phase] flow: update the notification while Running, ring+vibrate+ack once
 * on Expired, stop itself once back to Idle (from either a skip or an acknowledged expiry).
 */
class RestTimerService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var mediaPlayer: MediaPlayer? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_SKIP_REST_TIMER) {
            restTimerStore().skip()
            return START_NOT_STICKY
        }
        startForeground(NOTIFICATION_ID, buildNotification(currentRemainingLabel()))
        observeStore()
        return START_NOT_STICKY
    }

    private fun observeStore() {
        serviceScope.launch {
            restTimerStore().phase.collect { phase ->
                when (phase) {
                    is RestTimerPhase.Running -> updateNotification(Formatters.timerLabel(phase.remainingSeconds.toLong()))
                    RestTimerPhase.Expired -> {
                        ringAndVibrate()
                        restTimerStore().acknowledgeExpired()
                    }
                    RestTimerPhase.Idle -> stopSelfSafely()
                }
            }
        }
    }

    private fun restTimerStore() = (application as RepVaultApplication).container.restTimerStore

    private fun currentRemainingLabel(): String {
        val phase = restTimerStore().phase.value
        return if (phase is RestTimerPhase.Running) Formatters.timerLabel(phase.remainingSeconds.toLong()) else "0:00"
    }

    private fun updateNotification(label: String) {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, buildNotification(label))
    }

    private fun buildNotification(label: String): Notification {
        val skipIntent = PendingIntent.getService(
            this, 0,
            Intent(this, RestTimerService::class.java).setAction(ACTION_SKIP_REST_TIMER),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val contentIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Rest timer")
            .setContentText(label)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_STOPWATCH)
            .setContentIntent(contentIntent)
            .addAction(0, "Skip", skipIntent)
            .build()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(CHANNEL_ID, "Rest timer", NotificationManager.IMPORTANCE_LOW).apply {
            description = "Countdown while resting between sets"
            setShowBadge(false)
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    /** [MediaPlayer.create] prepares the player before attributes can be set, so the ALARM-stream
     * binding never reliably takes effect - build manually and set attributes before prepare(). */
    private fun ringAndVibrate() {
        runCatching {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                resources.openRawResourceFd(R.raw.timer_bell).use {
                    setDataSource(it.fileDescriptor, it.startOffset, it.length)
                }
                setOnPreparedListener { it.start() }
                setOnCompletionListener { it.release() }
                setOnErrorListener { mp, _, _ -> mp.release(); true }
                prepareAsync()
            }
        }
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    }

    private fun stopSelfSafely() {
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        mediaPlayer?.release()
        mediaPlayer = null
        serviceScope.cancel()
        super.onDestroy()
    }
}
