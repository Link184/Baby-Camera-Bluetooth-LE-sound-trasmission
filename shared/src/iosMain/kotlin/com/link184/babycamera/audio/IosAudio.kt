package com.link184.babycamera.audio

import com.link184.babycamera.AudioInput
import com.link184.babycamera.AudioOutput
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.get
import kotlinx.cinterop.set
import platform.AVFAudio.AVAudioEngine
import platform.AVFAudio.AVAudioFormat
import platform.AVFAudio.AVAudioPCMBuffer
import platform.AVFAudio.AVAudioPCMFormatFloat32
import platform.AVFAudio.AVAudioPlayerNode
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.AVAudioSessionCategoryRecord
import platform.AVFAudio.AVAudioSessionModeMeasurement
import platform.AVFAudio.setActive
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

/**
 * Microphone through AVAudioEngine. Runs in the background thanks to the "audio" background mode,
 * as long as it was started in the foreground. iOS asks for the microphone permission itself.
 */
@OptIn(ExperimentalForeignApi::class)
class IosAudioInput : AudioInput {

    private var engine: AVAudioEngine? = null

    /** iOS won't start recording from the background, and the running recording keeps the app alive. */
    override val canRestartInBackground: Boolean get() = false

    override fun start(onSamples: (samples: ShortArray, count: Int, sampleRate: Int) -> Unit): String? {
        stop()
        val session = AVAudioSession.sharedInstance()
        session.setCategory(AVAudioSessionCategoryRecord, error = null)
        session.setMode(AVAudioSessionModeMeasurement, error = null) // no automatic gain
        if (!session.setActive(true, error = null)) return "Cannot use the microphone right now"

        val engine = AVAudioEngine()
        val input = engine.inputNode
        val format = input.outputFormatForBus(0u)
        val rate = format.sampleRate.toInt()
        if (rate < AUDIO_SAMPLE_RATE || format.channelCount == 0u) {
            return "Microphone unavailable - allow it in Settings > Privacy > Microphone"
        }
        input.installTapOnBus(0u, bufferSize = 4096u, format = format) { buffer, _ ->
            val samples = buffer?.floatChannelData?.get(0) ?: return@installTapOnBus
            val count = buffer.frameLength.toInt()
            val pcm = ShortArray(count) { (samples[it].coerceIn(-1f, 1f) * 32767f).toInt().toShort() }
            onSamples(pcm, count, rate)
        }
        engine.prepare()
        if (!engine.startAndReturnError(null)) {
            input.removeTapOnBus(0u)
            return "Cannot start the microphone"
        }
        this.engine = engine
        return null
    }

    override fun stop() {
        val current = engine ?: return
        engine = null
        current.inputNode.removeTapOnBus(0u)
        current.stop()
    }
}

/**
 * Speaker through an AVAudioPlayerNode; the engine's mixer converts 8 kHz to the hardware rate.
 * Sound that would put more than [MAX_QUEUED_MS] in the player's queue is dropped, so sound held
 * up by the Bluetooth link and arriving in a burst doesn't leave it behind for good. Used from the
 * main thread.
 */
@OptIn(ExperimentalForeignApi::class)
class IosAudioOutput : AudioOutput {

    private var engine: AVAudioEngine? = null
    private var player: AVAudioPlayerNode? = null
    private var format: AVAudioFormat? = null

    /** Frames scheduled and not played yet; one per start, so a stopped player's buffers don't count. */
    private var queue = Queued()
    private var maxQueued = 0

    private class Queued {
        var frames = 0
    }

    override fun start(sampleRate: Int): String? {
        stop()
        val session = AVAudioSession.sharedInstance()
        session.setCategory(AVAudioSessionCategoryPlayback, error = null)
        if (!session.setActive(true, error = null)) return "Cannot use the speaker right now"

        val engine = AVAudioEngine()
        val player = AVAudioPlayerNode()
        val format = AVAudioFormat(
            commonFormat = AVAudioPCMFormatFloat32,
            sampleRate = sampleRate.toDouble(),
            channels = 1u,
            interleaved = false,
        )
        engine.attachNode(player)
        engine.connect(player, to = engine.mainMixerNode, format = format)
        engine.prepare()
        if (!engine.startAndReturnError(null)) return "Cannot start the speaker"
        player.play()
        queue = Queued()
        maxQueued = sampleRate * MAX_QUEUED_MS / 1_000
        this.engine = engine
        this.player = player
        this.format = format
        return null
    }

    override fun write(samples: ShortArray) {
        val player = player ?: return
        val format = format ?: return
        val queue = queue
        val count = minOf(samples.size, maxQueued - queue.frames)
        if (count <= 0) return // running behind: drop this bit to catch up
        val buffer = AVAudioPCMBuffer(pCMFormat = format, frameCapacity = count.toUInt())
        buffer.frameLength = count.toUInt()
        val out = buffer.floatChannelData?.get(0) ?: return
        for (i in 0 until count) out[i] = samples[i] / 32768f
        queue.frames += count
        player.scheduleBuffer(buffer) {
            dispatch_async(dispatch_get_main_queue()) { queue.frames -= count }
        }
    }

    override fun stop() {
        player?.stop()
        engine?.stop()
        player = null
        engine = null
        format = null
    }

    private companion object {
        /** The most sound queued for the speaker, so the most it can fall behind the baby unit. */
        const val MAX_QUEUED_MS = 300
    }
}
