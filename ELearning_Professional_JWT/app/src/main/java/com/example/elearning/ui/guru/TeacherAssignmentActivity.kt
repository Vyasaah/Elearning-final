package com.example.elearning.ui.guru

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.elearning.R
import com.example.elearning.api.RetrofitClient
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.util.Calendar

class TeacherAssignmentActivity : AppCompatActivity() {

    private var courseId: Int = 0
    private var selectedFileUri: Uri? = null

    private lateinit var etTitle: EditText
    private lateinit var etDescription: EditText
    private lateinit var etMaxScore: EditText
    private lateinit var etDeadline: EditText

    private lateinit var btnPickFile: Button
    private lateinit var btnCreate: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_teacher_assignment)

        courseId = intent.getIntExtra("courseId", 0)

        if (courseId == 0) {
            Toast.makeText(
                this,
                "Course ID tidak ditemukan",
                Toast.LENGTH_LONG
            ).show()

            finish()
            return
        }

        etTitle = findViewById(R.id.etTitle)
        etDescription = findViewById(R.id.etDescription)
        etMaxScore = findViewById(R.id.etMaxScore)
        etDeadline = findViewById(R.id.etDeadline)

        btnPickFile = findViewById(R.id.btnPickFile)
        btnCreate = findViewById(R.id.btnCreate)

        btnPickFile.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "*/*"
            startActivityForResult(intent, 100)
        }

        etDeadline.setOnClickListener {
            showDateTimePicker()
        }

        btnCreate.setOnClickListener {
            createAssignment()
        }
    }

    private fun createAssignment() {
        val title = etTitle.text.toString().trim()
        val description = etDescription.text.toString().trim()
        val deadline = etDeadline.text.toString().trim()
        val score = etMaxScore.text.toString().trim()

        if (
            title.isEmpty() ||
            description.isEmpty() ||
            deadline.isEmpty() ||
            score.isEmpty()
        ) {
            Toast.makeText(
                this,
                "Isi semua field",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        if (selectedFileUri == null) {
            Toast.makeText(
                this,
                "Pilih file tugas",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        btnCreate.isEnabled = false
        btnCreate.text = "Uploading..."

        lifecycleScope.launch {
            try {
                val inputStream =
                    contentResolver.openInputStream(selectedFileUri!!)

                val file =
                    File.createTempFile(
                        "assignment_",
                        ".pdf",
                        cacheDir
                    )

                file.outputStream().use { output ->
                    inputStream?.copyTo(output)
                }

                val requestFile =
                    file.asRequestBody(
                        "*/*".toMediaTypeOrNull()
                    )

                val filePart =
                    MultipartBody.Part.createFormData(
                        "file",
                        file.name,
                        requestFile
                    )

                val response =
                    RetrofitClient.api.createAssignment(

                        courseId.toString()
                            .toRequestBody("text/plain".toMediaTypeOrNull()),

                        title.toRequestBody("text/plain".toMediaTypeOrNull()),

                        description.toRequestBody("text/plain".toMediaTypeOrNull()),

                        score.toRequestBody("text/plain".toMediaTypeOrNull()),

                        deadline.toRequestBody("text/plain".toMediaTypeOrNull()),

                        filePart
                    )

                Toast.makeText(
                    this@TeacherAssignmentActivity,
                    response.message,
                    Toast.LENGTH_LONG
                ).show()

                finish()

            } catch (e: Exception) {
                btnCreate.isEnabled = true
                btnCreate.text = "Assign Task"

                Toast.makeText(
                    this@TeacherAssignmentActivity,
                    e.message.toString(),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun showDateTimePicker() {
        val calendar = Calendar.getInstance()

        DatePickerDialog(
            this,
            { _, year, month, day ->

                TimePickerDialog(
                    this,
                    { _, hour, minute ->

                        etDeadline.setText(
                            "$day/${month + 1}/$year $hour:$minute"
                        )
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                ).show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(
            requestCode,
            resultCode,
            data
        )

        if (
            requestCode == 100 &&
            resultCode == RESULT_OK
        ) {
            selectedFileUri = data?.data

            Toast.makeText(
                this,
                "File dipilih",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}