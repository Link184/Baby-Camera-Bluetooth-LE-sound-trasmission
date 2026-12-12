package com.link184.babycamera.wear

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.wear.ongoing.OngoingActivity
import androidx.wear.ongoing.Status

/**
 * Keeps the watch app running, and allowed to play the baby's sound, after the app leaves the screen
 * or the screen turns off. Android requires a notification for that; Wear OS also shows it as an
 * ongoing activity (an icon on the watch face that leads back to the app). Holds a wake lock so the
 * phone's messages keep arriving while the watch sleeps.
 *
 * [PhoneLink] starts it, only while the app is on screen (Android doesn't allow it from the
 * background), and stops it. The link and the sound live in [PhoneLink]; this holds only the
 * notification and the wake lock.
 */
class SoundService : Service() {
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val phone = (application as WatchApp).phone
        if (intent?.action == ACTION_STOP) {
            phone.stopSound()
            stopSelf() // in case the process was restarted for this, so the link never started it
            return START_NOT_STICKY
        }
        // Android requires startForeground() after startForegroundService(), even if it's no longer wanted.
        val inForeground = try {
            startForeground(NOTIFICATION_ID, notification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
            true
        } catch (e: RuntimeException) { // e.g. not allowed from the background
            Log.w(TAG, "startForeground refused", e)
            false
        }
        if (!inForeground || !phone.wantsService) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (wakeLock == null) {
            wakeLock = getSystemService(PowerManager::class.java)
                .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "BabyCamera:watchSound")
                .apply {
                    setReferenceCounted(false)
                    acquire(WAKE_LOCK_TIMEOUT_MS)
                }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        wakeLock?.release()
        wakeLock = null
        (application as WatchApp).phone.onServiceGone()
        super.onDestroy()
    }

    private fun notification(): android.app.Notification {
        val notifications = getSystemService(NotificationManager::class.java)
        notifications.createNotificationChannel(
            NotificationChannel(CHANNEL, "Baby's sound", NotificationManager.IMPORTANCE_LOW).apply {
                description = "Shown while the watch plays the baby's sound"
                setShowBadge(false)
            },
        )
        val open = PendingIntent.getActivity(
            this,
            0,
            Intent(this, WatchActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val stop = PendingIntent.getService(
            this,
            0,
            Intent(this, SoundService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val builder = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_monitor)
            .setContentTitle("Baby's sound")
            .setContentText("Playing on the watch")
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setContentIntent(open)
            .addAction(0, "Stop", stop)
        OngoingActivity.Builder(applicationContext, NOTIFICATION_ID, builder)
            .setStaticIcon(R.drawable.ic_stat_monitor)
            .setTouchIntent(open)
            .setStatus(Status.Builder().addTemplate("Baby's sound on").build())
            .build()
            .apply(applicationContext)
        return builder.build()
    }

    companion object {
        private const val TAG = "SoundService"
        private const val ACTION_STOP = "com.link184.babycamera.wear.STOP_SOUND"
        private const val CHANNEL = "sound"
        private const val NOTIFICATION_ID = 1

        /** A long night; released earlier when the sound stops. */
        private const val WAKE_LOCK_TIMEOUT_MS = 16 * 60 * 60 * 1_000L

        /** Only from the foreground, i.e. while the app is on screen. Whether Android allowed it. */
        fun start(context: Context): Boolean = try {
            context.startForegroundService(Intent(context, SoundService::class.java))
            true
        } catch (e: RuntimeException) { // e.g. ForegroundServiceStartNotAllowedException
            Log.w(TAG, "Couldn't start the sound service", e)
            false
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, SoundService::class.java))
        }
    }
}
