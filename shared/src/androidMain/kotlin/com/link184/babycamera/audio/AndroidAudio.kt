package com.link184.babycamera.audio

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.os.Build
import com.link184.babycamera.AudioInput
import com.link184.babycamera.AudioOutput

/** Microphone through [AudioRecord], read on its own thread. */
class AndroidAudioInput(private val context: Context) : AudioInput {

    @Volatile
    private var record: AudioRecord? = null
    private var thread: Thread? = null

    @SuppressLint("MissingPermission") // checked just below
    override fun start(onSamples: (samples: ShortArray, count: Int, sampleRate: Int) -> Unit): String? {
        stop()
        if (context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            return "Microphone permission not granted"
        }
        // 8 kHz works on nearly every phone; the others are fallbacks, resampled to 8 kHz.
        for (rate in intArrayOf(AUDIO_SAMPLE_RATE, 16_000, 48_000, 44_100)) {
            val minBytes = AudioRecord.getMinBufferSize(rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
            if (minBytes <= 0) continue
            val created = try {
                // VOICE_RECOGNITION has no automatic gain, so the level the parent sees is stable.
                AudioRecord(
                    MediaRecorder.AudioSource.VOICE_RECOGNITION,
                    rate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    maxOf(minBytes, rate / 2), // 250 ms
                )
            } catch (e: IllegalArgumentException) {
                null
            } ?: continue
            if (created.state != AudioRecord.STATE_INITIALIZED) {
                created.release()
                continue
            }
            try {
                created.startRecording()
            } catch (e: IllegalStateException) {
                created.release()
                return "Cannot start the microphone: ${e.message}"
            }
            record = created
            thread = Thread({ readLoop(created, rate, onSamples) }, "microphone").apply { start() }
            return null
        }
        return "Cannot open the microphone"
    }

    private fun readLoop(source: AudioRecord, rate: Int, onSamples: (ShortArray, Int, Int) -> Unit) {
        val buffer = ShortArray(rate / 25) // 40 ms
        while (record === source) {
            val read = source.read(buffer, 0, buffer.size)
            if (read > 0) onSamples(buffer, read, rate) else if (read < 0) break
        }
    }

    override fun stop() {
        val current = record ?: return
        record = null
        try {
            current.stop()
        } catch (_: IllegalStateException) {
        }
        thread?.join(500)
        thread = null
        current.release()
    }
}

/**
 * Speaker through a streaming [AudioTrack]. [usage] picks the volume it follows: media for the
 * baby's sound; for an alert, the notification usage, so it plays at the phone's notification
 * volume and stays quiet when the phone is on silent.
 *
 * Kept close to live: playback starts once [START_MS] of sound is in, rather than when the whole
 * buffer is full (Android's default, which held the baby's sound a second behind), and sound
 * beyond [MAX_QUEUED_MS] in the queue is dropped. Sound held up by the Bluetooth link arrives in
 * a burst, and without that cap the delay it adds would stay for good.
 */
class AndroidAudioOutput(
    private val usage: Int = AudioAttributes.USAGE_MEDIA,
    private val contentType: Int = AudioAttributes.CONTENT_TYPE_SPEECH,
) : AudioOutput {

    private var track: AudioTrack? = null

    /** Frames handed to [track]; wraps like its playback head, so the difference stays right. */
    private var written = 0
    private var maxQueued = 0

    override fun start(sampleRate: Int): String? {
        stop()
        written = 0
        maxQueued = sampleRate * MAX_QUEUED_MS / 1_000
        val minBytes = AudioTrack.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
        return try {
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(usage)
                        .setContentType(contentType)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .build(),
                )
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setBufferSizeInBytes(maxOf(minBytes, sampleRate * 2))
                .build()
                .also {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        it.setStartThresholdInFrames(sampleRate * START_MS / 1_000)
                    } else {
                        // Before Android 12 playback starts once this is full, so the queue must be able to fill it.
                        maxQueued = it.setBufferSizeInFrames(maxQueued).takeIf { size -> size > 0 } ?: it.bufferSizeInFrames
                    }
                    it.play()
                }
            null
        } catch (e: Exception) {
            stop()
            "Cannot start the speaker: ${e.message}"
        }
    }

    override fun write(samples: ShortArray) {
        val track = track ?: return
        val room = maxQueued - (written - track.playbackHeadPosition)
        if (room <= 0) return // running behind: drop this bit to catch up
        val count = track.write(samples, 0, minOf(samples.size, room), AudioTrack.WRITE_NON_BLOCKING)
        if (count > 0) written += count
    }

    override fun stop() {
        val current = track ?: return
        track = null
        try {
            current.stop()
        } catch (_: IllegalStateException) {
        }
        current.release()
    }

    private companion object {
        /** Sound queued before playback starts: rides out small gaps between packets. */
        const val START_MS = 120

        /** The most sound queued for the speaker, so the most it can fall behind the baby unit. */
        const val MAX_QUEUED_MS = 300
    }
}
