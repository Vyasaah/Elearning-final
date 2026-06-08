package com.example.elearning.ui.siswa

import android.content.Intent
import android.os.Bundle
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

import com.example.elearning.NotificationsActivity
import com.example.elearning.R
import com.example.elearning.adapter.AssignmentAdapter
import com.example.elearning.adapter.MaterialAdapter
import com.example.elearning.api.RetrofitClient
import com.example.elearning.data.SessionManager
import com.example.elearning.ui.common.ProfileActivity
import com.example.elearning.util.ApiErrorHandler
import com.google.android.material.bottomnavigation.BottomNavigationView

import kotlinx.coroutines.launch

class DetailStudentClassActivity : AppCompatActivity() {

    private lateinit var tvClassName: TextView
    private lateinit var recyclerMaterial: RecyclerView
    private lateinit var recyclerAssignment: RecyclerView
    private lateinit var scrollContent: ScrollView
    private lateinit var tvAssignmentSection: TextView
    private lateinit var bottomNavigation: BottomNavigationView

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
        scrollContent = findViewById(R.id.scrollContent)
        tvAssignmentSection = findViewById(R.id.tvAssignmentSection)
        bottomNavigation = findViewById(R.id.bottomNavigation)

        tvClassName.text = courseName

        recyclerMaterial.layoutManager =
            LinearLayoutManager(this)

        recyclerAssignment.layoutManager =
            LinearLayoutManager(this)

        setupBottomNavigation()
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

    private fun setupBottomNavigation() {
        bottomNavigation.selectedItemId = R.id.nav_home
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    val intent = Intent(this, DashboardStudentActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    startActivity(intent)
                    true
                }
                R.id.nav_assignment -> {
                    scrollContent.post {
                        scrollContent.smoothScrollTo(0, tvAssignmentSection.top)
                    }
                    true
                }
                R.id.nav_notification -> {
                    startActivity(Intent(this, NotificationsActivity::class.java))
                    false
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    false
                }
                else -> false
            }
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
