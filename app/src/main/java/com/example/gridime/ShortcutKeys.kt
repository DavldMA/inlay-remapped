package com.example.gridime

import android.view.KeyEvent

/** What a shortcut does. [defaultKey] is the function (by its out-of-the-box button) pressed with Shift; null starts unset. */
enum class Shortcut(val title: String, val detail: String, val defaultKey: Int?) {
    WORD_LEFT("Jump word left", "Hold to keep going. Grows the selection in select mode", KeyEvent.KEYCODE_BUTTON_L1),
    WORD_RIGHT("Jump word right", "Hold to keep going. Grows the selection in select mode", KeyEvent.KEYCODE_BUTTON_R1),
    ACCENT("Accent the last letter", "Press again for the next accent", KeyEvent.KEYCODE_BUTTON_Y),
    UNDO("Undo", "Undoes the last change, where the app allows it", KeyEvent.KEYCODE_BUTTON_X),
    LANGUAGE("Switch language", "The next of your picked languages", KeyEvent.KEYCODE_BUTTON_L2),
    REDO("Redo", "Puts back what undo took, where the app allows it", null),
    SELECT_ALL("Select all", "Selects all the text in the box", null),
    COPY("Copy", "Copies the selected text", null),
    CUT("Cut", "Cuts the selected text", null),
    PASTE("Paste", "Pastes what you copied last", null),
    CLIPBOARD("Copied texts", "Opens your last copies to paste one", null),
    DELETE_WORD("Delete word", "Deletes the word before the cursor", null),
    VOICE("Voice typing", "Starts typing by voice", null),
    SETTINGS("Inlay settings", "Opens this page", null);

    val rowTitle: String get() = "Shortcut for ${title.lowercase()}"
}

/**
 * Shortcuts: hold the Shift function (RT out of the box) and press another function's button. Each [Shortcut] is on
 * one function at most and each function holds one shortcut at most, so a press can't mean two things.
 * Keys are functions, not buttons: Button mapping (ButtonRemap) moves a function, and its shortcuts go with it.
 * Saved as "NAME:key" pairs for shortcuts off their default, "NAME:-" for one turned off.
 */
class ShortcutKeys private constructor(private val keys: Map<Shortcut, Int?>) {

    constructor() : this(Shortcut.values().associateWith { it.defaultKey })

    fun keyOf(s: Shortcut): Int? = keys[s]

    fun shortcutFor(key: Int): Shortcut? = keys.entries.firstOrNull { it.value == key }?.key

    /** "{R2} + {X}" with the buttons [remap] puts those functions on, or null when [s] is off. */
    fun combo(s: Shortcut, remap: ButtonRemap = ButtonRemap()): String? =
        keyOf(s)?.let { "${ButtonRemap.badge(remap.buttonFor(SHIFT))} + ${ButtonRemap.badge(remap.buttonFor(it))}" }

    val isDefault: Boolean get() = Shortcut.values().all { keys[it] == it.defaultKey }

    /** [s] on [key]; a shortcut already there takes [s]'s old key (or none). Pressing a shortcut's own key turns it off. */
    fun with(s: Shortcut, key: Int): ShortcutKeys {
        if (key !in KEYS) return this
        val next = keys.toMutableMap()
        val old = next[s]
        if (old == key) { next[s] = null; return ShortcutKeys(next) }
        shortcutFor(key)?.let { next[it] = old }
        next[s] = key
        return ShortcutKeys(next)
    }

    fun save(): String = Shortcut.values().filter { keys[it] != it.defaultKey }
        .joinToString(",") { "${it.name}:${keys[it] ?: "-"}" }

    override fun equals(other: Any?) = other is ShortcutKeys && other.keys == keys
    override fun hashCode() = keys.hashCode()
    override fun toString() = "ShortcutKeys(${save()})"

    companion object {
        const val SHIFT = KeyEvent.KEYCODE_BUTTON_R2

        val KEYS: List<Int> = ButtonRemap.BUTTONS - SHIFT

        const val SECTION = "Shortcuts"
        const val RESET_ROW = "Reset shortcuts"

        val FIND_WORDS: Map<String, String> = Shortcut.values().associate {
            it.rowTitle to "hotkey"
        } + (RESET_ROW to "shortcut combo hotkey rebind default undo reset")

        /** Reads [save]'s text; a made-up name or key, or two shortcuts on one key, reads as the defaults. */
        fun parse(s: String?): ShortcutKeys {
            if (s.isNullOrBlank()) return ShortcutKeys()
            return runCatching {
                val next = Shortcut.values().associateWith { it.defaultKey }.toMutableMap()
                for (e in s.split(",")) {
                    val (name, key) = e.split(":").map { it.trim() }
                    next[Shortcut.valueOf(name)] = if (key == "-") null else key.toInt().also { require(it in KEYS) }
                }
                val used = next.values.filterNotNull()
                if (used.size != used.toSet().size) ShortcutKeys() else ShortcutKeys(next)
            }.getOrDefault(ShortcutKeys())
        }

        @Volatile private var cachedText: String = ""
        @Volatile private var cached: ShortcutKeys = ShortcutKeys()

        fun cachedParse(s: String): ShortcutKeys {
            if (s == cachedText) return cached
            return parse(s).also { cached = it; cachedText = s }
        }
    }
}
