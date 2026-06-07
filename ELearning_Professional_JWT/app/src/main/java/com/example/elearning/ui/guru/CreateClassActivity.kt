package com.example.elearning.ui.guru

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope

import com.example.elearning.R
import com.example.elearning.api.RetrofitClient
import com.example.elearning.data.SessionManager
import com.example.elearning.model.CreateCourseRequest

import com.example.elearning.util.ApiErrorHandler

import kotlinx.coroutines.launch

class CreateClassActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etDescription: EditText
    private lateinit var btnCreate: Button

    private var teacherId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_create_class)

        etName = findViewById(R.id.etName)
        etDescription = findViewById(R.id.etDescription)
        btnCreate = findViewById(R.id.btnCreate)

        // Ambil teacherId dari intent dulu
        teacherId = intent.getIntExtra("teacherId", 0)

        // Kalau intent kosong, ambil dari session login
        if (teacherId == 0) {
            teacherId = SessionManager.getUserId(this)
        }

        if (teacherId == 0) {
            Toast.makeText(
                this,
                "Teacher ID tidak ditemukan. Silakan login ulang.",
                Toast.LENGTH_LONG
            ).show()

            finish()
            return
        }

        btnCreate.setOnClickListener {
            createClass()
        }
    }

    private fun createClass() {
        val name = etName.text.toString().trim()
        val description = etDescription.text.toString().trim()

        if (name.isEmpty() || description.isEmpty()) {
            Toast.makeText(
                this,
                "Isi semua field",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        btnCreate.isEnabled = false

        lifecycleScope.launch {
            try {
                val response =
                    RetrofitClient.api.createCourse(
                        CreateCourseRequest(
                            name = name,
                            description = description,
                            teacher_id = teacherId
                        )
                    )

                Toast.makeText(
                    this@CreateClassActivity,
                    response.message,
                    Toast.LENGTH_LONG
                ).show()

                finish()

            } catch (e: Exception) {
                btnCreate.isEnabled = true

                Toast.makeText(
                    this@CreateClassActivity,
                    "Gagal membuat class: ${ApiErrorHandler.readableMessage(e)}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}