package com.example.elearning.ui.guru

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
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

class CreateAssignmentActivity : AppCompatActivity() {

    private lateinit var etTitle: EditText
    private lateinit var etDescription: EditText
    private lateinit var etDeadline: EditText
    private lateinit var etScore: EditText

    private lateinit var btnPickFile: Button
    private lateinit var btnCreate: Button

    private var selectedFileUri: Uri? = null
    private var courseId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_create_assignment)

        etTitle = findViewById(R.id.etTitle)
        etDescription = findViewById(R.id.etDescription)
        etDeadline = findViewById(R.id.etDeadline)
        etScore = findViewById(R.id.etMaxScore)

        btnPickFile = findViewById(R.id.btnPickFile)
        btnCreate = findViewById(R.id.btnCreate)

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

        etDeadline.setOnClickListener {
            showDateTimePicker()
        }

        btnPickFile.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "*/*"
            startActivityForResult(intent, 100)
        }

        btnCreate.setOnClickListener {
            createAssignment()
        }
    }

    private fun createAssignment() {
        val title = etTitle.text.toString().trim()
        val description = etDescription.text.toString().trim()
        val deadline = etDeadline.text.toString().trim()
        val score = etScore.text.toString().trim()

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
                val uri = selectedFileUri!!

                val inputStream =
                    contentResolver.openInputStream(uri)
                        ?: throw Exception("File tidak bisa dibaca")

                val originalFileName =
                    getFileNameFromUri(uri)

                val extension =
                    getExtensionFromUri(uri)

                val tempFile =
                    File.createTempFile(
                        "assignment_",
                        ".$extension",
                        cacheDir
                    )

                tempFile.outputStream().use { output ->
                    inputStream.copyTo(output)
                }

                val mimeType =
                    contentResolver.getType(uri) ?: "*/*"

                val requestFile =
                    tempFile.asRequestBody(
                        mimeType.toMediaTypeOrNull()
                    )

                val filePart =
                    MultipartBody.Part.createFormData(
                        "file",
                        originalFileName,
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
                    this@CreateAssignmentActivity,
                    response.message,
                    Toast.LENGTH_LONG
                ).show()

                finish()

            } catch (e: Exception) {
                btnCreate.isEnabled = true
                btnCreate.text = "Assign Task"

                Toast.makeText(
                    this@CreateAssignmentActivity,
                    e.message.toString(),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun getFileNameFromUri(uri: Uri): String {
        var fileName = "assignment_file"

        val cursor = contentResolver.query(
            uri,
            null,
            null,
            null,
            null
        )

        cursor?.use {
            val nameIndex =
                it.getColumnIndex(OpenableColumns.DISPLAY_NAME)

            if (it.moveToFirst() && nameIndex >= 0) {
                fileName = it.getString(nameIndex)
            }
        }

        return fileName
    }

    private fun getExtensionFromUri(uri: Uri): String {
        val mimeType =
            contentResolver.getType(uri)

        val extension =
            MimeTypeMap.getSingleton()
                .getExtensionFromMimeType(mimeType)

        return extension ?: "dat"
    }

    private fun showDateTimePicker() {
        val calendar = Calendar.getInstance()

        DatePickerDialog(
            this,
            { _, year, month, day ->

                TimePickerDialog(
                    this,
                    { _, hour, minute ->

                        val result =
                            "$day/${month + 1}/$year $hour:$minute"

                        etDeadline.setText(result)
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
        super.onActivityResult(requestCode, resultCode, data)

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