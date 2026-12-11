package com.example.gridime

import android.content.Context
import android.widget.TextView

class ShortcutRow(
    context: Context,
    val shortcut: Shortcut,
    /** "{R2} + {X}" with the buttons that do those functions now, or null when the shortcut is off. */
    private val combo: String?,
    private val onPress: (ShortcutRow) -> Unit
) : SettingRow(context, shortcut.rowTitle, shortcut.detail), ListensForButton {

    init { showCombo() }

    private fun showCombo() = setControl(
        if (combo != null) BadgeLineView(context, HintText.parse(combo), buttonStyle,
            Design.TYPE_CAPTION, SettingsStyle.textSecondary, badgeScale = Design.BADGE_ROW)
        else label("Off", SettingsStyle.textSecondary)
    )

    private fun label(text: String, color: Int) = TextView(context).apply {
        this.text = text; textSize = Design.TYPE_ROW; typeface = SettingsStyle.medium; setTextColor(color)
    }

    override fun listen(on: Boolean) {
        if (on) {
            setTexts(rowTitle, "Press the button to use with Shift. Its own button again turns it off. The D-pad cancels")
            setControl(label("Press a button", SettingsStyle.textPrimary))
        } else {
            setTexts(rowTitle, shortcut.detail)
            showCombo()
        }
    }

    override fun activate() {
        sounds?.confirm()
        onPress(this)
    }
}
