package com.example.elearning.ui.siswa

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope

import com.example.elearning.R
import com.example.elearning.api.RetrofitClient
import com.example.elearning.data.SessionManager
import com.example.elearning.model.JoinCourseRequest

import com.example.elearning.util.ApiErrorHandler

import kotlinx.coroutines.launch

class JoinClassActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_join_class)

        val etCode = findViewById<EditText>(R.id.etCode)
        val btnJoin = findViewById<Button>(R.id.btnJoin)

        btnJoin.setOnClickListener {
            val code = etCode.text.toString().trim()

            if (code.isEmpty()) {
                Toast.makeText(this, "Kode kelas wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Ambil student_id dari session — tidak hardcode = 2
            val studentId = SessionManager.getUserId(this)

            if (studentId == 0) {
                Toast.makeText(
                    this,
                    "Student ID tidak ditemukan. Silakan logout lalu login ulang.",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            btnJoin.isEnabled = false

            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.api.joinCourse(
                        JoinCourseRequest(
                            class_code = code,
                            student_id = studentId
                        )
                    )

                    Toast.makeText(
                        this@JoinClassActivity,
                        response.message,
                        Toast.LENGTH_SHORT
                    ).show()

                    finish() // Kembali ke dashboard — onResume akan refresh daftar kelas

                } catch (e: Exception) {
                    Toast.makeText(
                        this@JoinClassActivity,
                        "Gagal bergabung: ${ApiErrorHandler.readableMessage(e)}",
                        Toast.LENGTH_LONG
                    ).show()
                } finally {
                    btnJoin.isEnabled = true
                }
            }
        }
    }
}
