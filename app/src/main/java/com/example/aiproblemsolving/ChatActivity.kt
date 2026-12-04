
package com.example.aiproblemsolving

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class ChatActivity : AppCompatActivity() {

    private lateinit var etQuestion: EditText
    private lateinit var btnSend: Button
    private lateinit var chatContainer: LinearLayout
    private lateinit var chatScrollView: ScrollView

    private val geminiService by lazy { GeminiService() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        etQuestion = findViewById(R.id.etQuestion)
        btnSend = findViewById(R.id.btnSend)
        chatContainer = findViewById(R.id.chatContainer)
        chatScrollView = findViewById(R.id.chatScrollView)

        btnSend.setOnClickListener {
            val question = etQuestion.text.toString().trim()

            if (question.isEmpty()) {
                etQuestion.error = "Enter your question"
                return@setOnClickListener
            }

            askGemini(question)
        }
    }

    private fun askGemini(question: String) {

        // User message - Right side
        addMessage(question, true)

        etQuestion.text.clear()
        btnSend.isEnabled = false

        // Gemini thinking - Left side
        val loadingMessage = addMessage("Thinking... ✨", false)

        lifecycleScope.launch {
            try {
                val answer = geminiService.askQuestion(question)
                HistoryManager.saveHistory(
                    this@ChatActivity,
                    "Chat Assistant",
                    question,
                    answer
                )

                chatContainer.removeView(loadingMessage)

                // Gemini answer - Left side
                addMessage(answer, false)

            } catch (e: Exception) {

                chatContainer.removeView(loadingMessage)

                android.util.Log.e(
                    "CHAT_GEMINI_ERROR",
                    "Gemini request failed",
                    e
                )

                addMessage(
                    "Sorry! ${e.message ?: "Something went wrong."}",
                    false
                )

            } finally {
                btnSend.isEnabled = true
                scrollToBottom()
            }
        }
    }

    private fun addMessage(message: String, isUser: Boolean): View {

        // Message row
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = if (isUser) Gravity.END else Gravity.START
        }

        val rowParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(4, 8, 4, 8)
        }

        // Message bubble
        val textView = TextView(this).apply {
            text = message
            textSize = 15f
            setTextColor(
                if (isUser) Color.rgb(35, 48, 75)
                else Color.rgb(41, 38, 79)
            )

            setPadding(18, 13, 18, 13)

            maxWidth = (resources.displayMetrics.widthPixels * 0.75f).toInt()

            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 22f
                setColor(
                    if (isUser) Color.rgb(220, 235, 255)
                    else Color.rgb(229, 226, 255)
                )
            }
        }

        val bubbleParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        row.addView(textView, bubbleParams)
        chatContainer.addView(row, rowParams)

        scrollToBottom()

        return row
    }

    private fun scrollToBottom() {
        chatScrollView.post {
            chatScrollView.fullScroll(View.FOCUS_DOWN)
        }
    }
}
