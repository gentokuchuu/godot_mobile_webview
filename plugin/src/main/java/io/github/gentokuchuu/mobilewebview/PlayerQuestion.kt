package io.github.gentokuchuu.mobilewebview

import android.app.Activity
import android.app.AlertDialog

class PlayerQuestion(activity: Activity, val words: Words, onAnswer: (Boolean) -> Unit) {
    data class Words(val text: String, val yes: String, val no: String)

    private val answer = SingleAnswer(onAnswer)
    private val dialog = AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
        .setMessage(words.text)
        .setPositiveButton(words.yes) { _, _ -> answer.give(true) }
        .setNegativeButton(words.no) { _, _ -> answer.give(false) }
        .setOnCancelListener { answer.give(false) }
        .show()

    fun close() {
        answer.refuse()
        dialog.dismiss()
    }
}
