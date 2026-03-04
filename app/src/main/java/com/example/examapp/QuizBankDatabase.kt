package com.example.examapp

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class QuizBankDatabase(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME  = "quizBank.db"
        private const val DATABASE_VERSION = 2

        // Table + columns
        const val TABLE_QUIZZES          = "quizzes"
        const val COLUMN_ID              = "id"
        const val COLUMN_TITLE           = "title"
        const val COLUMN_QUESTION_IDS    = "questionIds"
        const val COLUMN_DIFFICULTY      = "difficulty"
        const val COLUMN_ATTEMPTS        = "attempts"
        const val COLUMN_DURATION_MIN    = "durationMin"
        const val COLUMN_DUE_DATE        = "dueDate"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_QUIZZES (
                $COLUMN_ID           INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_TITLE        TEXT    NOT NULL,
                $COLUMN_QUESTION_IDS TEXT    NOT NULL,
                $COLUMN_DIFFICULTY   TEXT    NOT NULL CHECK($COLUMN_DIFFICULTY IN ('Easy','Medium','Hard')),
                $COLUMN_ATTEMPTS     TEXT    NOT NULL CHECK($COLUMN_ATTEMPTS IN ('1','2','3','5','∞')),
                $COLUMN_DURATION_MIN INTEGER NOT NULL,          -- minutes
                $COLUMN_DUE_DATE     TEXT    NOT NULL           -- stored as ISO‑8601 string
            )
        """.trimIndent()
        db.execSQL(createTable)
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_QUIZZES")
        onCreate(db)
    }

    // CRUD helpers
    // Adding a quiz
    fun addQuiz(
        title: String,
        questionIdsCsv: String,
        difficulty: String,
        attempts: String,
        duration: Int,
        dueDate: String,
    ): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, title)
            put(COLUMN_QUESTION_IDS, questionIdsCsv)
            put(COLUMN_DIFFICULTY, difficulty)
            put(COLUMN_ATTEMPTS, attempts)
            put(COLUMN_DURATION_MIN, duration)
            put(COLUMN_DUE_DATE, dueDate)
        }
        return db.insert(TABLE_QUIZZES, null, values)
    }

    // Update an existing quiz by ID
    fun updateQuiz(
        id: Int,
        title: String,
        questionIdsCsv: String,
        difficulty: String,
        attempts: String,
        durationMinutes: Int,
        dueDateIso: String
    ): Int {
        val values = ContentValues().apply {
            put(COLUMN_TITLE, title)
            put(COLUMN_QUESTION_IDS, questionIdsCsv)
            put(COLUMN_DIFFICULTY, difficulty)
            put(COLUMN_ATTEMPTS, attempts)
            put(COLUMN_DURATION_MIN, durationMinutes)
            put(COLUMN_DUE_DATE, dueDateIso)
        }
        return writableDatabase.update(
            TABLE_QUIZZES,
            values,
            "$COLUMN_ID = ?",
            arrayOf(id.toString())
        )
    }

    // Fetch all quizzes
    fun getAllQuizzes(): List<Quiz> {
        val quizzes = mutableListOf<Quiz>()
        val cursor = readableDatabase.rawQuery("SELECT * FROM $TABLE_QUIZZES", null)
        if (cursor.moveToFirst()) {
            do {
                val quiz = Quiz(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(QuizBankDatabase.COLUMN_ID)),
                    title = cursor.getString(cursor.getColumnIndexOrThrow(QuizBankDatabase.COLUMN_TITLE)),
                    difficulty = cursor.getString(cursor.getColumnIndexOrThrow(QuizBankDatabase.COLUMN_DIFFICULTY)),
                    attempts = cursor.getString(cursor.getColumnIndexOrThrow(QuizBankDatabase.COLUMN_ATTEMPTS)),
                    dueDate = cursor.getString(cursor.getColumnIndexOrThrow(QuizBankDatabase.COLUMN_DUE_DATE)),
                    durationMin = cursor.getInt(cursor.getColumnIndexOrThrow(QuizBankDatabase.COLUMN_DURATION_MIN)),
                    questionIdsCsv = cursor.getString(cursor.getColumnIndexOrThrow(QuizBankDatabase.COLUMN_QUESTION_IDS))
                )
                quizzes.add(quiz)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return quizzes
    }
}
