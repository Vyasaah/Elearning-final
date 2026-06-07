package com.example.elearning

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class Halaman_Assignment : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_halaman_assignment)

        // Atur Padding System Bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. Inisialisasi View
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnToSubmit = findViewById<Button>(R.id.btnToSubmit)
        val tvTitle = findViewById<TextView>(R.id.tvTitle)

        // Ambil nama course
        val courseName = intent.getStringExtra("COURSE_NAME")

        // 2. Tombol Back
        btnBack.setOnClickListener {
            finish()
        }

        // 3. Tombol Turn In
        btnToSubmit.setOnClickListener {
            val intent = Intent(this, NgumpulinTugas::class.java)
            intent.putExtra("TASK_TITLE", "Laporan Harian")
            startActivity(intent)
        }
    }
}