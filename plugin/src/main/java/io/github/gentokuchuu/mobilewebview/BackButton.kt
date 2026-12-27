package io.github.gentokuchuu.mobilewebview

import android.app.Activity
import android.view.KeyEvent
import android.view.View
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback

class BackButton(private val onPressed: () -> Unit) {
    private var gameView: View? = null
    private val callback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() = onPressed()
    }

    fun take(activity: Activity?, gameView: View?) {
        give()
        (activity as? ComponentActivity)?.onBackPressedDispatcher?.addCallback(callback)
        gameView?.setOnKeyListener { _, keyCode, event -> isBack(keyCode).also { if (it) read(event) } }
        this.gameView = gameView
    }

    fun give() {
        callback.remove()
        gameView?.setOnKeyListener(null)
        gameView = null
    }

    private fun isBack(keyCode: Int) = keyCode == KeyEvent.KEYCODE_BACK

    private fun read(event: KeyEvent) {
        if (event.action == KeyEvent.ACTION_UP && !event.isCanceled) onPressed()
    }
}
