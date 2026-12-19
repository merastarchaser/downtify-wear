package com.henriquesebastiao.downtify.core.data.offline

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Downloads the tracks the offline plan is missing, one after another, until
 * none are left. Stopped (constraints lost, the 10-minute window over), it's
 * retried and resumes the interrupted file with a Range request.
 */
@HiltWorker
class OfflineSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val offline: OfflineRepository,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // Collections can take longer than WorkManager's ordinary execution window.
        if (applicationContext.packageManager.hasSystemFeature(PackageManager.FEATURE_WATCH)) {
            setForeground(getForegroundInfo())
        }
        val handled = mutableSetOf<String>()
        while (!isStopped) {
            when (val step = offline.downloadNext(handled)) {
                is OfflineRepository.Step.Handled -> handled += step.trackId

                OfflineRepository.Step.Done, OfflineRepository.Step.OutOfSpace -> return Result.success()

                OfflineRepository.Step.Retry ->
                    // After that, the next change or app start schedules it again.
                    return if (runAttemptCount < MAX_ATTEMPTS) Result.retry() else Result.success()
            }
        }
        return Result.retry()
    }

    override suspend fun getForegroundInfo(): ForegroundInfo {
        val manager = applicationContext.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel("offline", "Descargas de música", NotificationManager.IMPORTANCE_LOW),
        )
        val notification = NotificationCompat.Builder(applicationContext, "offline")
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle("Downtify · Guardando música en el reloj")
            .setContentText("Las descargas interrumpidas se reanudarán")
            .setOngoing(true)
            .setProgress(0, 0, true)
            .build()
        return if (Build.VERSION.SDK_INT >=
            29
        ) {
            ForegroundInfo(4201, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            ForegroundInfo(4201, notification)
        }
    }

    private companion object {
        const val MAX_ATTEMPTS = 8
    }
}
