package com.example.examapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class QuizAdapter(
    private val quizzes: List<Quiz>,
    private val onQuizClick: (Quiz) -> Unit
) : RecyclerView.Adapter<QuizAdapter.QuizViewHolder>() {

    inner class QuizViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title      : TextView = itemView.findViewById(R.id.quizTitle)
        val difficulty : TextView = itemView.findViewById(R.id.quizDifficulty)
        val duration   : TextView = itemView.findViewById(R.id.quizDuration)
        val dueDate    : TextView = itemView.findViewById(R.id.quizDueDate)
        val attempts   : TextView = itemView.findViewById(R.id.attemptsTextView)

        init {
            itemView.setOnClickListener {
                val quiz = quizzes[adapterPosition]
                onQuizClick(quiz)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuizViewHolder =
        QuizViewHolder(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.quiz_item, parent, false)
        )

    override fun onBindViewHolder(holder: QuizViewHolder, position: Int) {
        val q = quizzes[position]
        holder.title.text      = q.title
        holder.difficulty.text = "Difficulty: ${q.difficulty}"
        holder.duration.text   = "Duration: ${q.durationMin} min"
        holder.dueDate.text    = "Due: ${q.dueDate}"
        holder.attempts.text   = "Attempts: ${q.attempts}"
    }
    override fun getItemCount() = quizzes.size
}
