package com.example.examapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SelectQuestions : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.select_questions)

        val recycler = findViewById<RecyclerView>(R.id.selectableQuestionList)
        val confirm  = findViewById<Button>(R.id.confirmSelectionBtn)

        val db = QuestionBankDatabase(this)
        val allQs = db.getAllQuestionObjects()

        /* ─── NEW: ids that were already selected ─── */
        val preIds = intent.getIntegerArrayListExtra("preIds")?.toSet() ?: emptySet()

        val adapter = SelectableQuestionAdapter(allQs, preIds)   // ← pass in
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        confirm.setOnClickListener {
            val picked = adapter.getSelectedQuestions()
            setResult(
                RESULT_OK,
                Intent().putExtra(ManageQuizBank.EXTRA_SELECTED, ArrayList(picked))
            )
            finish()
        }
    }
}

