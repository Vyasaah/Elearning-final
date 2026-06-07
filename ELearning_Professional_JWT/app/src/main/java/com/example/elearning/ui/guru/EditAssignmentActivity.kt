package com.example.elearning.ui.guru

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope

import com.example.elearning.R
import com.example.elearning.api.RetrofitClient
import com.example.elearning.model.EditAssignmentRequest

import com.example.elearning.util.ApiErrorHandler

import kotlinx.coroutines.launch

class EditAssignmentActivity : AppCompatActivity() {

    private var assignmentId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_assignment)

        // assignmentId dikirim dari AssignmentAdapter saat klik edit
        assignmentId = intent.getIntExtra("assignmentId", 0)

        val etTitle       = findViewById<EditText>(R.id.etTitle)
        val etDescription = findViewById<EditText>(R.id.etDescription)
        val etDeadline    = findViewById<EditText>(R.id.etDeadline)
        val etScore       = findViewById<EditText>(R.id.etScore)
        val btnUpdate     = findViewById<Button>(R.id.btnSave)

        // Pre-fill data jika dikirim lewat intent
        etTitle.setText(intent.getStringExtra("title") ?: "")
        etDescription.setText(intent.getStringExtra("description") ?: "")
        etDeadline.setText(intent.getStringExtra("deadline") ?: "")
        intent.getIntExtra("maxScore", 0).let {
            if (it > 0) etScore.setText(it.toString())
        }

        btnUpdate.setOnClickListener {
            val title       = etTitle.text.toString().trim()
            val description = etDescription.text.toString().trim()
            val deadline    = etDeadline.text.toString().trim()
            val scoreStr    = etScore.text.toString().trim()

            if (title.isEmpty() || description.isEmpty() || deadline.isEmpty() || scoreStr.isEmpty()) {
                Toast.makeText(this, "Semua field wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val score = scoreStr.toIntOrNull()
            if (score == null) {
                Toast.makeText(this, "Skor harus berupa angka", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnUpdate.isEnabled = false

            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.api.editAssignment(
                        EditAssignmentRequest(
                            assignment_id = assignmentId,
                            title         = title,
                            description   = description,
                            file_url      = "",
                            max_score     = score,
                            deadline      = deadline
                        )
                    )

                    Toast.makeText(
                        this@EditAssignmentActivity,
                        response.message,
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()

                } catch (e: Exception) {
                    Toast.makeText(
                        this@EditAssignmentActivity,
                        "Gagal mengupdate tugas: ${ApiErrorHandler.readableMessage(e)}",
                        Toast.LENGTH_LONG
                    ).show()
                } finally {
                    btnUpdate.isEnabled = true
                }
            }
        }
    }
}
