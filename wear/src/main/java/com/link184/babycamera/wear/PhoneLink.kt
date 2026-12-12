package com.link184.babycamera.wear

import android.content.Context
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.MessageClient
import com.google.android.gms.wearable.Wearable
import com.link184.babycamera.watch.WatchProtocol
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * The watch's side of [WatchProtocol]: follows the phone app's parent unit while the app is on
 * screen, and with the sound on also after it leaves the screen, kept running by [SoundService],
 * until the parent switches the sound off or the phone stops listening. Tell it with [setVisible]
 * when the app shows. One per process ([WatchApp]); main thread only.
 */
class PhoneLink(private val context: Context, private val scope: CoroutineScope) {
    private val prefs = context.getSharedPreferences("watch", Context.MODE_PRIVATE)
    private val player = SoundPlayer()

    /** The app is on screen. */
    private var visible = false

    /** The link to the phone runs: while [visible], and while [serviceOn]. */
    private var linked = false

    /** [SoundService] was started and not yet stopped. */
    private var serviceOn = false

    /** Whether the watch plays the sound too; remembered. */
    var soundOn by mutableStateOf(prefs.getBoolean(KEY_SOUND, false))
        private set

    private val dataClient = Wearable.getDataClient(context)
    private val messageClient = Wearable.getMessageClient(context)
    private val nodeClient = Wearable.getNodeClient(context)

    /** The parent unit on the phone; null until the phone has sent it once. */
    var state by mutableStateOf<WatchProtocol.State?>(null)
        private set

    /** Sound level from 0 to 1; null when the phone hears nothing (not connected). */
    var level by mutableStateOf<Float?>(null)
        private set

    /** Elapsed realtime of the last message from the phone app; null before the first. */
    var lastHeardAt by mutableStateOf<Long?>(null)
        private set

    /** Whether the phone is in Bluetooth range of the watch; null until checked. */
    var phoneInReach by mutableStateOf<Boolean?>(null)
        private set

    private var job: Job? = null

    private val dataListener = DataClient.OnDataChangedListener { events ->
        for (event in events) {
            if (event.type == DataEvent.TYPE_CHANGED && event.dataItem.uri.path == WatchProtocol.STATE_PATH) {
                onState(WatchProtocol.State.from(DataMapItem.fromDataItem(event.dataItem).dataMap))
            }
        }
    }

    private val messageListener = MessageClient.OnMessageReceivedListener { event ->
        if (event.path == WatchProtocol.LEVEL_PATH) {
            level = WatchProtocol.decodeLevel(event.data)
            lastHeardAt = SystemClock.elapsedRealtime()
            if (soundOn) WatchProtocol.decodeSound(event.data).forEach(player::play)
        }
    }

    /** Call with the activity's onResume (true) and onPause (false). */
    fun setVisible(visible: Boolean) {
        this.visible = visible
        update()
    }

    fun toggleSound() = setSound(!soundOn)

    /** From [SoundService]'s notification. */
    fun stopSound() = setSound(false)

    /**
     * Whether the sound should go on behind the watch face: the parent switched it on, and the phone
     * hasn't said it stopped listening (unknown counts as listening).
     */
    val wantsService: Boolean
        get() = soundOn && state?.listening != false

    /** [SoundService] ended, whether [update] stopped it or Android did. */
    fun onServiceGone() {
        if (!serviceOn) return
        serviceOn = false
        // While on screen, starting it again is up to the next change; from the background it can't be.
        if (!visible) update()
    }

    fun dismissAlert() {
        scope.launch { for (phone in phones()) send(phone, WatchProtocol.DISMISS_PATH) }
    }

    private fun setSound(on: Boolean) {
        if (on == soundOn) return
        soundOn = on
        prefs.edit().putBoolean(KEY_SOUND, soundOn).apply()
        update()
        if (!linked) return
        val watching = WatchProtocol.encodeWatching(soundOn)
        scope.launch { for (phone in phones()) send(phone, WatchProtocol.WATCHING_PATH, watching) }
    }

    private fun onState(state: WatchProtocol.State) {
        this.state = state
        update()
    }

    /** Starts and stops the service, the link and the player for the current state. */
    private fun update() {
        if (wantsService && !serviceOn && visible) serviceOn = SoundService.start(context)
        if (!wantsService && serviceOn) {
            serviceOn = false
            SoundService.stop(context)
        }
        val link = visible || serviceOn
        if (link && !linked) startLink() else if (!link && linked) stopLink()
        if (linked && soundOn) player.start() else player.stop()
    }

    private fun startLink() {
        linked = true
        dataClient.addListener(dataListener)
        messageClient.addListener(messageListener)
        job = scope.launch {
            loadState()
            // Keep telling the phone we're watching, so it keeps sending the level.
            while (true) {
                val phones = phones()
                phoneInReach = phones.isNotEmpty()
                for (phone in phones) send(phone, WatchProtocol.WATCHING_PATH, WatchProtocol.encodeWatching(soundOn))
                delay(WatchProtocol.WATCHING_PING_MS)
            }
        }
    }

    private fun stopLink() {
        linked = false
        job?.cancel()
        dataClient.removeListener(dataListener)
        messageClient.removeListener(messageListener)
        scope.launch { for (phone in phones()) send(phone, WatchProtocol.STOPPED_WATCHING_PATH) }
    }

    /** The latest state the phone sent, possibly while this app wasn't open. */
    private suspend fun loadState() {
        val items = try {
            dataClient.dataItems.await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return
        }
        try {
            items.firstOrNull { it.uri.path == WatchProtocol.STATE_PATH }?.let {
                onState(WatchProtocol.State.from(DataMapItem.fromDataItem(it).dataMap))
            }
        } finally {
            items.release()
        }
    }

    private suspend fun phones(): List<String> = try {
        nodeClient.connectedNodes.await().map { it.id }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        emptyList()
    }

    private suspend fun send(node: String, path: String, data: ByteArray = ByteArray(0)) {
        try {
            messageClient.sendMessage(node, path, data).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Out of reach: phoneInReach shows it on the next round.
        }
    }
}

private const val KEY_SOUND = "sound"
