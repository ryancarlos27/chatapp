package com.chatapp.util

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File
import java.io.IOException

/**
 * Thin wrapper around [MediaRecorder] that records AMR_NB audio to a temp file.
 * Caller is responsible for runtime RECORD_AUDIO permission.
 */
class AudioRecorder(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null

    /** Start recording.  Returns the output [File] (not yet complete until [stop]). */
    @Throws(IOException::class)
    fun start(): File {
        val dir  = context.cacheDir
        val file = File.createTempFile("voice_", ".m4a", dir)
        outputFile = file

        recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioSamplingRate(44_100)
            setAudioEncodingBitRate(128_000)
            setOutputFile(file.absolutePath)
            prepare()
            start()
        }

        return file
    }

    /** Stop recording and release resources.  Returns the completed [File]. */
    fun stop(): File? {
        return try {
            recorder?.apply { stop(); release() }
            recorder = null
            outputFile
        } catch (e: Exception) {
            null
        }
    }

    fun release() {
        recorder?.release()
        recorder = null
    }
}
