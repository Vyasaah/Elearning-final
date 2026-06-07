package com.example.elearning.ui.siswa

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

import com.example.elearning.R
import com.example.elearning.adapter.AssignmentAdapter
import com.example.elearning.adapter.MaterialAdapter
import com.example.elearning.api.RetrofitClient
import com.example.elearning.data.SessionManager

import com.example.elearning.util.ApiErrorHandler

import kotlinx.coroutines.launch

class DetailStudentClassActivity : AppCompatActivity() {

    private lateinit var tvClassName: TextView
    private lateinit var recyclerMaterial: RecyclerView
    private lateinit var recyclerAssignment: RecyclerView

    private var courseId: Int = 0
    private var courseName: String = ""
    private var studentId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_detail_student_class)

        courseId = intent.getIntExtra("courseId", 0)
        courseName = intent.getStringExtra("courseName") ?: ""
        studentId = SessionManager.getUserId(this)

        if (courseId == 0) {
            Toast.makeText(
                this,
                "Course ID tidak ditemukan",
                Toast.LENGTH_LONG
            ).show()

            finish()
            return
        }

        if (studentId == 0) {
            Toast.makeText(
                this,
                "Student ID tidak ditemukan. Login ulang sebagai murid.",
                Toast.LENGTH_LONG
            ).show()
        }

        tvClassName = findViewById(R.id.tvClassName)
        recyclerMaterial = findViewById(R.id.recyclerMaterial)
        recyclerAssignment = findViewById(R.id.recyclerAssignment)

        tvClassName.text = courseName

        recyclerMaterial.layoutManager =
            LinearLayoutManager(this)

        recyclerAssignment.layoutManager =
            LinearLayoutManager(this)

        loadMaterials()
        loadAssignmentsWithSubmissions()
    }

    override fun onResume() {
        super.onResume()

        if (courseId != 0) {
            loadMaterials()
            loadAssignmentsWithSubmissions()
        }
    }

    private fun loadMaterials() {
        lifecycleScope.launch {
            try {
                val materialList =
                    RetrofitClient.api.getCourseMaterials(courseId)

                recyclerMaterial.adapter =
                    MaterialAdapter(materialList)

            } catch (e: Exception) {
                Toast.makeText(
                    this@DetailStudentClassActivity,
                    "Gagal memuat materi: ${ApiErrorHandler.readableMessage(e)}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun loadAssignmentsWithSubmissions() {
        lifecycleScope.launch {
            try {
                val assignmentList =
                    RetrofitClient.api.getCourseAssignments(courseId)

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
                    this@DetailStudentClassActivity,
                    "Gagal memuat tugas: ${ApiErrorHandler.readableMessage(e)}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}