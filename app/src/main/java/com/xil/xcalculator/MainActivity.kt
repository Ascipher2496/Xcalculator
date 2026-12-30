
package com.xil.xcalculator

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var expressionView: TextView
    private lateinit var resultView: TextView

    private var expression = ""
    private var justCalculated = false

    private val blue = Color.rgb(40, 120, 255)
    private val dark = Color.rgb(15, 17, 24)
    private val buttonDark = Color.rgb(32, 36, 47)
    private val white = Color.WHITE
    private val gray = Color.rgb(155, 165, 180)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = dark
        window.navigationBarColor = dark

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(16))
            setBackgroundColor(dark)
        }

        val header = TextView(this).apply {
            text = "AHMAD CALCULATOR"
            textSize = 17f
            setTextColor(blue)
            gravity = Gravity.CENTER
            letterSpacing = 0.12f
            typeface = Typeface.DEFAULT_BOLD
        }

        root.addView(
            header,
            LinearLayout.LayoutParams(-1, dp(45))
        )

        val display = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.BOTTOM or Gravity.END
            setPadding(dp(8), dp(12), dp(8), dp(25))
        }

        expressionView = TextView(this).apply {
            textSize = 25f
            setTextColor(gray)
            gravity = Gravity.END
            maxLines = 2
        }

        resultView = TextView(this).apply {
            text = "0"
            textSize = 43f
            setTextColor(white)
            gravity = Gravity.END
            typeface = Typeface.DEFAULT_BOLD
            maxLines = 1
        }

        display.addView(
            expressionView,
            LinearLayout.LayoutParams(-1, -2)
        )

        display.addView(
            resultView,
            LinearLayout.LayoutParams(-1, dp(75))
        )

        root.addView(
            display,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        val keys = listOf(
            listOf("AC", "DEL", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "−"),
            listOf("1", "2", "3", "+"),
            listOf("±", "0", ".", "=")
        )

        keys.forEach { rowKeys ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }

            rowKeys.forEach { key ->
                val button = TextView(this).apply {
                    text = key
                    textSize = 23f
                    gravity = Gravity.CENTER
                    typeface = Typeface.DEFAULT_BOLD

                    setTextColor(
                        if (key == "=") white
                        else if (key in listOf(
                            "AC", "DEL", "%", "÷",
                            "×", "−", "+", "±"
                        )) blue else white
                    )

                    background = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = dp(18).toFloat()
                        setColor(
                            if (key == "=") blue
                            else buttonDark
                        )
                    }

                    setOnClickListener {
                        handleInput(key)
                    }
                }

                val params = LinearLayout.LayoutParams(
                    0, dp(65), 1f
                ).apply {
                    setMargins(dp(4), dp(5), dp(4), dp(5))
                }

                row.addView(button, params)
            }

            root.addView(
                row,
                LinearLayout.LayoutParams(-1, dp(75))
            )
        }

        setContentView(root)
    }

    private fun handleInput(key: String) {
        when (key) {
            "AC" -> {
                expression = ""
                resultView.text = "0"
            }

            "DEL" -> {
                if (expression.isNotEmpty()) {
                    expression = expression.dropLast(1)
                }
            }

            "=" -> {
                calculate()
                return
            }

            "±" -> toggleSign()

            "." -> {
                if (justCalculated) {
                    expression = ""
                    justCalculated = false
                }

                val last = expression.takeLastWhile {
                    it.isDigit() || it == '.'
                }

                if (!last.contains(".")) {
                    expression += if (
                        expression.isEmpty() ||
                        expression.last() in "+−×÷%"
                    ) "0." else "."
                }
            }

            "%", "+", "−", "×", "÷" -> {
                if (expression.isNotEmpty()) {
                    if (expression.last() in "+−×÷") {
                        expression = expression.dropLast(1)
                    }
                    expression += key
                }
                justCalculated = false
            }

            else -> {
                if (justCalculated) {
                    expression = ""
                    justCalculated = false
                }
                expression += key
            }
        }

        updateDisplay()
    }

    private fun toggleSign() {
        if (expression.isEmpty()) {
            expression = "-"
            return
        }

        val start = expression.indexOfLast {
            it in "+−×÷"
        } + 1

        val number = expression.substring(start)

        if (number.startsWith("-")) {
            expression = expression.substring(0, start) +
                number.drop(1)
        } else {
            expression = expression.substring(0, start) +
                "-" + number
        }
    }

    private fun updateDisplay() {
        expressionView.text = expression
        if (expression.isEmpty()) resultView.text = "0"
    }

    private fun calculate() {
        if (expression.isEmpty()) return

        try {
            val input = expression
                .replace("×", "*")
                .replace("÷", "/")
                .replace("−", "-")

            val value = CalculatorParser(input).parse()

            if (!value.isFinite()) {
                throw ArithmeticException()
            }

            val formatted = if (value == value.toLong().toDouble()) {
                value.toLong().toString()
            } else {
                String.format(
                    java.util.Locale.US, "%.8f", value
                ).trimEnd('0').trimEnd('.')
            }

            expressionView.text = expression + " ="
            resultView.text = formatted

            expression = formatted
            justCalculated = true

        } catch (e: Exception) {
            resultView.text = "Error"
            Toast.makeText(
                this,
                "عبارت ریاضی نامعتبر است",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}

private class CalculatorParser(private val input: String) {

    private var pos = 0

    fun parse(): Double {
        val result = expression()
        skipSpaces()
        if (pos != input.length) error("Invalid")
        return result
    }

    private fun expression(): Double {
        var value = term()

        while (true) {
            skipSpaces()
            if (pos >= input.length) break

            when (input[pos]) {
                '+' -> {
                    pos++
                    value += term()
                }
                '-' -> {
                    pos++
                    value -= term()
                }
                else -> break
            }
        }
        return value
    }

    private fun term(): Double {
        var value = factor()

        while (true) {
            skipSpaces()
            if (pos >= input.length) break

            when (input[pos]) {
                '*' -> {
                    pos++
                    value *= factor()
                }
                '/' -> {
                    pos++
                    val divisor = factor()
                    if (divisor == 0.0) error("Division by zero")
                    value /= divisor
                }
                else -> break
            }
        }
        return value
    }

    private fun factor(): Double {
        skipSpaces()

        var sign = 1.0

        while (pos < input.length &&
            (input[pos] == '+' || input[pos] == '-')) {
            if (input[pos] == '-') sign *= -1
            pos++
            skipSpaces()
        }

        var value = number() * sign

        while (pos < input.length && input[pos] == '%') {
            value /= 100.0
            pos++
        }

        return value
    }

    private fun number(): Double {
        skipSpaces()
        val start = pos

        while (pos < input.length &&
            (input[pos].isDigit() || input[pos] == '.')) {
            pos++
        }

        if (start == pos) error("Number expected")

        return input.substring(start, pos).toDouble()
    }

    private fun skipSpaces() {
        while (pos < input.length && input[pos].isWhitespace()) {
            pos++
        }
    }
}
