package com.example.elearning.ui.siswa

import android.os.Bundle
import android.widget.Toast

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

import com.example.elearning.R
import com.example.elearning.adapter.AssignmentAdapter
import com.example.elearning.api.RetrofitClient
import com.example.elearning.data.SessionManager

import com.example.elearning.util.ApiErrorHandler

import kotlinx.coroutines.launch

class AssignmentStudentActivity : AppCompatActivity() {

    private lateinit var recyclerAssignment: RecyclerView

    private var courseId: Int = 0
    private var studentId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_assignment_student)

        courseId = intent.getIntExtra("courseId", 0)
        studentId = SessionManager.getUserId(this)

        if (studentId == 0) {
            Toast.makeText(
                this,
                "Student ID tidak ditemukan. Login ulang sebagai murid.",
                Toast.LENGTH_LONG
            ).show()
        }

        recyclerAssignment = findViewById(R.id.recyclerAssignment)

        recyclerAssignment.layoutManager =
            LinearLayoutManager(this)

        loadAssignment()
    }

    override fun onResume() {
        super.onResume()
        loadAssignment()
    }

    private fun loadAssignment() {
        lifecycleScope.launch {
            try {
                val assignmentList =
                    if (courseId != 0) {
                        RetrofitClient.api.getCourseAssignments(courseId)
                    } else {
                        RetrofitClient.api.getAssignments()
                    }

                val submissionList =
                    if (studentId != 0) {
                        RetrofitClient.api.getStudentSubmissions(studentId)
                    } else {
                        emptyList()
                    }

                val submissionMap =
                    submissionList.associateBy {
                        it.assignment_id
                    }

                recyclerAssignment.adapter =
                    AssignmentAdapter(
                        assignmentList = assignmentList,
                        studentId = studentId,
                        isTeacher = false,
                        studentSubmissionMap = submissionMap
                    )

            } catch (e: Exception) {
                Toast.makeText(
                    this@AssignmentStudentActivity,
                    "Gagal memuat tugas: ${ApiErrorHandler.readableMessage(e)}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}