package com.example.elearning.ui.siswa

import android.os.Bundle
import android.widget.Toast

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

import com.example.elearning.R
import com.example.elearning.adapter.SubmissionAdapter
import com.example.elearning.api.RetrofitClient
import com.example.elearning.data.SessionManager

import com.example.elearning.util.ApiErrorHandler

import kotlinx.coroutines.launch

class StudentSubmissionActivity : AppCompatActivity() {

    private lateinit var recyclerSubmission: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_submission)

        recyclerSubmission = findViewById(R.id.recyclerSubmission)
        recyclerSubmission.layoutManager = LinearLayoutManager(this)

        loadSubmission()
    }

    private fun loadSubmission() {
        val studentId = SessionManager.getUserId(this)

        if (studentId == 0) {
            Toast.makeText(
                this,
                "Student ID tidak ditemukan. Silakan logout lalu login ulang.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        lifecycleScope.launch {
            try {
                val mySubmissions = RetrofitClient.api.getStudentSubmissions(studentId)

                recyclerSubmission.adapter = SubmissionAdapter(mySubmissions)

            } catch (e: Exception) {
                Toast.makeText(
                    this@StudentSubmissionActivity,
                    "Gagal memuat submission: ${ApiErrorHandler.readableMessage(e)}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
