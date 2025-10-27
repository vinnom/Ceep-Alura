package br.com.alura.ceep.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.lifecycleScope
import br.com.alura.ceep.databinding.ActivitySplashScreenBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch


class SplashScreenActivity : AppCompatActivity() {

    companion object {
        private const val KEY_FIRST_ACCESS = "first_access"
        private const val DELAY_FIRST_ACCESS = 2000L
        private const val DELAY_ACCESS = 500L
    }

    private val binding by lazy {
        ActivitySplashScreenBinding.inflate(layoutInflater)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        WindowInsetsControllerCompat(window, binding.root).run {
            WindowCompat.setDecorFitsSystemWindows(window, false)
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        displaySplash()
    }

    private fun displaySplash() {
        lifecycleScope.launch {
            val duration = handleSplashDuration()
            delay(duration)
            startMainActivity()
        }
    }

    private suspend fun handleSplashDuration(): Long {
        val appAccessKey = booleanPreferencesKey(KEY_FIRST_ACCESS)
        val firstAccess =
            dataStore.data.map { settings -> settings[appAccessKey] ?: true }.first()

        return if (firstAccess) {
            dataStore.edit { settings -> settings[appAccessKey] = false }
            DELAY_FIRST_ACCESS
        } else {
            DELAY_ACCESS
        }
    }

    private fun startMainActivity() {
        startActivity(
            Intent(
                this@SplashScreenActivity,
                MainActivity::class.java
            )
        )
        finish()
    }
}