package com.example.elearning.auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope

import com.example.elearning.R
import com.example.elearning.api.RetrofitClient
import com.example.elearning.data.SessionManager
import com.example.elearning.model.LoginRequest
import com.example.elearning.ui.guru.DashboardGuruActivity
import com.example.elearning.ui.siswa.DashboardStudentActivity
import com.example.elearning.util.ApiErrorHandler

import kotlinx.coroutines.launch
import retrofit2.HttpException

class LoginActivity : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvRegister: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Hapus session lama yang mungkin ikut restore setelah uninstall/install ulang.
        // Ini mencegah auto-login sendiri dari data versi lama yang belum punya JWT.
        SessionManager.clearLegacySessions(this)

        if (SessionManager.isLoggedIn(this)) {
            val savedUserId = SessionManager.getUserId(this)
            val savedRole = SessionManager.getRole(this)

            val savedToken = SessionManager.getToken(this)

            if (savedUserId != 0 && savedRole.isNotBlank() && savedToken.isNotBlank()) {
                navigateToDashboard(savedRole)
                finish()
                return
            } else {
                // Session lama / belum punya JWT.
                // Supaya tidak auto-login dengan status JWT belum aktif, paksa login ulang.
                SessionManager.clearSession(this)
            }
        }

        setContentView(R.layout.activity_login)

        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvRegister = findViewById(R.id.tvRegister)

        btnLogin.setOnClickListener {
            login()
        }

        tvRegister.setOnClickListener {
            startActivity(
                Intent(
                    this,
                    RegisterActivity::class.java
                )
            )
        }
    }

    private fun login() {

        val email =
            etEmail.text.toString().trim()

        val password =
            etPassword.text.toString()

        if (email.isEmpty() || password.isEmpty()) {

            Toast.makeText(
                this,
                "Email dan password wajib diisi",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.error = "Format email tidak valid"
            Toast.makeText(
                this,
                "Gunakan format email yang benar, contoh: nama@email.com",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (password.length < 6) {
            etPassword.error = "Password minimal 6 karakter"
            Toast.makeText(
                this,
                "Password minimal 6 karakter",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        btnLogin.isEnabled = false
        btnLogin.text = "Loading..."

        lifecycleScope.launch {

            try {

                val httpResponse =
                    RetrofitClient.api.login(
                        LoginRequest(
                            email = email,
                            password = password
                        )
                    )

                if (!httpResponse.isSuccessful) {
                    throw HttpException(httpResponse)
                }

                val response = httpResponse.body()
                    ?: throw IllegalStateException("Response login kosong dari server")

                Log.d("JWT_CHECK", "Login response parsed: $response")
                Log.d("JWT_CHECK", "Login response headers: ${httpResponse.headers()}")

                // Ambil data user dari response login.
                // Support response backend format baru (user object) dan format lama (field langsung di root).
                val user = response.resolvedUser(email)

                val role =
                    user.role.orEmpty().trim().lowercase()

                if (
                    role != "guru" &&
                    role != "murid" &&
                    role != "siswa"
                ) {

                    Toast.makeText(
                        this@LoginActivity,
                        "Role tidak dikenal: $role",
                        Toast.LENGTH_LONG
                    ).show()

                    btnLogin.isEnabled = true
                    btnLogin.text = "Login"

                    return@launch
                }

                // =========================
                // SAVE SESSION
                // =========================

                val jwtToken = firstNotBlank(
                    response.jwtToken(),
                    httpResponse.headers()["Authorization"],
                    httpResponse.headers()["authorization"],
                    httpResponse.headers()["access_token"],
                    httpResponse.headers()["access-token"],
                    httpResponse.headers()["X-Access-Token"],
                    httpResponse.headers()["X-Auth-Token"]
                ).removeBearerPrefix()

                Log.d("JWT_CHECK", "Login sukses. Token kosong? ${jwtToken.isBlank()}")

                SessionManager.saveSession(
                    context = this@LoginActivity,
                    userId = user.id,
                    name = user.name.orEmpty(),
                    email = user.email.orEmpty().ifBlank { email },
                    role = role,
                    token = jwtToken,
                    tokenType = response.resolvedTokenType()
                )

                val loginMessage = if (jwtToken.isBlank()) {
                    "Login berhasil, tetapi token JWT belum diterima dari backend"
                } else {
                    response.message
                }

                Toast.makeText(
                    this@LoginActivity,
                    loginMessage,
                    Toast.LENGTH_LONG
                ).show()

                navigateToDashboard(role)

                finish()

            } catch (e: Exception) {

                Toast.makeText(
                    this@LoginActivity,
                    "Login gagal: ${ApiErrorHandler.readableMessage(e)}",
                    Toast.LENGTH_LONG
                ).show()

                btnLogin.isEnabled = true
                btnLogin.text = "Login"
            }
        }
    }


    private fun firstNotBlank(vararg values: String?): String {
        return values.firstOrNull { !it.isNullOrBlank() }.orEmpty()
    }

    private fun String.removeBearerPrefix(): String {
        return this.trim()
            .removePrefix("Bearer ")
            .removePrefix("bearer ")
            .trim()
    }

    private fun navigateToDashboard(role: String) {

        val cleanRole =
            role.trim().lowercase()

        when (cleanRole) {

            "guru" -> {

                startActivity(
                    Intent(
                        this,
                        DashboardGuruActivity::class.java
                    )
                )
            }

            "murid", "siswa" -> {

                startActivity(
                    Intent(
                        this,
                        DashboardStudentActivity::class.java
                    )
                )
            }

            else -> {

                Toast.makeText(
                    this,
                    "Role tidak dikenal: $cleanRole",
                    Toast.LENGTH_LONG
                ).show()

                SessionManager.clearSession(this)
            }
        }
    }
}