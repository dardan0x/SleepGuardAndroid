package com.dardan.sleepguard.recording

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.dardan.sleepguard.SleepGuardApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Keeps the night alive: a foreground service of type `microphone` from Start until the
 * night is stopped, so recording goes on with the screen off and the app in the
 * background. It runs [com.dardan.sleepguard.core.domain.recording.NightRecorder.run] in
 * its own scope (the start delay included, so the microphone opens from inside an
 * already-started service) and stops itself when the night is over.
 */
class RecordingService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var night: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val recorder = (application as SleepGuardApplication).graph.nightRecorder
        if (!startInForeground()) {
            recorder.couldNotStart()
            stopSelf()
            return START_NOT_STICKY
        }
        if (night == null) {
            night = scope.launch {
                recorder.run(this)
                stopSelf()
            }
        }
        // Not restarted after the process dies: the night's checkpoint is offered at the next launch.
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    /** `false` when the system refuses: started from the background, or the microphone permission is gone. */
    private fun startInForeground(): Boolean = try {
        ServiceCompat.startForeground(
            this,
            RecordingNotification.ID,
            RecordingNotification.build(this),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
        )
        true
    } catch (_: IllegalStateException) {
        // ForegroundServiceStartNotAllowedException (Android 12+) is one: started from the background.
        false
    } catch (_: SecurityException) {
        false
    }

    companion object {
        /** Called on Start, while the app is visible: Android allows a microphone service only then. */
        fun start(context: Context) {
            ContextCompat.startForegroundService(context, Intent(context, RecordingService::class.java))
        }
    }
}
