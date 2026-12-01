package com.revertron.mimir

import android.content.Context
import android.os.Handler
import android.os.Looper

internal fun contactAvatarStamp(context: Context, path: String, revision: Long = 0): ContactAvatarStamp {
    if (path.isBlank()) return ContactAvatarStamp("", -1, -1, revision)
    val file = resolveAvatarFile(context, path)
    return if (file.isFile) ContactAvatarStamp(path, file.length(), file.lastModified(), revision)
    else ContactAvatarStamp(path, -1, -1, revision)
}

/** No network traffic or image decoding on unchanged polls. Start/stop with the visible Activity. */
internal class ContactAvatarObserver(
    private val read: () -> ContactAvatarStamp?,
    private val changed: (ContactAvatarStamp) -> Unit
) {
    private val handler = Handler(Looper.getMainLooper())
    private var last: ContactAvatarStamp? = null
    private var running = false
    private val task = object : Runnable {
        override fun run() {
            if (!running) return
            try {
                val next = read()
                if (next != null && next != last) { changed(next); last = next }
            } catch (e: Exception) { android.util.Log.w("YggChatAvatar", "Profile refresh failed", e) }
            if (running) handler.postDelayed(this, 2500)
        }
    }
    fun start() { stop(); last = null; running = true; handler.post(task) }
    fun stop() { running = false; handler.removeCallbacks(task) }
}
