package com.example.tictactoe

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.example.tictactoe.data.AppSettings
import com.example.tictactoe.databinding.ActivitySettingsBinding
import com.example.tictactoe.game.Player

/**
 * Настройки: кто делает первый ход.
 */
class SettingsActivity : AppCompatActivity() {

    private var _binding: ActivitySettingsBinding? = null
    private val binding: ActivitySettingsBinding
        get() = checkNotNull(_binding) { "Binding доступен только между onCreate и onDestroy" }

    private lateinit var settings: AppSettings

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        _binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.updatePadding(bars.left, bars.top, bars.right, bars.bottom)
            WindowInsetsCompat.CONSUMED
        }

        settings = AppSettings(this)
        binding.btnBack.setOnClickListener { finish() }

        if (settings.firstPlayer == Player.O) {
            binding.rbFirstO.isChecked = true
        } else {
            binding.rbFirstX.isChecked = true
        }

        binding.groupFirstMove.setOnCheckedChangeListener { _, checkedId ->
            settings.firstPlayer = if (checkedId == R.id.rbFirstO) Player.O else Player.X
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}
