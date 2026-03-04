package com.example.examapp

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class ManageQuestionBank : AppCompatActivity() {
    private lateinit var db: QuestionBankDatabase
    private var selectedQuestionId: Int? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.manage_question_bank)

        db = QuestionBankDatabase(this)

        val questionInput = findViewById<EditText>(R.id.questionInput)
        val option1Input = findViewById<EditText>(R.id.option1Input)
        val option2Input = findViewById<EditText>(R.id.option2Input)
        val option3Input = findViewById<EditText>(R.id.option3Input)
        val option4Input = findViewById<EditText>(R.id.option4Input)
        val correctAnswerSpinner = findViewById<Spinner>(R.id.correctAnswerSpinner)
        val listView = findViewById<ListView>(R.id.questionListView)

        // My validation messages
        val noQuestionText = findViewById<TextView>(R.id.noQuestion)
        val missingOptionText = findViewById<TextView>(R.id.missingOption)

        // Buttons
        val addBtn = findViewById<Button>(R.id.addBtn)
        val updateBtn = findViewById<Button>(R.id.updateBtn)
        val deleteBtn = findViewById<Button>(R.id.deleteBtn)
        val backBtn = findViewById<Button>(R.id.backBtn)

        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, listOf(1, 2, 3, 4))
        correctAnswerSpinner.adapter = spinnerAdapter

        fun refreshList() {
            val cursor = db.getAllQuestions()
            val questions = mutableListOf<String>()
            val ids = mutableListOf<Int>()
            if (cursor.moveToFirst()) {
                do {
                    val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
                    val question = cursor.getString(cursor.getColumnIndexOrThrow("questionText"))
                    questions.add("Q$id: $question")
                    ids.add(id)
                } while (cursor.moveToNext())
            }

            listView.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, questions)
            listView.setOnItemClickListener { _, _, position, _ ->
                selectedQuestionId = ids[position]
                val cursor = db.getAllQuestions()
                cursor.moveToPosition(position)
                questionInput.setText(cursor.getString(cursor.getColumnIndexOrThrow("questionText")))
                option1Input.setText(cursor.getString(cursor.getColumnIndexOrThrow("option1")))
                option2Input.setText(cursor.getString(cursor.getColumnIndexOrThrow("option2")))
                option3Input.setText(cursor.getString(cursor.getColumnIndexOrThrow("option3")))
                option4Input.setText(cursor.getString(cursor.getColumnIndexOrThrow("option4")))
                correctAnswerSpinner.setSelection(cursor.getInt(cursor.getColumnIndexOrThrow("correctAnswer")) - 1)
            }
        }

        addBtn.setOnClickListener {
            val questionText = questionInput.text.toString().trim()
            val option1Text = option1Input.text.toString().trim()
            val option2Text = option2Input.text.toString().trim()
            val option3Text = option3Input.text.toString().trim()
            val option4Text = option4Input.text.toString().trim()
            var isValid = true

            // Validate question
            noQuestionText.text = if (questionText.isEmpty()) {
                isValid = false
                "Please enter a question."
            } else {
                ""
            }

            missingOptionText.text = if (option1Text.isEmpty() || option2Text.isEmpty() || option3Text.isEmpty() || option4Text.isEmpty()) {
                isValid = false
                "All options must be filled out."
            } else {
                ""
            }

            if (isValid) {
                db.addQuestion(
                    questionText,
                    option1Text,
                    option2Text,
                    option3Text,
                    option4Text,
                    correctAnswerSpinner.selectedItem.toString().toInt())
                Toast.makeText(this, "Question added!", Toast.LENGTH_SHORT).show()
                refreshList()
            }
        }

        updateBtn.setOnClickListener {
            selectedQuestionId?.let {
                db.updateQuestion(
                    it,
                    questionInput.text.toString(),
                    option1Input.text.toString(),
                    option2Input.text.toString(),
                    option3Input.text.toString(),
                    option4Input.text.toString(),
                    correctAnswerSpinner.selectedItem.toString().toInt()
                )
                Toast.makeText(this, "Question updated!", Toast.LENGTH_SHORT).show()
                refreshList()
            }
        }

        deleteBtn.setOnClickListener {
            selectedQuestionId?.let {
                db.deleteQuestion(it)
                Toast.makeText(this, "Question deleted!", Toast.LENGTH_SHORT).show()
                refreshList()
            }
        }
        refreshList()

        backBtn.setOnClickListener {
            finish()
        }
    }
}
