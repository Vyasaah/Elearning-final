package com.example.elearning.ui.common

import android.app.DownloadManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.elearning.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class FileViewerActivity : AppCompatActivity() {

    private lateinit var btnDownload: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var containerPreview: LinearLayout

    private var fileUrl: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_file_viewer)

        btnDownload = findViewById(R.id.btnDownload)
        progressBar = findViewById(R.id.progressBar)
        containerPreview = findViewById(R.id.containerPreview)

        fileUrl = intent.getStringExtra("fileUrl") ?: ""

        if (fileUrl.isEmpty()) {
            Toast.makeText(
                this,
                "URL file kosong",
                Toast.LENGTH_LONG
            ).show()

            finish()
            return
        }

        btnDownload.setOnClickListener {
            downloadFile()
        }

        loadPreview()
    }

    private fun loadPreview() {
        progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val file = downloadFileToCache(fileUrl)

                progressBar.visibility = View.GONE

                val ext = file.extension.lowercase()

                when (ext) {
                    "jpg", "jpeg", "png", "webp" -> {
                        showImage(file)
                    }

                    "pdf" -> {
                        try {
                            showPdf(file)
                        } catch (e: Exception) {
                            Toast.makeText(
                                this@FileViewerActivity,
                                "File ini bukan PDF valid. Coba download file.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }

                    else -> {
                        Toast.makeText(
                            this@FileViewerActivity,
                            "Preview tidak tersedia. Silakan download file.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

            } catch (e: Exception) {
                progressBar.visibility = View.GONE

                Toast.makeText(
                    this@FileViewerActivity,
                    "Unable to load document: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private suspend fun downloadFileToCache(urlString: String): File =
        withContext(Dispatchers.IO) {

            val url = URL(urlString)

            val connection =
                url.openConnection() as HttpURLConnection

            connection.requestMethod = "GET"

            connection.setRequestProperty(
                "ngrok-skip-browser-warning",
                "true"
            )

            connection.connect()

            if (connection.responseCode !in 200..299) {
                throw Exception("HTTP ${connection.responseCode}")
            }

            val fileName =
                Uri.parse(urlString).lastPathSegment ?: "file"

            val extension =
                if (fileName.contains(".")) {
                    fileName.substringAfterLast(".")
                } else {
                    "dat"
                }

            val cacheFile =
                File.createTempFile(
                    "preview_",
                    ".$extension",
                    cacheDir
                )

            connection.inputStream.use { input ->
                cacheFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            cacheFile
        }

    private fun showPdf(file: File) {
        containerPreview.removeAllViews()

        val fileDescriptor =
            ParcelFileDescriptor.open(
                file,
                ParcelFileDescriptor.MODE_READ_ONLY
            )

        val pdfRenderer =
            PdfRenderer(fileDescriptor)

        for (i in 0 until pdfRenderer.pageCount) {
            val page =
                pdfRenderer.openPage(i)

            val bitmap =
                Bitmap.createBitmap(
                    page.width * 2,
                    page.height * 2,
                    Bitmap.Config.ARGB_8888
                )

            page.render(
                bitmap,
                null,
                null,
                PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
            )

            val imageView = ImageView(this)

            imageView.setImageBitmap(bitmap)
            imageView.adjustViewBounds = true

            imageView.layoutParams =
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )

            containerPreview.addView(imageView)

            page.close()
        }

        pdfRenderer.close()
        fileDescriptor.close()
    }

    private fun showImage(file: File) {
        containerPreview.removeAllViews()

        val bitmap =
            BitmapFactory.decodeFile(file.absolutePath)

        if (bitmap == null) {
            Toast.makeText(
                this,
                "Gambar tidak bisa dibuka",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        val imageView = ImageView(this)

        imageView.setImageBitmap(bitmap)
        imageView.adjustViewBounds = true

        imageView.layoutParams =
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

        containerPreview.addView(imageView)
    }

    private fun downloadFile() {
        try {
            val uri = Uri.parse(fileUrl)

            var fileName =
                uri.lastPathSegment ?: "downloaded_file"

            // Bersihkan nama file
            fileName = fileName.substringAfterLast("/")

            // Kalau tidak ada ekstensi, kasih default
            if (!fileName.contains(".")) {
                fileName += ".pdf"
            }

            val extension =
                fileName.substringAfterLast(".").lowercase()

            val mimeType =
                when (extension) {
                    "pdf" -> "application/pdf"
                    "jpg", "jpeg" -> "image/jpeg"
                    "png" -> "image/png"
                    "webp" -> "image/webp"
                    else -> "*/*"
                }

            val request =
                DownloadManager.Request(uri)

            request.setTitle(fileName)
            request.setDescription("Mengunduh file tugas")
            request.setMimeType(mimeType)

            request.addRequestHeader(
                "ngrok-skip-browser-warning",
                "true"
            )

            request.setAllowedOverMetered(true)
            request.setAllowedOverRoaming(true)

            request.setNotificationVisibility(
                DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
            )

            request.setDestinationInExternalPublicDir(
                Environment.DIRECTORY_DOWNLOADS,
                fileName
            )

            val manager =
                getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

            manager.enqueue(request)

            Toast.makeText(
                this,
                "Download dimulai. Cek folder Download.",
                Toast.LENGTH_LONG
            ).show()

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Download gagal: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}