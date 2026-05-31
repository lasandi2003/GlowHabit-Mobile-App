package com.example.GlowHabbit

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class Onboarding1Activity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding1)

        val next = findViewById<Button>(R.id.button6)   // Next
        val skip = findViewById<Button>(R.id.button3)   // Skip

        next.setOnClickListener {
            // go to Onboarding 2
            startActivity(Intent(this, Onboarding2Activity::class.java))
            // optional: finish() to prevent back to screen 1
            // finish()
        }

        skip.setOnClickListener {
            // go straight to Home
            startActivity(Intent(this, SignupActivity::class.java))
            // optional: clear the onboarding back stack
            // finishAffinity()
        }
    }
}
