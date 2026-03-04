package com.example.examapp

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import java.text.SimpleDateFormat
import java.util.*

class ManageQuizBank : AppCompatActivity() {
    private val questions = ArrayList<Question>()
    private lateinit var questionAdapter: QuestionAdapter
    private lateinit var db: QuizBankDatabase
    private var editingQuiz: Quiz? = null
    private val selectedStates = mutableListOf<Boolean>()

    companion object {
        const val EXTRA_QUIZ          = "quiz"
        const val EXTRA_SELECTED      = "selectedQuestions"
        const val REQ_SELECT_QUESTIONS = 101
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.manage_quiz_bank)
        db = QuizBankDatabase(this)

        // Defined Variables
        val titleEdit      : EditText   = findViewById(R.id.quizTitle)
        val durationInput  : EditText   = findViewById(R.id.durationInput)
        val dueInput       : EditText   = findViewById(R.id.dueInput)
        val diffGroup      : ChipGroup  = findViewById(R.id.difficultyChipGroup)
        val attemptsGroup  : ChipGroup  = findViewById(R.id.attemptsChipGroup)
        val createBtn      : Button     = findViewById(R.id.createBtn)
        val addQuestionBtn : Button     = findViewById(R.id.addQuestionBtn)
        val bankBtn        : Button     = findViewById(R.id.bankBtn)
        val homeBtn        : Button     = findViewById(R.id.homeBtn)
        val noTitle        : TextView   = findViewById(R.id.noTitle)
        val noQuestions    : TextView   = findViewById(R.id.noQuestions)
        val noDifficulty   : TextView   = findViewById(R.id.noDifficulty)
        val noAttempts     : TextView   = findViewById(R.id.noAttempts)

        // RecyclerView
        val recycler: RecyclerView = findViewById(R.id.questionList)
        recycler.layoutManager     = LinearLayoutManager(this)
        questionAdapter            = QuestionAdapter(questions)
        recycler.adapter           = questionAdapter

        // Determine create vs edit
        editingQuiz = intent.getSerializableExtra(EXTRA_QUIZ) as? Quiz
        val isEdit = editingQuiz != null
        if (isEdit) {
            createBtn.text = "Save Changes"
            preFillFields(editingQuiz!!, titleEdit, durationInput, dueInput, diffGroup, attemptsGroup)
            questions.addAll(parseQuestionIds(editingQuiz!!.questionIdsCsv))
            // Remember selected questions
            selectedStates.clear()
            selectedStates.addAll(List(questions.size) { true })
            questionAdapter.notifyDataSetChanged()
        }

        addQuestionBtn.setOnClickListener {
            val currentIds = questions.map { it.id }
            startActivityForResult(
                Intent(this, SelectQuestions::class.java)
                    .putIntegerArrayListExtra("preIds", ArrayList(currentIds)),
                REQ_SELECT_QUESTIONS
            )
        }

        // Return to Admin Page
        homeBtn.setOnClickListener {
            val intent = Intent(this, AdminPage::class.java)
            startActivity(intent)
        }

        // Manage Question Bank
        bankBtn.setOnClickListener {
            val intent = Intent(this, ManageQuestionBank::class.java)
            startActivity(intent)
        }

        // Duration buttons (+5/10/30/Clear)
        fun minutes() = durationInput.text.toString().toIntOrNull() ?: 0
        fun setMinutes(m: Int) = durationInput.setText(m.toString())

        findViewById<Button>(R.id.fiveBtn)   .setOnClickListener { setMinutes(minutes() + 5)  }
        findViewById<Button>(R.id.tenBtn)    .setOnClickListener { setMinutes(minutes() + 10) }
        findViewById<Button>(R.id.thirtyBtn) .setOnClickListener { setMinutes(minutes() + 30) }
        findViewById<Button>(R.id.clearBtn)  .setOnClickListener { setMinutes(0) }

        // DatePicker (dd/MM)
        val dateFmt = SimpleDateFormat("dd/MM", Locale.getDefault())
        dueInput.apply {
            isFocusable = false; isClickable = true
            setOnClickListener {
                val now = Calendar.getInstance()
                DatePickerDialog(
                    this@ManageQuizBank,
                    { _, y, m, d -> now.set(y, m, d); setText(dateFmt.format(now.time)) },
                    now[Calendar.YEAR], now[Calendar.MONTH], now[Calendar.DAY_OF_MONTH]
                ).show()
            }
        }

        // SAVE / CREATE button
        createBtn.setOnClickListener {
            // validation
            var ok = true
            val title = titleEdit.text.toString().trim()
            if (title.isEmpty()) { noTitle.text = "Enter title"; ok = false } else noTitle.text = ""

            if (questions.isEmpty()) { noQuestions.text = "Add questions"; ok = false } else noQuestions.text = ""

            val diffChip = diffGroup.findViewById<Chip>(diffGroup.checkedChipId)
            val attemptsChip = attemptsGroup.findViewById<Chip>(attemptsGroup.checkedChipId)
            val diffText = diffChip?.text?.toString().also {
                noDifficulty.visibility = if (it==null) View.VISIBLE else View.GONE
            } ?: run { ok=false; "" }
            val attemptsText = attemptsChip?.text?.toString().also {
                noAttempts.visibility = if (it==null) View.VISIBLE else View.GONE
            } ?: run { ok=false; "" }

            if (!ok) return@setOnClickListener

            val newMinutes = minutes()
            val newDue     = dueInput.text.toString().trim()
            val csvIds     = questions.joinToString(",") { it.id.toString() }

            if (isEdit) {
                db.updateQuiz(
                    id = editingQuiz!!.id,
                    title = title, questionIdsCsv = csvIds,
                    difficulty = diffText, attempts = attemptsText,
                    durationMinutes = newMinutes, dueDateIso = newDue
                )
                Toast.makeText(this, "Quiz updated!", Toast.LENGTH_SHORT).show()
            } else {
                val newId = db.addQuiz(
                    title, csvIds, diffText, attemptsText, newMinutes, newDue
                )
                Toast.makeText(this, "Quiz created (id $newId)", Toast.LENGTH_SHORT).show()
            }
            finish()
        }
    }

    // Prefill data
    private fun preFillFields(
        q: Quiz,
        title: EditText,
        minutes: EditText,
        due: EditText,
        diffGroup: ChipGroup,
        attemptsGroup: ChipGroup
    ) {
        title.setText(q.title)
        minutes.setText(q.durationMin.toString())
        due.setText(q.dueDate)
        // select difficulty chip
        selectChipByText(diffGroup, q.difficulty)
        selectChipByText(attemptsGroup, q.attempts)
    }

    private fun selectChipByText(group: ChipGroup, text: String) {
        for (i in 0 until group.childCount) {
            val chip = group.getChildAt(i) as Chip
            if (chip.text.toString().equals(text, ignoreCase = true)) {
                chip.isChecked = true; break
            }
        }
    }

    private fun parseQuestionIds(csv: String): List<Question> {
        if (csv.isBlank()) return emptyList()
        val wantedIds = csv.split(",").mapNotNull { it.toIntOrNull() }.toSet()
        val allQuestions = QuestionBankDatabase(this).getAllQuestionObjects()
        return allQuestions.filter { it.id in wantedIds }
    }

    // Receive updated question list
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_SELECT_QUESTIONS && resultCode == RESULT_OK && data != null) {
            val updated = data.getSerializableExtra(EXTRA_SELECTED) as? ArrayList<Question> ?: return
            questions.clear(); questions.addAll(updated)
            questionAdapter.notifyDataSetChanged()
        }
    }

}
