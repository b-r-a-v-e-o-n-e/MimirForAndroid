package com.revertron.mimir

import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class AvatarRegressionTest {
    @Test fun scaledSquareAndPortraitStayAlive() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        for ((w, h) in listOf(300 to 300, 300 to 500, 500 to 300, 256 to 256, 128 to 128)) {
            val file = File.createTempFile("avatar-test", ".png", context.cacheDir)
            try {
                val src = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                src.eraseColor(Color.RED)
                file.outputStream().use { assertTrue(src.compress(Bitmap.CompressFormat.PNG, 100, it)) }
                src.recycle()
                val avatar = requireNotNull(loadSquareAvatar(context, Uri.fromFile(file), 256))
                assertFalse(avatar.isRecycled)
                assertEquals(minOf(w, h, 256), avatar.width)
                assertEquals(avatar.width, avatar.height)
                assertEquals(Color.RED, avatar.getPixel(0, 0))
                avatar.recycle()
            } finally { file.delete() }
        }
    }
}
