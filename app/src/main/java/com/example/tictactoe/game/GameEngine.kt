package com.example.tictactoe.game

/**
 * Символ игрока. X всегда ходит первым.
 */
enum class Player {
    X,
    O;

    val opponent: Player
        get() = if (this == X) O else X
}

/**
 * Логика партии в крестики-нолики 3×3.
 *
 * Класс ничего не знает об Android: его можно тестировать обычными JUnit-тестами
 * и переиспользовать в любой другой оболочке.
 */
class GameEngine {

    private val cells = arrayOfNulls<Player>(CELL_COUNT)

    /** Игрок, который ходит следующим. */
    var currentPlayer: Player = Player.X
        private set

    /** Победитель партии или `null`, если партия ещё идёт либо закончилась ничьей. */
    var winner: Player? = null
        private set

    /** Индексы клеток победной линии (пусто, если победы нет). */
    var winningLine: List<Int> = emptyList()
        private set

    /** `true`, если поле заполнено и победителя нет. */
    var isDraw: Boolean = false
        private set

    val isGameOver: Boolean
        get() = winner != null || isDraw

    /** Копия поля: `null` — пустая клетка. */
    val board: List<Player?>
        get() = cells.toList()

    fun cellAt(index: Int): Player? = cells[index]

    /**
     * Ставит символ текущего игрока в клетку [index].
     *
     * @return `true`, если ход принят; `false`, если клетка занята, индекс вне поля
     *         или партия уже закончена.
     */
    fun makeMove(index: Int): Boolean {
        if (isGameOver || index !in cells.indices || cells[index] != null) return false

        val player = currentPlayer
        cells[index] = player

        val line = LINES.firstOrNull { line -> line.all { cells[it] == player } }
        when {
            line != null -> {
                winner = player
                winningLine = line
            }

            cells.all { it != null } -> isDraw = true

            else -> currentPlayer = player.opponent
        }
        return true
    }

    /** Начинает новую партию. [startPlayer] делает первый ход. */
    fun reset(startPlayer: Player = Player.X) {
        cells.fill(null)
        currentPlayer = startPlayer
        winner = null
        winningLine = emptyList()
        isDraw = false
    }

    companion object {
        const val BOARD_SIZE = 3
        const val CELL_COUNT = BOARD_SIZE * BOARD_SIZE

        /** Все выигрышные линии: 3 по горизонтали, 3 по вертикали, 2 диагонали. */
        val LINES: List<List<Int>> = listOf(
            listOf(0, 1, 2),
            listOf(3, 4, 5),
            listOf(6, 7, 8),
            listOf(0, 3, 6),
            listOf(1, 4, 7),
            listOf(2, 5, 8),
            listOf(0, 4, 8),
            listOf(2, 4, 6)
        )
    }
}
