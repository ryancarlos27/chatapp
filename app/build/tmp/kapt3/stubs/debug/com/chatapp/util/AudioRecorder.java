package com.chatapp.util;

import android.content.Context;
import android.media.MediaRecorder;
import android.os.Build;
import java.io.File;
import java.io.IOException;

/**
 * Thin wrapper around [MediaRecorder] that records AMR_NB audio to a temp file.
 * Caller is responsible for runtime RECORD_AUDIO permission.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0006\u0010\t\u001a\u00020\nJ\u0006\u0010\u000b\u001a\u00020\u0006J\b\u0010\f\u001a\u0004\u0018\u00010\u0006R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006\r"}, d2 = {"Lcom/chatapp/util/AudioRecorder;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "outputFile", "Ljava/io/File;", "recorder", "Landroid/media/MediaRecorder;", "release", "", "start", "stop", "app_debug"})
public final class AudioRecorder {
    @org.jetbrains.annotations.NotNull()
    private final android.content.Context context = null;
    @org.jetbrains.annotations.Nullable()
    private android.media.MediaRecorder recorder;
    @org.jetbrains.annotations.Nullable()
    private java.io.File outputFile;
    
    public AudioRecorder(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        super();
    }
    
    /**
     * Start recording.  Returns the output [File] (not yet complete until [stop]).
     */
    @kotlin.jvm.Throws(exceptionClasses = {java.io.IOException.class})
    @org.jetbrains.annotations.NotNull()
    public final java.io.File start() throws java.io.IOException {
        return null;
    }
    
    /**
     * Stop recording and release resources.  Returns the completed [File].
     */
    @org.jetbrains.annotations.Nullable()
    public final java.io.File stop() {
        return null;
    }
    
    public final void release() {
    }
}