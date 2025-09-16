package com.powerforarabic.ime

import android.inputmethodservice.InputMethodService
import android.os.Build
import android.text.SpannableString
import android.text.style.RelativeSizeSpan
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import androidx.core.content.ContextCompat

class PowerForArabicIME : InputMethodService() {
    private var shiftState = ShiftState.OFF
    private var keyboardLayout: LinearLayout? = null

    private val qwertyRows = listOf(
        listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح", "ج", "د"),
        listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك", "ط"),
        listOf("SHIFT", "ذ", "ء", "ؤ", "ر", "ى", "ة", "و", "ز", "ظ", "BACK"),
        listOf("SPACE")
    )

    override fun onCreateInputView(): View {
        keyboardLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            gravity = Gravity.CENTER
            setBackgroundColor(ContextCompat.getColor(context, android.R.color.black))
        }

        qwertyRows.forEach { rowKeys ->
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                gravity = Gravity.CENTER
            }

            rowKeys.forEach { key ->
                val button = Button(this).apply {
                    text = key
                    setTextColor(ContextCompat.getColor(context, android.R.color.white))
                    isAllCaps = false

                    val weight = when (key) {
                        "SPACE" -> 6.0f
                        "SHIFT", "BACK" -> 1.5f
                        else -> 1.0f
                    }
                    val height = 150
                    layoutParams = LinearLayout.LayoutParams(0, height, weight)

                    setOnClickListener { handleKeyPress(key) }
                }
                if (key == "SHIFT") {
                    button.tag = "SHIFT_KEY"
                }
                rowLayout.addView(button)
            }
            keyboardLayout?.addView(rowLayout)
        }
        updateShiftButton()
        return keyboardLayout!!
    }

    private fun handleKeyPress(key: String) {
        val connection = currentInputConnection ?: return

        when (key) {
            "SHIFT" -> handleShift()
            "BACK" -> connection.deleteSurroundingText(1, 0)
            "SPACE" -> connection.commitText(" ", 1)
            else -> {
                val charToCommit = key.first().toString()
                val isCapital = shiftState == ShiftState.SHIFTED || shiftState == ShiftState.CAPS_LOCKED

                if (isCapital && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    val spannable = SpannableString(charToCommit)
                    spannable.setSpan(RelativeSizeSpan(1.75f), 0, spannable.length, 0)
                    connection.commitText(spannable, 1)
                } else {
                    connection.commitText(charToCommit, 1)
                }

                if (shiftState == ShiftState.SHIFTED) {
                    shiftState = ShiftState.OFF
                    updateShiftButton()
                }
            }
        }
    }

    private fun handleShift() {
        shiftState = when (shiftState) {
            ShiftState.OFF -> ShiftState.SHIFTED
            ShiftState.SHIFTED -> ShiftState.CAPS_LOCKED
            ShiftState.CAPS_LOCKED -> ShiftState.OFF
        }
        updateShiftButton()
    }

    private fun updateShiftButton() {
        val shiftButton = keyboardLayout?.findViewWithTag<Button>("SHIFT_KEY") ?: return
        shiftButton.text = when (shiftState) {
            ShiftState.OFF -> "↑"
            ShiftState.SHIFTED -> "⬆"
            ShiftState.CAPS_LOCKED -> "⬆🔒"
        }
    }

    enum class ShiftState {
        OFF,
        SHIFTED,
        CAPS_LOCKED
    }
}
