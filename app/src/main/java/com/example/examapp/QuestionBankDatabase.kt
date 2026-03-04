package com.example.examapp
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class QuestionBankDatabase(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    companion object {
        private const val DATABASE_NAME = "questionBank.db"
        private const val DATABASE_VERSION = 1
        const val TABLE_QUESTIONS = "questions"
        const val COLUMN_ID = "id"
        const val COLUMN_QUESTION_TEXT = "questionText"
        const val COLUMN_OPTION_1 = "option1"
        const val COLUMN_OPTION_2 = "option2"
        const val COLUMN_OPTION_3 = "option3"
        const val COLUMN_OPTION_4 = "option4"
        const val COLUMN_CORRECT_ANSWER = "correctAnswer"
    }

    // Creating Question Database
    override fun onCreate(db: SQLiteDatabase?) {
        val createTable = """
            CREATE TABLE $TABLE_QUESTIONS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_QUESTION_TEXT TEXT NOT NULL,
                $COLUMN_OPTION_1 TEXT NOT NULL,
                $COLUMN_OPTION_2 TEXT NOT NULL,
                $COLUMN_OPTION_3 TEXT NOT NULL,
                $COLUMN_OPTION_4 TEXT NOT NULL,
                $COLUMN_CORRECT_ANSWER INTEGER NOT NULL CHECK($COLUMN_CORRECT_ANSWER BETWEEN 1 AND 4)
            )
        """.trimIndent()
        db?.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_QUESTIONS")
        onCreate(db)
    }

    // Insert new question in database
    fun addQuestion(
        questionText: String,
        option1: String,
        option2: String,
        option3: String,
        option4: String,
        correctAnswer: Int
    ): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_QUESTION_TEXT, questionText)
            put(COLUMN_OPTION_1, option1)
            put(COLUMN_OPTION_2, option2)
            put(COLUMN_OPTION_3, option3)
            put(COLUMN_OPTION_4, option4)
            put(COLUMN_CORRECT_ANSWER, correctAnswer)
        }
        return db.insert(TABLE_QUESTIONS, null, values)
    }

    // Update existing question
    fun updateQuestion(
        id: Int,
        questionText: String,
        option1: String,
        option2: String,
        option3: String,
        option4: String,
        correctAnswer: Int
    ): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_QUESTION_TEXT, questionText)
            put(COLUMN_OPTION_1, option1)
            put(COLUMN_OPTION_2, option2)
            put(COLUMN_OPTION_3, option3)
            put(COLUMN_OPTION_4, option4)
            put(COLUMN_CORRECT_ANSWER, correctAnswer)
        }
        return db.update(TABLE_QUESTIONS, values, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }

    // Delete a question by ID
    fun deleteQuestion(id: Int): Int {
        val db = writableDatabase
        return db.delete(TABLE_QUESTIONS, "$COLUMN_ID = ?", arrayOf(id.toString()))
    }

    // Get all questions (e.g. to list or use in a quiz)
    fun getAllQuestions(): Cursor {
        val db = readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_QUESTIONS", null)
    }

    fun getAllQuestionObjects(): List<Question> {
        val questions = mutableListOf<Question>()
        val cursor = getAllQuestions()

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
                val questionText = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_QUESTION_TEXT))
                val option1 = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OPTION_1))
                val option2 = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OPTION_2))
                val option3 = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OPTION_3))
                val option4 = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_OPTION_4))
                val correctAnswer = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CORRECT_ANSWER))

                questions.add(
                    Question(id, questionText, option1, option2, option3, option4, correctAnswer)
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return questions
    }



}
