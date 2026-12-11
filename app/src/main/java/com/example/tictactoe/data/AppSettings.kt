package com.example.tictactoe.data

import android.content.Context
import com.example.tictactoe.game.Player

/**
 * Простые настройки приложения на SharedPreferences.
 */
class AppSettings(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /** Кто делает первый ход в новой партии. */
    var firstPlayer: Player
        get() = Player.entries
            .firstOrNull { it.name == prefs.getString(KEY_FIRST_PLAYER, null) }
            ?: Player.X
        set(value) {
            prefs.edit().putString(KEY_FIRST_PLAYER, value.name).apply()
        }

    private companion object {
        const val PREFS_NAME = "settings"
        const val KEY_FIRST_PLAYER = "first_player"
    }
}
