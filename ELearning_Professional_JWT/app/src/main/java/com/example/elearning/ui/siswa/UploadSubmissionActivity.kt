package com.example.elearning.ui.siswa

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import android.widget.Button
import android.widget.TextView
import android.widget.Toast

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope

import com.example.elearning.R
import com.example.elearning.api.RetrofitClient
import com.example.elearning.data.SessionManager

import com.example.elearning.util.ApiErrorHandler

import kotlinx.coroutines.launch

import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody

import java.io.File

class UploadSubmissionActivity : AppCompatActivity() {

    private lateinit var btnPickFile: Button
    private lateinit var btnSubmit: Button
    private lateinit var tvFileName: TextView

    private var selectedFileUri: Uri? = null

    private var assignmentId: Int = 0
    private var studentId: Int = 0

    companion object {
        private const val PICK_FILE_REQUEST_CODE = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_upload_submission)

        btnPickFile = findViewById(R.id.btnPickFile)
        btnSubmit = findViewById(R.id.btnSubmit)
        tvFileName = findViewById(R.id.tvFileName)

        assignmentId = intent.getIntExtra("assignmentId", 0)

        // Ambil studentId dari intent dulu
        studentId = intent.getIntExtra("studentId", 0)

        // Kalau intent kosong, ambil dari session login
        if (studentId == 0) {
            studentId = SessionManager.getUserId(this)
        }

        if (assignmentId == 0) {
            Toast.makeText(
                this,
                "Assignment ID tidak ditemukan",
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

            finish()
            return
        }

        btnPickFile.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "*/*"
            intent.addCategory(Intent.CATEGORY_OPENABLE)

            startActivityForResult(
                intent,
                PICK_FILE_REQUEST_CODE
            )
        }

        btnSubmit.setOnClickListener {
            uploadSubmission()
        }
    }

    private fun uploadSubmission() {
        val uri = selectedFileUri

        if (uri == null) {
            Toast.makeText(
                this,
                "Pilih file dulu",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        btnSubmit.isEnabled = false
        btnSubmit.text = "Uploading..."

        lifecycleScope.launch {
            try {
                val inputStream =
                    contentResolver.openInputStream(uri)
                        ?: throw Exception("File tidak bisa dibaca")

                val originalFileName =
                    getFileNameFromUri(uri)

                val extension =
                    getExtensionFromUri(uri)

                val tempFile =
                    File.createTempFile(
                        "submission_",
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
                    RetrofitClient.api.submitAssignmentFile(
                        assignmentId.toString()
                            .toRequestBody("text/plain".toMediaTypeOrNull()),

                        studentId.toString()
                            .toRequestBody("text/plain".toMediaTypeOrNull()),

                        filePart
                    )

                Toast.makeText(
                    this@UploadSubmissionActivity,
                    response.message,
                    Toast.LENGTH_LONG
                ).show()

                setResult(RESULT_OK)
                finish()

            } catch (e: Exception) {
                btnSubmit.isEnabled = true
                btnSubmit.text = "Submit Assignment"

                Toast.makeText(
                    this@UploadSubmissionActivity,
                    "Gagal upload: ${ApiErrorHandler.readableMessage(e)}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun getFileNameFromUri(uri: Uri): String {
        var fileName = "submission_file"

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
            requestCode == PICK_FILE_REQUEST_CODE &&
            resultCode == RESULT_OK
        ) {
            selectedFileUri = data?.data

            val name =
                selectedFileUri?.let {
                    getFileNameFromUri(it)
                } ?: "-"

            tvFileName.text = "File: $name"

            Toast.makeText(
                this,
                "File dipilih",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}