package com.example.GlowHabbit

import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // If MainActivity uses a splash theme in the manifest, switch to the app theme now.
        // setTheme(R.style.Theme_LifeRhythm)

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)  // this layout should contain views with ids: logo, brand

        val logo: ImageView? = findViewById(R.id.logo)
        val brand: TextView? = findViewById(R.id.brand)

        val fade = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        val scale = AnimationUtils.loadAnimation(this, R.anim.scale_up)

        // Start animations only if views exist
        logo?.startAnimation(scale)
        brand?.startAnimation(fade)

        // Single delayed navigation to Onboarding1Activity (no self-loop)
        lifecycleScope.launch {
            delay(1200)
            startActivity(Intent(this@SplashActivity, Onboarding1Activity::class.java))
            finish() // don’t come back here on Back
        }
    }
}
