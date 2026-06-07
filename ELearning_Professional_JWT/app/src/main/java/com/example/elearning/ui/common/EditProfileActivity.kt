package com.example.elearning.ui.common

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast

import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

import com.example.elearning.R
import com.example.elearning.data.SessionManager
import com.google.android.material.button.MaterialButton


class EditProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_edit_profile)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etName  = findViewById<EditText>(R.id.etEditName)
        val etEmail = findViewById<EditText>(R.id.etEditEmail)
        val etPhone = findViewById<EditText>(R.id.etEditPhone)
        val tvRole  = findViewById<TextView>(R.id.tvRole)
        val btnSave = findViewById<MaterialButton>(R.id.btnSaveProfile)
        val btnBack = findViewById<ImageView>(R.id.btnBack)

        // Baca dari SessionManager.
        // Hindari menampilkan data placeholder seperti "User" atau "-".
        val sessionEmail = SessionManager.getEmail(this).trim()
        val sessionName = SessionManager.getName(this).trim()
        val cleanEmail = sessionEmail.takeIf { it.isNotBlank() && it != "-" } ?: ""
        val cleanName = sessionName.takeIf {
            it.isNotBlank() && it != "-" && !it.equals("user", ignoreCase = true)
        } ?: ""

        etName.setText(cleanName)
        etEmail.setText(cleanEmail)
        tvRole.text = SessionManager.getRole(this).ifBlank { "siswa" }

        btnBack.setOnClickListener { finish() }

        btnSave.setOnClickListener {
            val newName = etName.text.toString().trim()
            if (newName.isEmpty()) {
                Toast.makeText(this, "Nama tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Update nama di SessionManager (lokal)
            SessionManager.saveSession(
                context = this,
                userId  = SessionManager.getUserId(this),
                name    = newName,
                email   = cleanEmail,
                role    = SessionManager.getRole(this),
                token   = SessionManager.getToken(this),
                tokenType = SessionManager.getTokenType(this)
            )

            Toast.makeText(this, "Profil berhasil diupdate!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
