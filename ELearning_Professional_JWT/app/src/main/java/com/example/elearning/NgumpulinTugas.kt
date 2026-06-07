package com.example.elearning

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class NgumpulinTugas : AppCompatActivity() {

    private val PICK_FILE_REQUEST = 101 // Kode request unik
    private var isFileSelected = false

    // View Variables
    private lateinit var tvFileName: TextView
    private lateinit var layoutSuccess: LinearLayout
    private lateinit var btnMainAction: Button
    private lateinit var cardPickFile: CardView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ngumpulin_tugas)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. Inisialisasi View
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val tvTaskTitle = findViewById<TextView>(R.id.tvTaskTitle)

        tvFileName = findViewById(R.id.tvFileName)
        layoutSuccess = findViewById(R.id.layoutSuccess)
        btnMainAction = findViewById(R.id.btnMainAction)
        cardPickFile = findViewById(R.id.cardPickFile)

        // Ambil Judul Tugas dari Halaman Sebelumnya
        val taskTitle = intent.getStringExtra("TASK_TITLE")
        tvTaskTitle.text = taskTitle ?: "Homework Submission"

        // 2. Tombol Back
        btnBack.setOnClickListener { finish() }

        // 3. Logic Pilih File
        cardPickFile.setOnClickListener {
            // Membuka File Manager
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "*/*"
            startActivityForResult(Intent.createChooser(intent, "Select File"), PICK_FILE_REQUEST)
        }

        // 4. Logic Tombol Submit / Finish
        btnMainAction.setOnClickListener {
            if (!isFileSelected) {
                // Jika belum pilih file
                Toast.makeText(this, "Please select a file first!", Toast.LENGTH_SHORT).show()
            } else if (btnMainAction.text == "Submit Now") {
                // Jika file sudah ada dan tombol ditekan
                showSuccessState()
            } else {
                finish()
            }
        }
    }

    // Fungsi Menangani Hasil Pemilihan File
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_FILE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            val fileUri: Uri? = data.data

            // Ambil nama file sederhana dari path
            val path = fileUri?.path ?: "File Selected"
            val simpleName = path.substringAfterLast("/")

            tvFileName.text = simpleName
            tvFileName.setTextColor(resources.getColor(R.color.borcelle_text))

            isFileSelected = true
            Toast.makeText(this, "File Selected!", Toast.LENGTH_SHORT).show()
        }
    }

    // Fungsi Mengubah Tampilan jadi Sukses
    private fun showSuccessState() {
        // Sembunyikan tombol pilih file
        cardPickFile.visibility = View.GONE

        // Munculkan kotak sukses
        layoutSuccess.visibility = View.VISIBLE

        // Ubah fungsi tombol utama
        btnMainAction.text = "Back to Dashboard"
        btnMainAction.setBackgroundColor(resources.getColor(R.color.borcelle_grey)) // Opsional ubah warna
    }
}