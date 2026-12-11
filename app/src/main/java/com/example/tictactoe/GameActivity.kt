package com.example.tictactoe

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import com.example.tictactoe.data.AppSettings
import com.example.tictactoe.databinding.ActivityGameBinding
import com.example.tictactoe.game.GameEngine
import com.example.tictactoe.game.Player

/**
 * Игровой экран: поле 3×3 и счёт.
 * Клетки — обычные кнопки: при ходе меняется текст и цвет фона.
 */
class GameActivity : AppCompatActivity() {

    companion object {
        private const val RESULT_DELAY_MS = 500L
    }

    private var _binding: ActivityGameBinding? = null
    private val binding: ActivityGameBinding
        get() = checkNotNull(_binding) { "Binding доступен только между onCreate и onDestroy" }

    private lateinit var cells: List<Button>
    private lateinit var settings: AppSettings

    private val engine = GameEngine()
    private val uiHandler = Handler(Looper.getMainLooper())

    private var scoreX = 0
    private var scoreO = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        _binding = ActivityGameBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.contentRoot) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.updatePadding(bars.left, bars.top, bars.right, bars.bottom)
            WindowInsetsCompat.CONSUMED
        }

        settings = AppSettings(this)

        cells = listOf(
            binding.cell0, binding.cell1, binding.cell2,
            binding.cell3, binding.cell4, binding.cell5,
            binding.cell6, binding.cell7, binding.cell8
        )
        cells.forEachIndexed { index, cell ->
            cell.setOnClickListener { onCellClicked(index) }
        }

        binding.btnBack.setOnClickListener { finish() }
        binding.btnRestart.setOnClickListener { startNewRound() }
        binding.btnOverlayAgain.setOnClickListener { startNewRound() }
        binding.btnOverlayMenu.setOnClickListener { finish() }

        startNewRound()
    }

    private fun onCellClicked(index: Int) {
        if (!engine.makeMove(index)) return

        renderBoard()
        if (engine.isGameOver) finishRound() else updateStatus()
    }

    private fun startNewRound() {
        uiHandler.removeCallbacksAndMessages(null)
        engine.reset(settings.firstPlayer)
        hideOverlay()
        renderBoard()
        updateStatus()
        updateScore()
    }

    private fun renderBoard() {
        cells.forEachIndexed { index, cell ->
            val player = engine.cellAt(index)
            cell.isEnabled = player == null && !engine.isGameOver

            cell.text = when (player) {
                Player.X -> getString(R.string.cell_x_value)
                Player.O -> getString(R.string.cell_o_value)
                null -> ""
            }
            cell.setTextColor(
                ContextCompat.getColor(
                    this,
                    when (player) {
                        Player.X -> R.color.xColor
                        Player.O -> R.color.oColor
                        null -> R.color.textPrimary
                    }
                )
            )

            val isWinning = index in engine.winningLine
            cell.setBackgroundResource(
                if (isWinning) R.drawable.bg_cell_win else R.drawable.bg_cell
            )

            cell.contentDescription = when (player) {
                null -> getString(R.string.cell_empty)
                Player.X -> getString(R.string.cell_x)
                Player.O -> getString(R.string.cell_o)
            }
        }
    }

    private fun updateStatus() {
        val text = when (engine.currentPlayer) {
            Player.X -> getString(R.string.status_x_turn)
            Player.O -> getString(R.string.status_o_turn)
        }
        val color = when (engine.currentPlayer) {
            Player.X -> R.color.xColor
            Player.O -> R.color.oColor
        }

        binding.tvStatus.text = text
        binding.tvStatus.setTextColor(ContextCompat.getColor(this, color))
    }

    private fun finishRound() {
        val winner = engine.winner
        when (winner) {
            Player.X -> scoreX++
            Player.O -> scoreO++
            null -> Unit
        }
        updateScore()

        val title = when (winner) {
            Player.X -> getString(R.string.result_x_win)
            Player.O -> getString(R.string.result_o_win)
            null -> getString(R.string.result_draw)
        }
        val subtitle = if (winner == null) {
            getString(R.string.result_draw_subtitle)
        } else {
            getString(R.string.result_round_subtitle)
        }

        binding.tvStatus.text = getString(R.string.result_finished)
        binding.tvStatus.setTextColor(ContextCompat.getColor(this, R.color.textSecondary))

        uiHandler.postDelayed({
            if (!isFinishing && !isDestroyed) showOverlay(title, subtitle)
        }, RESULT_DELAY_MS)
    }

    private fun updateScore() {
        val text = getString(R.string.score_line, scoreX, scoreO)
        val spannable = SpannableString(text)
        val xIndex = text.indexOf('X')
        val oIndex = text.lastIndexOf('O')
        spannable.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(this, R.color.xColor)),
            xIndex,
            xIndex + 1,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        spannable.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(this, R.color.oColor)),
            oIndex,
            oIndex + 1,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        binding.tvScore.text = spannable
    }

    private fun showOverlay(title: String, subtitle: String) {
        binding.tvOverlayTitle.text = title
        binding.tvOverlaySubtitle.text = subtitle
        binding.cardResult.scaleX = 0.85f
        binding.cardResult.scaleY = 0.85f
        binding.cardResult.alpha = 0f
        binding.overlayResult.isVisible = true
        binding.cardResult.animate()
            .scaleX(1f)
            .scaleY(1f)
            .alpha(1f)
            .setDuration(220L)
            .start()
    }

    private fun hideOverlay() {
        binding.overlayResult.isVisible = false
    }

    override fun onDestroy() {
        uiHandler.removeCallbacksAndMessages(null)
        super.onDestroy()
        _binding = null
    }
}
