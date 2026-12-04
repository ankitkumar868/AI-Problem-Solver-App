
package com.example.aiproblemsolving

import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class AboutActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(25, 35, 25, 25)
            setBackgroundColor(Color.rgb(245, 246, 252))
        }

        val logo = TextView(this).apply {
            text = "🤖"
            textSize = 65f
            gravity = Gravity.CENTER
        }

        val appName = TextView(this).apply {
            text = "AI Problem Solver"
            textSize = 27f
            setTextColor(Color.rgb(41, 38, 79))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 15, 0, 10)
        }

        val tagline = TextView(this).apply {
            text = "Your Smart AI Learning Assistant"
            textSize = 16f
            setTextColor(Color.DKGRAY)
            gravity = Gravity.CENTER
        }

        val aboutText = TextView(this).apply {
            text = """
                About Our App
                
                AI Problem Solver is an AI-powered learning application
                designed to help students understand and solve problems.
                
                Main Features
                
                • AI Chat Assistant
                • Coding Assistant
                • Study Solver
                • Image Problem Solver
                • Conversation History
                
                Our Mission
                
                To make learning easier, smarter and more accessible
                with the help of Artificial Intelligence.
                
                Version: 1.0
                
                Developed by
                AI Problem Solver Team
            """.trimIndent()

            textSize = 16f
            setTextColor(Color.DKGRAY)
            setPadding(0, 30, 0, 0)
            gravity = Gravity.START
        }

        mainLayout.addView(logo)
        mainLayout.addView(appName)
        mainLayout.addView(tagline)
        mainLayout.addView(aboutText)

        setContentView(mainLayout)
        supportActionBar?.title = "About Us"
    }
}
