package com.revertron.mimir

import org.junit.Assert.*
import org.junit.Test

class YggChatRegressionTest {
    @Test fun wallpaperHasConstantUniformDensityScale() {
        assertEquals(0.4375f, wallpaperScale(1f, 512), 0.0001f)
        assertEquals(0.875f, wallpaperScale(2f, 512), 0.0001f)
        assertEquals(1.3125f, wallpaperScale(3f, 512), 0.0001f)
        // Both dimensions of a 512px tile become 448px at density 2, independent of chat height.
        assertEquals(448f, 512 * wallpaperScale(2f, 512), 0.0001f)
    }
    @Test fun lateAvatarOrSamePathReplacementIsDetected() {
        val pending = ContactAvatarStamp("avatars/a.avatar", -1, -1, 10)
        val received = pending.copy(size = 2048, modified = 15)
        assertNotEquals(pending, received)
        assertNotEquals(received, received.copy(revision = 11))
        assertNotEquals(received, received.copy(modified = 16))
        assertNotEquals(received, received.copy(path = "avatars/b.avatar"))
        assertEquals(received, received.copy())
    }
}
