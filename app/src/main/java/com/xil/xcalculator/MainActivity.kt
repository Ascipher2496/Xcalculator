
package com.xil.xcalculator

import android.app.Activity
import android.os.Bundle
import android.widget.TextView
import android.widget.LinearLayout
import android.view.Gravity

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
        }

        val text = TextView(this).apply {
            text = "Ahmad Calculator"
            textSize = 28f
            gravity = Gravity.CENTER
        }

        layout.addView(text)
        setContentView(layout)
    }
}
