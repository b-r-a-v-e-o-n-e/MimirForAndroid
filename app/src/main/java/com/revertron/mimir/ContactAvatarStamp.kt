package com.revertron.mimir

/** Includes both storage revision and file metadata: a late or replaced image is not the same stamp. */
internal data class ContactAvatarStamp(val path: String, val size: Long, val modified: Long, val revision: Long)
