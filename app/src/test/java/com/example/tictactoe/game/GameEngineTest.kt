package com.example.tictactoe.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineTest {

    @Test
    fun `players alternate turns`() {
        val engine = GameEngine()

        assertEquals(Player.X, engine.currentPlayer)
        assertTrue(engine.makeMove(0))
        assertEquals(Player.O, engine.currentPlayer)
        assertTrue(engine.makeMove(1))
        assertEquals(Player.X, engine.currentPlayer)
    }

    @Test
    fun `x wins on the top row`() {
        val engine = GameEngine()

        engine.makeMove(0)
        engine.makeMove(3)
        engine.makeMove(1)
        engine.makeMove(4)
        engine.makeMove(2)

        assertEquals(Player.X, engine.winner)
        assertEquals(listOf(0, 1, 2), engine.winningLine)
        assertTrue(engine.isGameOver)
    }

    @Test
    fun `move into an occupied cell is rejected`() {
        val engine = GameEngine()

        engine.makeMove(4)

        assertFalse(engine.makeMove(4))
        assertEquals(Player.X, engine.cellAt(4))
        assertEquals(Player.O, engine.currentPlayer)
    }

    @Test
    fun `no moves after the game is over`() {
        val engine = GameEngine()

        engine.makeMove(0)
        engine.makeMove(3)
        engine.makeMove(1)
        engine.makeMove(4)
        engine.makeMove(2)

        assertFalse(engine.makeMove(8))
        assertNull(engine.cellAt(8))
    }

    @Test
    fun `full board without a winner is a draw`() {
        val engine = GameEngine()

        // X O X
        // X O O
        // O X X
        listOf(0, 1, 2, 4, 3, 5, 7, 6, 8).forEach { engine.makeMove(it) }

        assertTrue(engine.isDraw)
        assertNull(engine.winner)
        assertTrue(engine.isGameOver)
        assertTrue(engine.winningLine.isEmpty())
    }

    @Test
    fun `reset clears the board`() {
        val engine = GameEngine()
        engine.makeMove(4)

        engine.reset()

        assertNull(engine.cellAt(4))
        assertEquals(Player.X, engine.currentPlayer)
        assertFalse(engine.isGameOver)
    }

    @Test
    fun `reset can start with the other player`() {
        val engine = GameEngine()

        engine.reset(Player.O)

        assertEquals(Player.O, engine.currentPlayer)
        assertNull(engine.cellAt(0))
        assertFalse(engine.isGameOver)
    }
}
