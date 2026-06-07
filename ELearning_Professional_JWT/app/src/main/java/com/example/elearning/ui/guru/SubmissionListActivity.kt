package com.example.elearning.ui.guru

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

import com.example.elearning.R
import com.example.elearning.adapter.SubmissionAdapter
import com.example.elearning.api.RetrofitClient

import com.example.elearning.util.ApiErrorHandler

import kotlinx.coroutines.launch

class SubmissionListActivity : AppCompatActivity() {

    private lateinit var tvTitle: TextView
    private lateinit var recyclerSubmission: RecyclerView

    private var assignmentId: Int = 0
    private var assignmentTitle: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_submission_list)

        tvTitle = findViewById(R.id.tvTitle)
        recyclerSubmission = findViewById(R.id.recyclerSubmission)

        recyclerSubmission.layoutManager =
            LinearLayoutManager(this)

        assignmentId = intent.getIntExtra("assignmentId", 0)
        assignmentTitle = intent.getStringExtra("assignmentTitle") ?: ""

        tvTitle.text = "Submission: $assignmentTitle"

        if (assignmentId == 0) {
            Toast.makeText(
                this,
                "Assignment ID tidak ditemukan",
                Toast.LENGTH_LONG
            ).show()

            finish()
            return
        }

        loadSubmissions()
    }

    override fun onResume() {
        super.onResume()

        if (assignmentId != 0) {
            loadSubmissions()
        }
    }

    private fun loadSubmissions() {
        lifecycleScope.launch {
            try {
                val list =
                    RetrofitClient.api.getAssignmentSubmissions(assignmentId)

                if (list.isEmpty()) {
                    Toast.makeText(
                        this@SubmissionListActivity,
                        "Belum ada siswa yang submit tugas ini",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                recyclerSubmission.adapter =
                    SubmissionAdapter(list)

            } catch (e: Exception) {
                Toast.makeText(
                    this@SubmissionListActivity,
                    "Gagal memuat submission: ${ApiErrorHandler.readableMessage(e)}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}