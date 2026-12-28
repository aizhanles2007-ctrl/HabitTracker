package com.example.habittracker.focus

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import androidx.core.net.toUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Таңдалған дыбысты тоқтатқанша қайталап ойнатады. */
class SoundPlayer(private val context: Context) {

    private var track: AudioTrack? = null
    private var player: MediaPlayer? = null

    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
        .build()

    /** Дыбыс ойнамаса да таймер жүре береді, сондықтан қате қолданбаны құлатпайды. */
    suspend fun play(sound: FocusSound, customUri: String?) {
        release()
        try {
            when (sound) {
                FocusSound.SILENT -> Unit
                FocusSound.CUSTOM -> customUri?.let { playFile(it.toUri()) }
                else -> playGenerated(sound)
            }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            Log.w("SoundPlayer", "Дыбыс ойнамады: $sound", e)
            release()
        }
    }

    private suspend fun playGenerated(sound: FocusSound) {
        val samples = withContext(Dispatchers.Default) { SoundSynth.loop(sound) }
        track = AudioTrack.Builder()
            .setAudioAttributes(attributes)
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(SoundSynth.SAMPLE_RATE)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(samples.size * Short.SIZE_BYTES)
            .build()
            .apply {
                write(samples, 0, samples.size)
                setLoopPoints(0, samples.size, -1)
                play()
            }
    }

    private suspend fun playFile(uri: Uri) {
        player = withContext(Dispatchers.IO) {
            MediaPlayer().apply {
                setAudioAttributes(attributes)
                setDataSource(context, uri)
                isLooping = true
                prepare()
            }
        }.also { it.start() }
    }

    fun pause() {
        track?.pause()
        player?.pause()
    }

    fun resume() {
        track?.play()
        player?.start()
    }

    fun release() {
        track?.release()
        track = null
        player?.release()
        player = null
    }
}
