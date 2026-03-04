package com.example.examapp

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import java.time.LocalDate


class StudentPage : AppCompatActivity() {
    private lateinit var quizRecyclerView: RecyclerView
    private lateinit var quizAdapter: QuizAdapter
    private val quizzes: MutableList<Quiz> = mutableListOf()

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.student_page)

        val currentDate = LocalDate.now()
        quizRecyclerView = findViewById(R.id.quizRecyclerView)
        quizRecyclerView.layoutManager = LinearLayoutManager(this)
        quizAdapter = QuizAdapter(quizzes) { quiz ->
            startActivity(
                Intent(this, SelectedQuizPage::class.java)
                    .putExtra("quiz", quiz)
            )
        }
        quizRecyclerView.adapter = quizAdapter
        fetchQuizzes()

        val sortByDurationChip = findViewById<Chip>(R.id.sortByDurationChip)
        val sortByDueDateChip = findViewById<Chip>(R.id.sortByDueDateChip)

        sortByDurationChip.setOnClickListener {
            quizzes.sortBy { it.durationMin } // ascending order: shortest first
            quizAdapter.notifyDataSetChanged()
        }

        sortByDueDateChip.setOnClickListener {
            quizzes.sortBy {
                // Parsing date if needed
                val today = LocalDate.now()
                try {
                    val parts = it.dueDate.split("/")
                    LocalDate.of(today.year, parts[1].toInt(), parts[0].toInt())
                } catch (e: Exception) {
                    today.plusYears(10) // fallback in case of parsing error
                }
            }
            quizAdapter.notifyDataSetChanged()
        }

    }

    override fun onResume() {
        super.onResume()
        fetchQuizzes()
    }

    private fun fetchQuizzes() {
        val db = QuizBankDatabase(this)
        quizzes.clear()
        quizzes.addAll(db.getAllQuizzes())
        quizAdapter.notifyDataSetChanged()
    }
}