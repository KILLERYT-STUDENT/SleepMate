package com.sleepmate.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.CountDownTimer
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.sleepmate.app.MainActivity
import com.sleepmate.app.receiver.SleepMateAdminReceiver
import com.sleepmate.app.util.SleepAction

/**
 * Foreground service that runs a countdown timer in the background.
 * When the timer finishes, it executes the selected [SleepAction]:
 * - Stop music via Audio Focus API
 * - Lock screen via DevicePolicyManager
 * - Or both
 */
class TimerService : Service() {

    companion object {
        const val CHANNEL_ID = "sleep_mate_timer"
        const val NOTIFICATION_ID = 1

        const val ACTION_START = "com.sleepmate.app.START_TIMER"
        const val ACTION_STOP = "com.sleepmate.app.STOP_TIMER"
        const val EXTRA_DURATION = "duration_millis"
        const val EXTRA_SLEEP_ACTION = "sleep_action"

        // Shared state — read by the UI to sync timer display
        @Volatile var isRunning = false
        @Volatile var remainingMillis: Long = 0L
        @Volatile var totalMillis: Long = 0L

        /** Called on every tick (1s interval) with remaining millis. */
        var onTickListener: ((Long) -> Unit)? = null

        /** Called when the timer finishes naturally. */
        var onFinishListener: (() -> Unit)? = null
    }

    private var countDownTimer: CountDownTimer? = null
    private var sleepAction: SleepAction = SleepAction.OFF_BOTH

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val duration = intent.getLongExtra(EXTRA_DURATION, 0L)
                val actionName = intent.getStringExtra(EXTRA_SLEEP_ACTION)
                    ?: SleepAction.OFF_BOTH.name
                sleepAction = try {
                    SleepAction.valueOf(actionName)
                } catch (_: IllegalArgumentException) {
                    SleepAction.OFF_BOTH
                }
                startTimer(duration)
            }
            ACTION_STOP -> {
                stopTimer()
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    // ─── Timer Logic ─────────────────────────────────────────────

    private fun startTimer(durationMillis: Long) {
        // Cancel any existing timer
        countDownTimer?.cancel()

        totalMillis = durationMillis
        remainingMillis = durationMillis
        isRunning = true

        val notification = createNotification(durationMillis)
        startForeground(NOTIFICATION_ID, notification)

        countDownTimer = object : CountDownTimer(durationMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                remainingMillis = millisUntilFinished
                updateNotification(millisUntilFinished)
                onTickListener?.invoke(millisUntilFinished)
            }

            override fun onFinish() {
                remainingMillis = 0
                isRunning = false
                executeSleepAction()
                onFinishListener?.invoke()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }.start()
    }

    private fun stopTimer() {
        countDownTimer?.cancel()
        countDownTimer = null
        isRunning = false
        remainingMillis = 0
        totalMillis = 0
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    // ─── Sleep Actions ───────────────────────────────────────────

    private fun executeSleepAction() {
        when (sleepAction) {
            SleepAction.ONLY_MUSIC -> stopMusic()
            SleepAction.ONLY_PHONE -> lockScreen()
            SleepAction.OFF_BOTH -> {
                stopMusic()
                lockScreen()
            }
        }
    }

    /**
     * Requests audio focus with AUDIOFOCUS_GAIN, which signals all well-behaved
     * music apps (Spotify, YouTube Music, etc.) to stop playback.
     * Then immediately abandons focus so we don't hold it unnecessarily.
     */
    private fun stopMusic() {
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setOnAudioFocusChangeListener { /* no-op */ }
            .build()

        audioManager.requestAudioFocus(focusRequest)
        // Small delay then abandon — this is enough to trigger pause in music apps
        android.os.Handler(mainLooper).postDelayed({
            audioManager.abandonAudioFocusRequest(focusRequest)
        }, 500)
    }

    /**
     * Locks the device screen using DevicePolicyManager.
     * Requires the user to have granted Device Administrator permission.
     */
    private fun lockScreen() {
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val adminComponent = ComponentName(this, SleepMateAdminReceiver::class.java)
        if (dpm.isAdminActive(adminComponent)) {
            dpm.lockNow()
        }
    }

    // ─── Notifications ───────────────────────────────────────────

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Sleep Timer",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Shows remaining sleep timer countdown"
            setShowBadge(false)
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    private fun createNotification(millisRemaining: Long): Notification {
        val contentIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val stopIntent = Intent(this, TimerService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this, 1, stopIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("SleepMate Timer")
            .setContentText("Time remaining: ${formatTime(millisRemaining)}")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentIntent(contentIntent)
            .addAction(android.R.drawable.ic_media_pause, "Stop", stopPendingIntent)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    private fun updateNotification(millisRemaining: Long) {
        val notification = createNotification(millisRemaining)
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, notification)
    }

    private fun formatTime(millis: Long): String {
        val totalSeconds = millis / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }

    override fun onDestroy() {
        countDownTimer?.cancel()
        isRunning = false
        super.onDestroy()
    }
}
