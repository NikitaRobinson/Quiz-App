package com.example.examapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

    class LoginPage : AppCompatActivity() {
        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            setContentView(R.layout.login_page)

        // Access to database
        val db = UserDatabase(this)

        val accountName: EditText = findViewById(R.id.accountName)
        val accountPassword: EditText = findViewById(R.id.accountPassword)
        val loginBtn: Button = findViewById(R.id.loginBtn)
        val noAccountName: TextView = findViewById(R.id.noAccountName)
        val noPassword: TextView = findViewById(R.id.noPassword)
        val signUpRedirect = findViewById<TextView>(R.id.signUpRedirect)

        loginBtn.setOnClickListener {
            val accountNameText = accountName.text.toString().trim()
            val accountPasswordText = accountPassword.text.toString().trim()

            var isValid = true

            if (accountNameText.isEmpty()) {
                noAccountName.text = "Please input the account name."
                isValid = false
            } else {
                noAccountName.text = ""
            }

            if (accountPasswordText.isEmpty()) {
                noPassword.text = "Please input your password."
                isValid = false
            } else {
                noPassword.text = ""
            }

            if (isValid) {
                val userRole = db.getUserRole(accountNameText, accountPasswordText)
                when (userRole) {
                    "Admin" -> {
                        startActivity(Intent(this, AdminPage::class.java))
                    }
                    "Student" -> {
                        startActivity(Intent(this, StudentPage::class.java))
                    }
                    else -> {
                        Toast.makeText(this, "Invalid username or password.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        // Brings user to the SignUp Page
        signUpRedirect.setOnClickListener {
            val intent = Intent(this, SignUpPage::class.java)
            startActivity(intent)
        }

        }
}
