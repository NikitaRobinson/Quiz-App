package com.example.examapp

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import android.util.Log
import androidx.annotation.RequiresApi
import java.time.LocalDate
import android.view.View
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
class SelectedQuizPage : AppCompatActivity() {
    private lateinit var quiz: Quiz

    private val PREFS_NAME = "quiz_attempts_prefs"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.selected_quiz_page)

        val sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        val currentDate = LocalDate.now()

        val receivedQuiz = intent.getSerializableExtra("quiz")
        if (receivedQuiz is Quiz) {
            quiz = receivedQuiz
        } else {
            Log.e("QUIZ_ERROR", "No quiz passed to QuizSTART activity!")
            finish()
            return
        }

        val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
        val dueDateWithYear = "${quiz.dueDate}/${currentDate.year}"
        val quizDueDate = LocalDate.parse(dueDateWithYear, formatter)

        val titleTextView = findViewById<TextView>(R.id.titleTextView)
        val difficultyTextView = findViewById<TextView>(R.id.difficultyTextView)
        val attemptsTextView = findViewById<TextView>(R.id.attemptsTextView)
        val dueDateTextView = findViewById<TextView>(R.id.dueDateTextView)
        val durationTextView = findViewById<TextView>(R.id.durationTextView)
        val backBtn = findViewById<Button>(R.id.backBtn)
        val startBtn = findViewById<Button>(R.id.startBtn)

        titleTextView.text = quiz.title
        difficultyTextView.text = quiz.difficulty
        attemptsTextView.text = quiz.attempts
        dueDateTextView.text = quiz.dueDate
        durationTextView.text = "${quiz.durationMin} minutes"

        // Create a unique key for this quiz based on the title
        val attemptsKey = "attempts_${quiz.title}"

        // Load previous attempt count
        val previousAttempts = sharedPreferences.getInt(attemptsKey, 0)

        // Determine allowed attempts
        val allowedAttempts: Int? = if (quiz.attempts == "∞") null else quiz.attempts.toIntOrNull()

        // Hide button if already reached max attempts/ past due date
        if (quizDueDate.isBefore(currentDate) || (allowedAttempts != null && previousAttempts >= allowedAttempts)) {
            startBtn.visibility = View.GONE
        } else {
            startBtn.setOnClickListener {
                // Update the attempt counter
                val newAttemptCount = previousAttempts + 1
                sharedPreferences.edit().putInt(attemptsKey, newAttemptCount).apply()

                // Start the quiz
                val intent = Intent(this, QuizSTART::class.java)
                intent.putExtra("quiz", quiz)
                intent.putExtra("quiz_duration", quiz.durationMin)
                startActivity(intent)

                // After starting, check if attempts are now exhausted
                if (allowedAttempts != null && newAttemptCount >= allowedAttempts) {
                    startBtn.visibility = View.GONE
                }
            }
        }

        backBtn.setOnClickListener {
            startActivity(Intent(this, StudentPage::class.java))
        }
    }
}

