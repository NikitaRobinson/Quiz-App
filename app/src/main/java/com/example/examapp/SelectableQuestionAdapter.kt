package com.example.examapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import androidx.recyclerview.widget.RecyclerView


class SelectableQuestionAdapter(
    private val questions: List<Question>,
    preselectedIds: Set<Int> = emptySet()
) : RecyclerView.Adapter<SelectableQuestionAdapter.QuestionViewHolder>() {

    /** keep checked questions */
    private val selectedQuestions = questions
        // pre‑tick the IDs
        .filter { it.id in preselectedIds }
        .toMutableSet()

    inner class QuestionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val checkBox: CheckBox = itemView.findViewById(R.id.questionCheckBox)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuestionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_selectable_questions, parent, false)
        return QuestionViewHolder(view)
    }

    override fun onBindViewHolder(holder: QuestionViewHolder, position: Int) {
        val question = questions[position]
        holder.checkBox.text = question.questionText
        holder.checkBox.isChecked = selectedQuestions.contains(question)

        // Handle checkbox toggle
        holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                selectedQuestions.add(question)
            } else {
                selectedQuestions.remove(question)
            }
        }
    }

    override fun getItemCount(): Int = questions.size

    fun getSelectedQuestions(): List<Question> = selectedQuestions.toList()
}
