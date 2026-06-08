package com.example.elearning.ui.common

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import com.example.elearning.R
import com.example.elearning.auth.LoginActivity
import com.example.elearning.auth.RegisterActivity

class SplashAct : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_splash)

        val bottomSheet = findViewById<View>(R.id.bottomSheet)
        val progress = findViewById<ProgressBar>(R.id.progress)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        bottomSheet.visibility = View.GONE
        progress.visibility = View.VISIBLE

        Handler(Looper.getMainLooper()).postDelayed({
            progress.visibility = View.GONE
            bottomSheet.alpha = 0f
            bottomSheet.visibility = View.VISIBLE
            bottomSheet.animate()
                .alpha(1f)
                .setDuration(350)
                .start()
        }, 1200)

        btnRegister.setOnClickListener {
            startActivity(
                Intent(this, RegisterActivity::class.java)
            )
            finish()
        }

        btnLogin.setOnClickListener {
            startActivity(
                Intent(this, LoginActivity::class.java)
            )
            finish()
        }
    }
}
