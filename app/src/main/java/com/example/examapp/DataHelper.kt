package com.example.examapp

import android.content.Context
import android.content.SharedPreferences

class DataHelper(context: Context) {
    private val sharedPref: SharedPreferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    fun setStartTime(millis: Long) {
        sharedPref.edit().putLong(START_TIME, millis).apply()
    }

    fun getStartTime(): Long {
        return sharedPref.getLong(START_TIME, -1L)
    }

    fun setTimerCounting(isCounting: Boolean) {
        sharedPref.edit().putBoolean(COUNTING, isCounting).apply()
    }

    fun isTimerCounting(): Boolean {
        return sharedPref.getBoolean(COUNTING, false)
    }

    fun setQuizDuration(durationMillis: Long) {
        sharedPref.edit().putLong(QUIZ_DURATION, durationMillis).apply()
    }

    fun getQuizDuration(): Long {
        return sharedPref.getLong(QUIZ_DURATION, 0L)
    }

    companion object {
        private const val PREFERENCES = "prefs"
        private const val START_TIME = "start_time"
        private const val COUNTING = "counting"
        private const val QUIZ_DURATION = "quiz_duration"
    }
}
