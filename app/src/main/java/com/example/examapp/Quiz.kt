package com.example.examapp
import java.io.Serializable

data class Quiz(
    val id: Int,
    val title: String,
    val difficulty: String,
    val attempts: String,
    val dueDate: String,
    val durationMin: Int,
    val questionIdsCsv: String
) : Serializable {
    fun getQuestionIds(): List<Int> {
        return questionIdsCsv.split(",").mapNotNull { it.toIntOrNull() }
    }
}

