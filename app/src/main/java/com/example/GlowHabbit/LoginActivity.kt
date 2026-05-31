package com.example.GlowHabbit

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val loginBtn: Button = findViewById(R.id.btnLogin)     // -> Home
        val signUpBtn: Button = findViewById(R.id.btnSignUp)   // -> SignUp

        loginBtn.setOnClickListener {
            // TODO: validate + call API. On success:
            startActivity(Intent(this, MainActivity::class.java).apply {
                // Clear auth screens so back won’t return to Login
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        signUpBtn.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
        }
    }
}
