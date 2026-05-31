package com.example.GlowHabbit

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.CheckBox
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText

class SignupActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        // 🔹 Get references from XML
        val fullNameEt: TextInputEditText = findViewById(R.id.name)
        val emailEt: TextInputEditText = findViewById(R.id.email_signup)
        val passwordEt: TextInputEditText = findViewById(R.id.password_signup)
        val confirmPasswordEt: TextInputEditText = findViewById(R.id.confirm_signup)
        val termsCheck: CheckBox = findViewById(R.id.terms)

        val submitBtn: Button = findViewById(R.id.btnSignupSubmit)
        val goLoginBtn: Button = findViewById(R.id.btnGoLogin)

        // 🔹 SIGN UP button validation
        submitBtn.setOnClickListener {
            val fullName = fullNameEt.text.toString().trim()
            val email = emailEt.text.toString().trim()
            val password = passwordEt.text.toString().trim()
            val confirmPassword = confirmPasswordEt.text.toString().trim()
            val isTermsChecked = termsCheck.isChecked

            when {
                fullName.isEmpty() -> {
                    fullNameEt.error = "Full name is required"
                    fullNameEt.requestFocus()
                }

                email.isEmpty() -> {
                    emailEt.error = "Email is required"
                    emailEt.requestFocus()
                }

                !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                    emailEt.error = "Enter a valid email"
                    emailEt.requestFocus()
                }

                password.isEmpty() -> {
                    passwordEt.error = "Password is required"
                    passwordEt.requestFocus()
                }

                password.length < 6 -> {
                    passwordEt.error = "Password must be at least 6 characters"
                    passwordEt.requestFocus()
                }

                confirmPassword.isEmpty() -> {
                    confirmPasswordEt.error = "Confirm your password"
                    confirmPasswordEt.requestFocus()
                }

                password != confirmPassword -> {
                    confirmPasswordEt.error = "Passwords do not match"
                    confirmPasswordEt.requestFocus()
                }

                !isTermsChecked -> {
                    Toast.makeText(this, "Please agree to the Terms & Privacy", Toast.LENGTH_SHORT).show()
                }

                else -> {
                    // ✅ All validation passed
                    Toast.makeText(this, "Signup successful!", Toast.LENGTH_SHORT).show()

                    val intent = Intent(this, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                }
            }
        }

        // 🔹 LOGIN button navigation
        goLoginBtn.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
        }
    }
}
