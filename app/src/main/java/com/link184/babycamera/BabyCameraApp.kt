package com.link184.babycamera

import android.app.Application
import android.media.AudioAttributes
import android.os.Build
import com.link184.babycamera.audio.AndroidAudioInput
import com.link184.babycamera.audio.AndroidAudioOutput
import com.link184.babycamera.link.AndroidBleLink
import com.link184.babycamera.security.Pairings
import com.link184.babycamera.security.SecureLink
import com.link184.babycamera.security.androidNoiseCrypto
import com.link184.babycamera.watch.WatchMirror
import com.link184.babycamera.watch.WearWatchLink
import kotlinx.coroutines.MainScope

/**
 * Owns the monitor for the whole process, so it keeps running after the screen is closed;
 * [MonitorService] keeps the process alive meanwhile. A paired watch running the BabyCamera
 * watch app follows the parent unit through [WatchMirror].
 */
class BabyCameraApp : Application() {

    val system by lazy { AndroidMonitorSystem(this) }

    val controller by lazy {
        val scope = MainScope()
        val pairings = Pairings(AndroidSecretStore(this))
        MonitorController(
            link = SecureLink(AndroidBleLink(this), pairings, androidNoiseCrypto(), scope, deviceName = Build.MODEL),
            microphone = AndroidAudioInput(this),
            speaker = AndroidAudioOutput(),
            alertSpeaker = AndroidAudioOutput(
                usage = AudioAttributes.USAGE_NOTIFICATION_EVENT,
                contentType = AudioAttributes.CONTENT_TYPE_SONIFICATION,
            ),
            system = system,
            pairings = pairings,
            scope = scope,
        ).also { WatchMirror(it, WearWatchLink(this), scope).start() }
    }
}
