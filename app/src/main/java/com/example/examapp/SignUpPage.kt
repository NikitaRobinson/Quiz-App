package com.example.examapp

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class SignUpPage : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.signup_page)
        val accountName: EditText = findViewById(R.id.accountName)
        val accountPassword: EditText = findViewById(R.id.accountPassword)
        val accountPasswordCheck: EditText = findViewById(R.id.accountPasswordCheck)
        val accountType: RadioGroup = findViewById(R.id.accountType)
        val adminBtn: RadioButton = findViewById(R.id.adminBtn)
        val submitBtn: Button = findViewById(R.id.submitBtn)
        val noAccountName: TextView = findViewById(R.id.noAccountName)
        val noPassword: TextView = findViewById(R.id.noPassword)
        val noPasswordCheck: TextView = findViewById(R.id.noPasswordCheck)
        val noAccountType: TextView = findViewById(R.id.noAccountType)
        val loginRedirect: TextView = findViewById(R.id.loginRedirect)

        submitBtn.setOnClickListener {
            val db = UserDatabase(this)
            val accountNameText = accountName.text.toString().trim()
            val accountPasswordText = accountPassword.text.toString().trim()
            val accountPasswordCheckText = accountPasswordCheck.text.toString().trim()
            val selectedRadioButtonId = accountType.checkedRadioButtonId
            var isValid = true

            // Checking if account name isn't empty
            noAccountName.text = if (accountNameText.isEmpty()) {
                isValid = false
                "Please input the account name"
            } else {
                ""
            }

            // Checking that password field isn't empty
            noPassword.text = if (accountPasswordText.isEmpty()) {
                isValid = false
                "Please input your password."
            } else {
                ""
            }
            // Checking Password Check field isn't empty
            noPasswordCheck.text = if (accountPasswordCheckText.isEmpty()) {
                isValid = false
                "Please confirm your password."
            } else if (accountPasswordCheckText != accountPasswordText) {
                isValid = false
                "Passwords do not match."
            } else {
                ""
            }
            // Checking if an account type is selected
            noAccountType.text = if (selectedRadioButtonId == -1) {
                isValid = false
                "Please select an account type."
            } else {
                ""
            }

            // If all fields are valid, proceed
            if (isValid) {
                val isAdmin = adminBtn.isChecked
                val user = db.insertUser(accountNameText, accountPasswordText, isAdmin)
                Toast.makeText(this, "Sign-up successful!", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, LoginPage::class.java)
                startActivity(intent)
                finish()
            }
        }
        // Brings user to the SignUp Page
        loginRedirect.setOnClickListener {
            val intent = Intent(this, LoginPage::class.java)
            startActivity(intent)
        }

    }
}
