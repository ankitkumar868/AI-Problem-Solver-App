package com.example.aiproblemsolving

import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class StudyActivity : AppCompatActivity() {

    private lateinit var etSubject: EditText
    private lateinit var etStudyQuestion: EditText
    private lateinit var btnSolveStudy: Button
    private lateinit var tvStudyResult: TextView

    private val geminiService by lazy { GeminiService() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_study)

        etSubject = findViewById(R.id.etSubject)
        etStudyQuestion = findViewById(R.id.etStudyQuestion)
        btnSolveStudy = findViewById(R.id.btnSolveStudy)
        tvStudyResult = findViewById(R.id.tvStudyResult)

        btnSolveStudy.setOnClickListener {
            solveQuestion()
        }
    }

    private fun solveQuestion() {

        val subject = etSubject.text.toString().trim()
        val question = etStudyQuestion.text.toString().trim()

        if (subject.isEmpty()) {
            etSubject.error = "Enter subject name"
            return
        }

        if (question.isEmpty()) {
            etStudyQuestion.error = "Enter your question"
            return
        }

        val keyboard = getSystemService(Context.INPUT_METHOD_SERVICE)
                as InputMethodManager
        keyboard.hideSoftInputFromWindow(etStudyQuestion.windowToken, 0)

        val originalButtonText = btnSolveStudy.text

        btnSolveStudy.isEnabled = false
        btnSolveStudy.text = "Solving..."
        tvStudyResult.text = "AI is solving your question..."

        val prompt = """
            You are an expert B.Tech study assistant.

            Subject: $subject

            Question: $question

            Give the answer in simple language.
            Explain step by step.
            Use headings and examples wherever useful.
            For exam questions, provide a structured answer.
            Support Hindi and English.
        """.trimIndent()

        lifecycleScope.launch {
            try {
                val answer = geminiService.askQuestion(prompt)
                tvStudyResult.text = answer

            } catch (e: Exception) {
                tvStudyResult.text =
                    "Error: ${e.localizedMessage ?: "Something went wrong"}"

            } finally {
                btnSolveStudy.isEnabled = true
                btnSolveStudy.text = originalButtonText
            }
        }
    }
}