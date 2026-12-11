package com.example.gridime

import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShortcutKeysTest {
    private val A = KeyEvent.KEYCODE_BUTTON_A
    private val X = KeyEvent.KEYCODE_BUTTON_X
    private val Y = KeyEvent.KEYCODE_BUTTON_Y
    private val L2 = KeyEvent.KEYCODE_BUTTON_L2
    private val R2 = KeyEvent.KEYCODE_BUTTON_R2
    private val SELECT = KeyEvent.KEYCODE_BUTTON_SELECT

    @Test fun defaultsMatchTheOldCombos() {
        val k = ShortcutKeys()
        assertTrue(k.isDefault)
        assertEquals("", k.save())
        assertEquals(Shortcut.UNDO, k.shortcutFor(X))
        assertEquals(Shortcut.ACCENT, k.shortcutFor(Y))
        assertEquals(Shortcut.LANGUAGE, k.shortcutFor(L2))
        assertNull(k.shortcutFor(A))
        assertNull(k.keyOf(Shortcut.COPY))
        assertEquals("{R2} + {X}", k.combo(Shortcut.UNDO))
        assertNull(k.combo(Shortcut.PASTE))
    }

    @Test fun movingOntoATakenKeySwaps() {
        val k = ShortcutKeys().with(Shortcut.UNDO, Y)
        assertEquals(Y, k.keyOf(Shortcut.UNDO))
        assertEquals(X, k.keyOf(Shortcut.ACCENT))
    }

    @Test fun anUnsetShortcutTakingAKeyLeavesTheOtherOff() {
        val k = ShortcutKeys().with(Shortcut.PASTE, X)
        assertEquals(Shortcut.PASTE, k.shortcutFor(X))
        assertNull(k.keyOf(Shortcut.UNDO))
    }

    @Test fun itsOwnKeyAgainTurnsItOff() {
        val k = ShortcutKeys().with(Shortcut.UNDO, X)
        assertNull(k.keyOf(Shortcut.UNDO))
        assertNull(k.shortcutFor(X))
    }

    @Test fun shiftAndTheDpadCantBeKeys() {
        val k = ShortcutKeys()
        assertEquals(k, k.with(Shortcut.COPY, R2))
        assertEquals(k, k.with(Shortcut.COPY, KeyEvent.KEYCODE_DPAD_UP))
    }

    @Test fun savesAndReadsBack() {
        val k = ShortcutKeys().with(Shortcut.COPY, SELECT).with(Shortcut.PASTE, X)
        assertEquals(k, ShortcutKeys.parse(k.save()))
        assertEquals(k, ShortcutKeys.cachedParse(k.save()))
    }

    @Test fun oddTextReadsAsDefaults() {
        for (s in listOf("NOPE:96", "UNDO:999", "UNDO:$R2", "UNDO:$Y", "garbage", "UNDO"))
            assertTrue(s, ShortcutKeys.parse(s).isDefault)
    }

    @Test fun findHasEveryRow() {
        for (s in Shortcut.values()) assertTrue(s.rowTitle in ShortcutKeys.FIND_WORDS)
        assertTrue(ShortcutKeys.RESET_ROW in ShortcutKeys.FIND_WORDS)
    }
}
