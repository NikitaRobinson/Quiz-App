package com.example.examapp

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.examapp.databinding.QuizStartBinding

class QuizSTART : AppCompatActivity() {

    private lateinit var binding: QuizStartBinding
    private lateinit var dataHelper: DataHelper
    private var timer: CountDownTimer? = null

    private lateinit var quiz: Quiz
    private lateinit var allQuestions: List<Question>
    private var currentQuestionIndex = 0
    private lateinit var questionBank: QuestionBankDatabase
    private val selectedAnswers = mutableMapOf<Int, Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = QuizStartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dataHelper = DataHelper(applicationContext)

        // Start or resume timer
        if (!dataHelper.isTimerCounting()) {
            val quizDuration = intent.getIntExtra("quiz_duration", 0) * 60 * 1000L
            dataHelper.setQuizDuration(quizDuration)
            val startTime = System.currentTimeMillis()
            dataHelper.setStartTime(startTime)
            dataHelper.setTimerCounting(true)
        }

        val totalDuration = dataHelper.getQuizDuration()
        val startTime = dataHelper.getStartTime()
        val elapsedTime = System.currentTimeMillis() - startTime
        val remainingTime = totalDuration - elapsedTime

        if (remainingTime > 0) {
            startTimer(remainingTime)
        } else {
            binding.timer.text = "Time's up!"
            dataHelper.setTimerCounting(false)

        }

        // Load questions
        quiz = intent.getSerializableExtra("quiz") as Quiz
        questionBank = QuestionBankDatabase(this)

        val questionIdList = quiz.getQuestionIds()
        val allDbQuestions = questionBank.getAllQuestionObjects()
        allQuestions = allDbQuestions.filter { questionIdList.contains(it.id) }

        if (allQuestions.isNotEmpty()) {
            showQuestion(allQuestions[currentQuestionIndex])
        }

        binding.nextBtn.setOnClickListener {
            // Saving answer
            val selectedOptionId = binding.optionsGroup.checkedRadioButtonId
            if (selectedOptionId != -1) {
                selectedAnswers[currentQuestionIndex] = selectedOptionId
            }

            if (currentQuestionIndex < allQuestions.size - 1) {
                currentQuestionIndex++
                showQuestion(allQuestions[currentQuestionIndex])
            } else {
                // Final question reached
                binding.nextBtn.isEnabled = false
                binding.submitBtn.visibility = View.VISIBLE
            }
        }

        binding.backBtn.setOnClickListener {
            // Saving answer
            if (currentQuestionIndex > 0) {
                currentQuestionIndex--
                showQuestion(allQuestions[currentQuestionIndex])
                binding.nextBtn.isEnabled = true
                binding.submitBtn.visibility = View.GONE
            }
        }

        binding.submitBtn.setOnClickListener {
            val selectedOptionId = binding.optionsGroup.checkedRadioButtonId
            if (selectedOptionId != -1) {
                selectedAnswers[currentQuestionIndex] = selectedOptionId
            }
            if (selectedAnswers.size < allQuestions.size) {
                binding.resultsText.visibility = View.VISIBLE
                binding.resultsText.text = "Questions left unanswered!"
                return@setOnClickListener
            }
            calculateAndSubmitScore()

            // Reset
            dataHelper.setTimerCounting(false)
            dataHelper.setStartTime(0L)
            dataHelper.setQuizDuration(0L)
        }
    }

    private fun startTimer(duration: Long) {
        timer = object : CountDownTimer(duration, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = (millisUntilFinished / 1000) / 60
                val seconds = (millisUntilFinished / 1000) % 60
                binding.timer.text = String.format("%02d:%02d", minutes, seconds)
            }

            override fun onFinish() {
                binding.timer.text = "Time's up!"
                dataHelper.setTimerCounting(false)
                calculateAndSubmitScore()
            }
        }.start()
    }

    private fun showQuestion(question: Question) {
        binding.questionText.text = question.questionText
        binding.option1.text = question.option1
        binding.option2.text = question.option2
        binding.option3.text = question.option3
        binding.option4.text = question.option4

        binding.optionsGroup.clearCheck()

        // Re-select answer if already chosen
        val selectedId = selectedAnswers[currentQuestionIndex]
        if (selectedId != null) {
            binding.optionsGroup.check(selectedId)
        }
    }


    private fun getRadioButtonIdForAnswer(correctAnswer: Int): Int {
        return when (correctAnswer) {
            1 -> binding.option1.id
            2 -> binding.option2.id
            3 -> binding.option3.id
            4 -> binding.option4.id
            else -> -1
        }
    }

    private fun calculateAndSubmitScore() {
        var correctCount = 0
        for ((index, question) in allQuestions.withIndex()) {
            val selectedId = selectedAnswers[index]
            val correctRadioButtonId = getRadioButtonIdForAnswer(question.correctAnswer)
            if (selectedId == correctRadioButtonId) {
                correctCount++
            }
        }

        val intent = Intent(this, QuizResult::class.java)
        intent.putExtra("score", correctCount)
        intent.putExtra("total", allQuestions.size)
        intent.putExtra("questions", ArrayList(allQuestions))
        intent.putExtra("selectedAnswers", HashMap(selectedAnswers))
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }
}
