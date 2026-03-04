package com.example.examapp
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class AdminPage : AppCompatActivity() {
    private lateinit var quizRecyclerView: RecyclerView
    private lateinit var quizAdapter: QuizAdapter
    private val quizzes: MutableList<Quiz> = mutableListOf()
    private lateinit var createBtn: Button
    private lateinit var bankBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.admin_page)

        quizRecyclerView = findViewById(R.id.quizRecyclerView)
        quizRecyclerView.layoutManager = LinearLayoutManager(this)
        createBtn = findViewById<Button>(R.id.createBtn)
        bankBtn = findViewById<Button>(R.id.bankBtn)

        quizAdapter = QuizAdapter(quizzes) { quiz ->
            startActivity(
                Intent(this, ManageQuizBank::class.java)
                    .putExtra("quiz", quiz)
            )
        }
        quizRecyclerView.adapter = quizAdapter
        fetchQuizzes()

        // Manage Question Bank
        bankBtn.setOnClickListener {
            val intent = Intent(this, ManageQuestionBank::class.java)
            startActivity(intent)
        }

        createBtn.setOnClickListener {
            val intent = Intent(this, ManageQuizBank::class.java)
            startActivity(intent)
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
