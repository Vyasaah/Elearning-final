package com.example.elearning.ui.guru

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.lifecycle.lifecycleScope

import com.example.elearning.R
import com.example.elearning.api.RetrofitClient
import com.example.elearning.auth.LoginActivity
import com.example.elearning.data.SessionManager
import com.example.elearning.model.CourseModel
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.example.elearning.ui.common.ProfileActivity

import com.example.elearning.util.ApiErrorHandler

import kotlinx.coroutines.launch

class DashboardGuruActivity : AppCompatActivity() {

    private lateinit var layoutClass: LinearLayout
    private lateinit var fabCreate: ExtendedFloatingActionButton
    private lateinit var btnLogout: View
    private lateinit var tvTotalClass: TextView
    private lateinit var tvTotalStudent: TextView
    private lateinit var tvSubtitle: TextView
    private lateinit var bottomNavigationGuru: BottomNavigationView

    private var teacherId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard_guru)

        teacherId = SessionManager.getUserId(this)

        if (teacherId == 0) {
            Toast.makeText(
                this,
                "Teacher ID tidak ditemukan. Silakan login ulang.",
                Toast.LENGTH_LONG
            ).show()
            SessionManager.clearSession(this)
            goToLogin()
            return
        }

        layoutClass = findViewById(R.id.layoutClass)
        fabCreate = findViewById(R.id.fabCreate)
        btnLogout = findViewById(R.id.btnBack)
        tvTotalClass = findViewById(R.id.tvTotalClass)
        tvTotalStudent = findViewById(R.id.tvTotalStudent)
        tvSubtitle = findViewById(R.id.tvSubtitle)
        bottomNavigationGuru = findViewById(R.id.bottomNavigationGuru)

        val teacherName = SessionManager.getName(this)
            .takeIf { it.isNotBlank() && !it.equals("user", ignoreCase = true) && it != "-" }
            ?: "Guru"

        tvSubtitle.text = "Kelola kelas dan tugas kamu, $teacherName 👨‍🏫"

        btnLogout.setOnClickListener {
            SessionManager.clearSession(this)
            goToLogin()
        }

        fabCreate.setOnClickListener {
            startActivity(Intent(this, CreateClassActivity::class.java))
        }

        setupBottomNavigation()

        loadClasses()
    }

    private fun setupBottomNavigation() {
        bottomNavigationGuru.selectedItemId = R.id.nav_home
        bottomNavigationGuru.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_assignment -> {
                    Toast.makeText(
                        this,
                        "Pilih kelas terlebih dahulu untuk mengelola tugas.",
                        Toast.LENGTH_SHORT
                    ).show()
                    false
                }
                R.id.nav_students -> {
                    Toast.makeText(
                        this,
                        "Pilih salah satu kelas untuk melihat daftar siswa.",
                        Toast.LENGTH_SHORT
                    ).show()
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

    private fun goToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun loadClasses() {
        lifecycleScope.launch {
            try {
                val classes = RetrofitClient.api.getTeacherCourses(teacherId)

                layoutClass.removeAllViews()
                tvTotalClass.text = classes.size.toString()
                tvTotalStudent.text = "–"

                if (classes.isEmpty()) {
                    addEmptyState()
                } else {
                    for (course in classes) {
                        addClassCard(course)
                    }
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@DashboardGuruActivity,
                    "Gagal memuat kelas: ${ApiErrorHandler.readableMessage(e)}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun addEmptyState() {
        val tvEmpty = TextView(this)
        tvEmpty.text = "Belum ada kelas. Tekan tombol + untuk membuat kelas baru."
        tvEmpty.textSize = 14f
        tvEmpty.setTextColor(android.graphics.Color.parseColor("#6B7280"))
        tvEmpty.setPadding(20, 32, 20, 32)
        layoutClass.addView(tvEmpty)
    }

    private fun addClassCard(course: CourseModel) {
        val card = CardView(this)

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, 0, 0, 24)

        card.layoutParams = params
        card.radius = 26f
        card.cardElevation = 6f
        card.setCardBackgroundColor(android.graphics.Color.WHITE)

        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        container.setPadding(36, 34, 36, 34)

        val tvTitle = TextView(this)
        tvTitle.text = course.name.ifBlank { "Kelas Tanpa Nama" }
        tvTitle.textSize = 20f
        tvTitle.setTextColor(android.graphics.Color.parseColor("#111827"))
        tvTitle.setTypeface(null, android.graphics.Typeface.BOLD)

        val tvDesc = TextView(this)
        tvDesc.text = course.description.ifBlank { "Belum ada deskripsi kelas." }
        tvDesc.textSize = 14f
        tvDesc.setTextColor(android.graphics.Color.parseColor("#6B7280"))
        tvDesc.setPadding(0, 10, 0, 0)

        val tvCode = TextView(this)
        tvCode.text = "Kode kelas: ${course.class_code.ifBlank { "-" }}"
        tvCode.textSize = 12f
        tvCode.setTextColor(android.graphics.Color.parseColor("#4F46E5"))
        tvCode.setPadding(0, 18, 0, 0)

        card.setOnClickListener {
            val intent = Intent(this, DetailClassTeacherActivity::class.java)
            intent.putExtra("courseId", course.id)
            intent.putExtra("class_name", course.name)
            intent.putExtra("courseName", course.name)
            intent.putExtra("class_code", course.class_code)
            intent.putExtra("classCode", course.class_code)
            startActivity(intent)
        }

        container.addView(tvTitle)
        container.addView(tvDesc)
        container.addView(tvCode)
        card.addView(container)
        layoutClass.addView(card)
    }

    override fun onResume() {
        super.onResume()
        if (::bottomNavigationGuru.isInitialized) {
            bottomNavigationGuru.selectedItemId = R.id.nav_home
        }
        if (::layoutClass.isInitialized && teacherId != 0) {
            loadClasses()
        }
    }
}
