package com.example.examapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.examapp.databinding.QuizResultBinding

class QuizResult : AppCompatActivity() {

    private lateinit var binding: QuizResultBinding
    private lateinit var homeBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = QuizResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        homeBtn = findViewById(R.id.homeBtn)

        val score = intent.getIntExtra("score", 0)
        val total = intent.getIntExtra("total", 0)

        val questions = intent.getSerializableExtra("questions") as ArrayList<Question>
        val selectedAnswers = intent.getSerializableExtra("selectedAnswers") as HashMap<Int, Int>

        binding.resultTitle.text = "Quiz Completed"
        binding.resultText.text = "You got $score out of $total correct!"

        // Clear any existing views if needed
        binding.resultContainer.removeAllViews()

        for ((index, question) in questions.withIndex()) {
            val selectedId = selectedAnswers[index]
            val correctId = getRadioButtonIdForAnswer(question.correctAnswer)

            val userAnswer = getAnswerTextById(question, selectedId)
            val correctAnswer = getAnswerTextById(question, correctId)

            val resultTextView = TextView(this)
            resultTextView.text = buildString {
                append("Q${index + 1}: ${question.questionText}\n")
                append("Your Answer: $userAnswer\n")

                if (selectedId == correctId) {
                    append("✅ Correct!\n")
                } else {
                    append("❌ Incorrect. Correct Answer: $correctAnswer\n")
                }
                append("\n")
            }

            resultTextView.textSize = 16f
            binding.resultContainer.addView(resultTextView)
        }

        homeBtn.setOnClickListener {
            val intent = Intent(this, StudentPage::class.java)
            startActivity(intent)
        }
    }

    private fun getAnswerTextById(question: Question, id: Int?): String {
        return when (id) {
            R.id.option1 -> question.option1
            R.id.option2 -> question.option2
            R.id.option3 -> question.option3
            R.id.option4 -> question.option4
            else -> "No Answer"
        }
    }

    private fun getRadioButtonIdForAnswer(correctAnswer: Int): Int {
        return when (correctAnswer) {
            1 -> R.id.option1
            2 -> R.id.option2
            3 -> R.id.option3
            4 -> R.id.option4
            else -> -1
        }
    }
}
