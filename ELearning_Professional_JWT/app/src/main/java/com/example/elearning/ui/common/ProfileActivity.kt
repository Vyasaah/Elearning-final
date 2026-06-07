package com.example.elearning.ui.common

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView

import androidx.appcompat.app.AppCompatActivity

import com.example.elearning.R
import com.example.elearning.auth.LoginActivity
import com.example.elearning.data.SessionManager

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val tvName = findViewById<TextView>(R.id.tvName)
        val tvEmailHeader = findViewById<TextView>(R.id.tvEmailHeader)
        val tvEmail = findViewById<TextView>(R.id.tvEmail)
        val tvRole = findViewById<TextView>(R.id.tvRole)
        val tvRoleDetail = findViewById<TextView>(R.id.tvRoleDetail)
        val tvTokenStatus = findViewById<TextView>(R.id.tvTokenStatus)
        val btnEditProfile = findViewById<Button>(R.id.btnEditProfile)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        loadProfileData(
            tvName = tvName,
            tvEmailHeader = tvEmailHeader,
            tvEmail = tvEmail,
            tvRole = tvRole,
            tvRoleDetail = tvRoleDetail,
            tvTokenStatus = tvTokenStatus
        )

        btnEditProfile.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    EditProfileActivity::class.java
                )
            )
        }

        btnLogout.setOnClickListener {
            SessionManager.clearSession(this)

            val intent = Intent(
                this,
                LoginActivity::class.java
            )

            intent.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()

        findViewById<TextView?>(R.id.tvName)?.let { tvName ->
            loadProfileData(
                tvName = tvName,
                tvEmailHeader = findViewById(R.id.tvEmailHeader),
                tvEmail = findViewById(R.id.tvEmail),
                tvRole = findViewById(R.id.tvRole),
                tvRoleDetail = findViewById(R.id.tvRoleDetail),
                tvTokenStatus = findViewById(R.id.tvTokenStatus)
            )
        }
    }

    private fun loadProfileData(
        tvName: TextView,
        tvEmailHeader: TextView,
        tvEmail: TextView,
        tvRole: TextView,
        tvRoleDetail: TextView,
        tvTokenStatus: TextView
    ) {
        val rawName = SessionManager.getName(this).trim()
        val rawEmail = SessionManager.getEmail(this).trim()
        val rawRole = SessionManager.getRole(this).trim()
        val token = SessionManager.getToken(this)

        val validEmail = rawEmail.takeIf {
            it.isNotBlank() && it != "-" && it.contains("@")
        } ?: "Email belum tersedia"

        val nameFromEmail = if (validEmail.contains("@")) {
            validEmail.substringBefore("@").replaceFirstChar { char ->
                if (char.isLowerCase()) char.titlecase() else char.toString()
            }
        } else {
            "Nama belum tersedia"
        }

        val validName = rawName.takeIf {
            it.isNotBlank() && it != "-" && !it.equals("user", ignoreCase = true)
        } ?: nameFromEmail

        val role = rawRole.takeIf { it.isNotBlank() && it != "-" } ?: "siswa"

        val roleLabel = role.replaceFirstChar { char ->
            if (char.isLowerCase()) char.titlecase() else char.toString()
        }

        tvName.text = validName
        tvEmailHeader.text = validEmail
        tvEmail.text = validEmail
        tvRole.text = roleLabel.uppercase()
        tvRoleDetail.text = roleLabel
        tvTokenStatus.text = if (token.isNotBlank()) "JWT aktif" else "JWT belum aktif"
    }
}
