package com.example.elearning.auth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope

import com.example.elearning.R
import com.example.elearning.api.RetrofitClient
import com.example.elearning.model.RegisterRequest
import com.example.elearning.util.ApiErrorHandler

import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var spinnerRole: Spinner
    private lateinit var btnRegister: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_register)

        // =========================
        // INIT VIEW
        // =========================

        etName =
            findViewById(R.id.etName)

        etEmail =
            findViewById(R.id.etEmail)

        etPassword =
            findViewById(R.id.etPassword)

        spinnerRole =
            findViewById(R.id.spRole)

        btnRegister =
            findViewById(R.id.btnRegister)

        val tvLogin =
            findViewById<TextView>(
                R.id.tvLogin
            )

        val btnBack =
            findViewById<ImageView>(
                R.id.btnBack
            )

        // =========================
        // SPINNER ROLE
        // =========================

        val roles =
            listOf(
                "guru",
                "murid"
            )

        spinnerRole.adapter =
            ArrayAdapter(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                roles
            )

        // =========================
        // BACK BUTTON
        // =========================

        btnBack.setOnClickListener {

            finish()
        }

        // =========================
        // MOVE LOGIN
        // =========================

        tvLogin.setOnClickListener {

            finish()
        }

        // =========================
        // REGISTER BUTTON
        // =========================

        btnRegister.setOnClickListener {

            register()
        }
    }

    private fun register() {

        val name =
            etName.text.toString().trim()

        val email =
            etEmail.text.toString().trim()

        val password =
            etPassword.text.toString()

        val role =
            spinnerRole.selectedItem.toString()

        // VALIDATION

        if (
            name.isEmpty() ||
            email.isEmpty() ||
            password.isEmpty()
        ) {

            Toast.makeText(
                this,
                "Semua field wajib diisi",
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

        btnRegister.isEnabled = false

        lifecycleScope.launch {

            try {

                val response =
                    RetrofitClient.api.register(

                        RegisterRequest(
                            name,
                            email,
                            password,
                            role
                        )
                    )

                Toast.makeText(
                    this@RegisterActivity,
                    response.message,
                    Toast.LENGTH_LONG
                ).show()

                startActivity(
                    Intent(
                        this@RegisterActivity,
                        LoginActivity::class.java
                    )
                )

                finish()

            } catch (e: Exception) {

                Toast.makeText(
                    this@RegisterActivity,
                    "Register gagal: ${ApiErrorHandler.readableMessage(e)}",
                    Toast.LENGTH_LONG
                ).show()

            } finally {

                btnRegister.isEnabled = true
            }
        }
    }
}