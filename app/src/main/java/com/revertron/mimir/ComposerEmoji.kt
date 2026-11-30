package com.revertron.mimir

/** Unicode text, deliberately independent of reaction identifiers and the network protocol. */
object ComposerEmoji {
    val categories = listOf(
        "😀 😃 😄 😁 😆 😅 😂 🤣 😊 🙂 😉 😍 🥰 😘 😎 🤔 😴 😢 😡 😱 🙄 😇 🥳 😭 😋 🤗 🤫 😬 😮 😐".split(' '),
        "👍 👎 👋 ✌️ 🤝 👏 🙌 🙏 💪 👌 🤞 👊 ✊ 🤙 💁 🤷".split(' '),
        "❤️ 💙 💚 💛 💜 🖤 🤍 💔 💕 💖 💯 🔥 ⭐ ✨ 🎉 🎈 ✅ ❌".split(' '),
        "🐶 🐱 🐭 🐰 🦊 🐻 🐼 🐸 🌻 🌹 🌲 🌍 ☀️ 🌙 🌈 ⚡ 🍀 ☕ 🍕 🚗".split(' ')
    )
    private val known = categories.flatten().toSet()
    fun recent(previous: List<String>, emoji: String): List<String> =
        (listOf(emoji) + previous).filter { it in known }.distinct().take(24)

    /** Do not split a surrogate pair or exceed the EditText UTF-16 length filter. */
    fun fits(text: String, start: Int, end: Int, emoji: String, limit: Int): Boolean =
        start in 0..text.length && end in start..text.length &&
            text.length - (end - start) + emoji.length <= limit &&
            listOf(start, end).none { it > 0 && it < text.length && text[it].isLowSurrogate() && text[it - 1].isHighSurrogate() }
}
