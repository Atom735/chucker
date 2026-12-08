package com.chuckerteam.chucker.internal.ui

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.chuckerteam.chucker.internal.data.repository.RepositoryProvider

internal abstract class BaseChuckerActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Ensure we control insets ourselves (edge-to-edge hosts / Android 15+).
        WindowCompat.setDecorFitsSystemWindows(window, false)
        RepositoryProvider.initialize(applicationContext)
    }

    override fun setContentView(layoutResID: Int) {
        super.setContentView(layoutResID)
        applySafeSystemBars()
    }

    override fun setContentView(view: View?) {
        super.setContentView(view)
        applySafeSystemBars()
    }

    override fun setContentView(view: View?, params: ViewGroup.LayoutParams?) {
        super.setContentView(view, params)
        applySafeSystemBars()
    }

    /**
     * Pads the activity content for status/nav bars so toolbar back buttons stay tappable
     * (SafeArea equivalent).
     */
    private fun applySafeSystemBars() {
        val content = findViewById<ViewGroup>(android.R.id.content) ?: return
        val root = content.getChildAt(0) ?: return
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, windowInsets ->
            val bars: Insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            WindowInsetsCompat.CONSUMED
        }
        ViewCompat.requestApplyInsets(root)
    }

    override fun onResume() {
        super.onResume()
        isInForeground = true
    }

    override fun onPause() {
        super.onPause()
        isInForeground = false
    }

    companion object {
        var isInForeground: Boolean = false
            private set
    }

    fun showToast(message: String, toastDuration: Int = Toast.LENGTH_SHORT) {
        Toast.makeText(this.applicationContext, message, toastDuration).show()
    }
}
