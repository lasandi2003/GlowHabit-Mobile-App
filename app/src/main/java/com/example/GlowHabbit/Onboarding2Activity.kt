package com.example.GlowHabbit

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class Onboarding2Activity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding2)

        val nextBtn: Button = findViewById(R.id.button6)   // Next
        val skipBtn: Button = findViewById(R.id.button3)   // Skip

        nextBtn.setOnClickListener {
            startActivity(Intent(this, Onboarding3Activity::class.java))
            // Optional: slide animation
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
        }

        skipBtn.setOnClickListener {
            // Go to Sign Up and clear the back stack so user can’t go back to onboarding
            val intent = Intent(this, SignupActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            // Optional: fade animation
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }
}
