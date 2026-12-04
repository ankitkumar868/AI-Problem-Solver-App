package com.example.aiproblemsolving

import android.os.Bundle
import android.content.Context
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class CodingActivity : AppCompatActivity() {

    private lateinit var spinnerLanguage: Spinner
    private lateinit var etCodingQuestion: EditText
    private lateinit var btnSolveCoding: Button
    private lateinit var tvCodingResult: TextView

    private val geminiService by lazy { GeminiService() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_coding)

        spinnerLanguage = findViewById(R.id.spinnerLanguage)
        etCodingQuestion = findViewById(R.id.etCodingQuestion)
        btnSolveCoding = findViewById(R.id.btnSolveCoding)
        tvCodingResult = findViewById(R.id.tvCodingResult)

        val languages = arrayOf(
            "Java",
            "Kotlin",
            "Python",
            "C++",
            "C"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            languages
        )

        spinnerLanguage.adapter = adapter

        btnSolveCoding.setOnClickListener {
            solveCodingQuestion()
        }
    }

    private fun solveCodingQuestion() {

        val language = spinnerLanguage.selectedItem.toString()
        val question = etCodingQuestion.text.toString().trim()

        if (question.isEmpty()) {
            etCodingQuestion.error = "Enter your coding question"
            return
        }

        val keyboard = getSystemService(Context.INPUT_METHOD_SERVICE)
                as InputMethodManager

        keyboard.hideSoftInputFromWindow(
            etCodingQuestion.windowToken,
            0
        )

        val originalButtonText = btnSolveCoding.text

        btnSolveCoding.isEnabled = false
        btnSolveCoding.text = "Solving..."
        tvCodingResult.text = "AI is generating your solution..."

        val prompt = """
            You are an expert programming assistant.

            Programming Language: $language

            User Question:
            $question

            Instructions:
            1. Explain the problem.
            2. Provide correct code in $language.
            3. Explain the code step by step.
            4. Mention time and space complexity when relevant.
            5. Use simple language.
            6. Format code clearly.
        """.trimIndent()

        lifecycleScope.launch {
            try {

                val answer = geminiService.askQuestion(prompt)

                tvCodingResult.text = answer

            } catch (e: Exception) {

                tvCodingResult.text =
                    "Error: ${e.localizedMessage ?: "Something went wrong"}"

            } finally {

                btnSolveCoding.isEnabled = true
                btnSolveCoding.text = originalButtonText
            }
        }
    }
}