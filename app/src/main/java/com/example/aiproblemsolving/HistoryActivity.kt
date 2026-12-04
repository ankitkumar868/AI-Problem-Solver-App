package com.example.aiproblemsolving

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryActivity : AppCompatActivity() {

    private lateinit var historyContainer: LinearLayout
    private lateinit var tvHistoryCount: TextView
    private lateinit var tvEmpty: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        historyContainer = findViewById(R.id.historyContainer)
        tvHistoryCount = findViewById(R.id.tvHistoryCount)
        tvEmpty = findViewById(R.id.tvEmpty)

        findViewById<TextView>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<TextView>(R.id.btnClearHistory).setOnClickListener {
            confirmClearHistory()
        }

        loadHistory()
    }

    override fun onResume() {
        super.onResume()
        if (::historyContainer.isInitialized) {
            loadHistory()
        }
    }

    private fun loadHistory() {

        historyContainer.removeAllViews()

        val history = HistoryManager.getHistory(this)

        tvHistoryCount.text =
            "${history.size} conversations saved"

        tvEmpty.visibility =
            if (history.isEmpty()) View.VISIBLE else View.GONE

        historyContainer.visibility =
            if (history.isEmpty()) View.GONE else View.VISIBLE

        history.forEach { item ->
            historyContainer.addView(createHistoryCard(item))
        }
    }

    private fun createHistoryCard(item: HistoryItem): View {

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(15), dp(16), dp(14))
            background = roundedBackground("#FFFFFF", 18)
            elevation = dp(2).toFloat()
        }

        val cardParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(13)
        }

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val category = TextView(this).apply {
            text = item.category
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(92, 77, 190))
            setPadding(dp(10), dp(6), dp(10), dp(6))
            background = roundedBackground("#EFEDFF", 20)
        }

        val date = TextView(this).apply {
            text = SimpleDateFormat(
                "dd MMM, hh:mm a",
                Locale.getDefault()
            ).format(Date(item.timestamp))
            textSize = 11f
            setTextColor(Color.rgb(130, 130, 150))
            gravity = Gravity.END
        }

        topRow.addView(category)

        topRow.addView(
            date,
            LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        )

        val question = TextView(this).apply {
            text = item.question
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(41, 38, 79))
            maxLines = 2
            setPadding(0, dp(14), 0, dp(8))
        }

        val answer = TextView(this).apply {
            text = item.answer
            textSize = 13f
            setTextColor(Color.rgb(105, 105, 125))
            maxLines = 3
            setPadding(0, 0, 0, dp(12))
        }

        val bottomRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val openText = TextView(this).apply {
            text = "View Conversation  →"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(113, 101, 232))
        }

        val deleteText = TextView(this).apply {
            text = "Delete"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(214, 76, 96))
            setPadding(dp(12), dp(8), 0, dp(8))

            setOnClickListener {
                confirmDelete(item)
            }
        }

        bottomRow.addView(
            openText,
            LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        )

        bottomRow.addView(deleteText)

        card.addView(topRow)
        card.addView(question)
        card.addView(answer)
        card.addView(bottomRow)

        card.setOnClickListener {
            showConversation(item)
        }

        return card.apply {
            tag = item.id
            layoutParams = cardParams
        }
    }

    private fun showConversation(item: HistoryItem) {

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(10), dp(20), dp(10))
        }

        val questionTitle = TextView(this).apply {
            text = "YOUR QUESTION"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(113, 101, 232))
        }

        val questionText = TextView(this).apply {
            text = item.question
            textSize = 16f
            setTextColor(Color.rgb(41, 38, 79))
            setPadding(0, dp(7), 0, dp(18))
        }

        val answerTitle = TextView(this).apply {
            text = "AI ANSWER"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.rgb(113, 101, 232))
        }

        val answerText = TextView(this).apply {
            text = item.answer
            textSize = 15f
            setTextColor(Color.rgb(65, 65, 85))
            setPadding(0, dp(7), 0, dp(10))
        }

        content.addView(questionTitle)
        content.addView(questionText)
        content.addView(answerTitle)
        content.addView(answerText)

        val scrollView = android.widget.ScrollView(this).apply {
            addView(content)
        }

        AlertDialog.Builder(this)
            .setTitle(item.category)
            .setView(scrollView)
            .setPositiveButton("Close", null)
            .show()
    }

    private fun confirmDelete(item: HistoryItem) {

        AlertDialog.Builder(this)
            .setTitle("Delete conversation?")
            .setMessage("Are you sure you want to delete this history?")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ ->
                HistoryManager.deleteHistory(this, item.id)
                loadHistory()
            }
            .show()
    }

    private fun confirmClearHistory() {

        val history = HistoryManager.getHistory(this)

        if (history.isEmpty()) {
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Clear all history?")
            .setMessage("This will permanently delete all saved conversations from this device.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Clear All") { _, _ ->
                HistoryManager.clearHistory(this)
                loadHistory()
            }
            .show()
    }

    private fun roundedBackground(
        color: String,
        radius: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.parseColor(color))
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
