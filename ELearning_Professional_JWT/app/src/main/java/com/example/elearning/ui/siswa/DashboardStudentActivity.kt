package com.example.elearning.ui.siswa

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

import com.example.elearning.R
import com.example.elearning.adapter.CourseAdapter
import com.example.elearning.api.RetrofitClient
import com.example.elearning.data.SessionManager
import com.example.elearning.auth.LoginActivity
import com.example.elearning.ui.common.ProfileActivity
import com.example.elearning.NotificationsActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton

import com.example.elearning.util.ApiErrorHandler

import kotlinx.coroutines.launch

class DashboardStudentActivity : AppCompatActivity() {

    private lateinit var tvWelcome: TextView
    private lateinit var recyclerCourse: RecyclerView
    private lateinit var btnJoin: ExtendedFloatingActionButton
    private lateinit var bottomNavigation: BottomNavigationView

    private var studentId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_dashboard_student)

        tvWelcome = findViewById(R.id.tvWelcome)
        recyclerCourse = findViewById(R.id.recyclerCourse)
        btnJoin = findViewById(R.id.btnJoin)
        bottomNavigation = findViewById(R.id.bottomNavigation)

        studentId = SessionManager.getUserId(this)

        if (studentId == 0) {
            Toast.makeText(
                this,
                "Student ID tidak ditemukan. Silakan login ulang.",
                Toast.LENGTH_LONG
            ).show()
            SessionManager.clearSession(this)
            goToLogin()
            return
        }

        val studentName = SessionManager.getName(this).takeIf {
            it.isNotBlank() && it != "-" && !it.equals("user", ignoreCase = true)
        } ?: SessionManager.getEmail(this).substringBefore("@").takeIf { it.isNotBlank() }
        ?: "Siswa"

        tvWelcome.text = "Selamat datang, $studentName 👋"

        recyclerCourse.layoutManager = LinearLayoutManager(this)

        // Bottom Navigation Handler
        bottomNavigation.selectedItemId = R.id.nav_home
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_assignment -> {
                    startActivity(Intent(this, AssignmentStudentActivity::class.java))
                    false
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

        btnJoin.setOnClickListener {
            startActivity(Intent(this, JoinClassActivity::class.java))
        }

        loadStudentCourses()
    }

    override fun onResume() {
        super.onResume()
        if (!::bottomNavigation.isInitialized) return
        bottomNavigation.selectedItemId = R.id.nav_home
        if (studentId != 0) {
            loadStudentCourses()
        }
    }

    private fun goToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun loadStudentCourses() {
        lifecycleScope.launch {
            try {
                val list = RetrofitClient.api.getStudentCourses(studentId)
                recyclerCourse.adapter = CourseAdapter(
                    courseList = list,
                    isTeacher = false
                )
            } catch (e: Exception) {
                Toast.makeText(
                    this@DashboardStudentActivity,
                    "Gagal memuat kelas: ${ApiErrorHandler.readableMessage(e)}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}