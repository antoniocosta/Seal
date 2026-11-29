package com.junkfood.seal

import android.app.ForegroundServiceStartNotAllowedException
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.util.Log
import com.junkfood.seal.util.NotificationUtil
import com.junkfood.seal.util.NotificationUtil.SERVICE_NOTIFICATION_ID

private const val TAG = "DownloadService"

/** This `Service` does nothing */
class DownloadService : Service() {

    @Volatile private var isForegroundActive = false

    override fun onBind(intent: Intent): IBinder {
        attemptPromoteToForeground()
        return DownloadServiceBinder()
    }

    /**
     * On Android 12+, startForeground() throws ForegroundServiceStartNotAllowedException when the
     * app is in the background. Catch it so the download keeps running instead of crashing the app,
     * and retry once the app is visible again.
     */
    private fun attemptPromoteToForeground() {
        if (isForegroundActive) return
        val pendingIntent: PendingIntent =
            Intent(this, MainActivity::class.java).let { notificationIntent ->
                PendingIntent.getActivity(this, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE)
            }
        val notification = NotificationUtil.makeServiceNotification(pendingIntent)
        try {
            startForeground(SERVICE_NOTIFICATION_ID, notification)
            isForegroundActive = true
        } catch (e: Exception) {
            if (
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    e is ForegroundServiceStartNotAllowedException
            ) {
                Log.w(TAG, "startForeground() not allowed while in the background", e)
            } else {
                Log.w(TAG, "startForeground() failed", e)
            }
        }
    }

    /** Retries a foreground promotion that was blocked earlier. No-op if already promoted. */
    fun retryPromoteToForegroundIfNeeded() {
        attemptPromoteToForeground()
    }

    override fun onUnbind(intent: Intent?): Boolean {
        Log.d(TAG, "onUnbind: ")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            stopForeground(true)
        }
        stopSelf()
        return super.onUnbind(intent)
    }

    inner class DownloadServiceBinder : Binder() {
        fun getService(): DownloadService = this@DownloadService
    }
}
