package com.example.elearning
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
class UploadMaterialActivity : AppCompatActivity() {

    private lateinit var tvFileName: TextView
    private lateinit var etTitle: EditText
    private var isFileSelected = false
    private val PICK_FILE_REQUEST = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_upload_material)

        // Inisialisasi View
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnPick = findViewById<MaterialButton>(R.id.btnPickFile)
        val btnUpload = findViewById<MaterialButton>(R.id.btnUpload)
        etTitle = findViewById(R.id.etTitle)
        tvFileName = findViewById(R.id.tvFileName)

        // 1. Tombol Back
        btnBack.setOnClickListener { finish() }

        // 2. Tombol Pilih File
        btnPick.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT)
            intent.type = "application/pdf" // Memfilter agar cuma bisa pilih PDF (bisa diganti */*)
            intent.addCategory(Intent.CATEGORY_OPENABLE)
            startActivityForResult(Intent.createChooser(intent, "Select PDF"), PICK_FILE_REQUEST)
        }

        // 3. Tombol Upload
        btnUpload.setOnClickListener {
            val title = etTitle.text.toString().trim()

            if (title.isEmpty()) {
                Toast.makeText(this, "Please enter material title!", Toast.LENGTH_SHORT).show()
            } else if (!isFileSelected) {
                Toast.makeText(this, "Please select a file first!", Toast.LENGTH_SHORT).show()
            } else {
                // Simulasi Upload Sukses
                Toast.makeText(this, "Material '$title' uploaded successfully!", Toast.LENGTH_LONG).show()
                finish() // Kembali ke Dashboard
            }
        }
    }

    // Menangani Hasil Pilihan File dari HP
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_FILE_REQUEST && resultCode == Activity.RESULT_OK && data != null) {
            val uri: Uri? = data.data
            // Ambil path atau nama file sederhana
            val path = uri?.path ?: "Selected File"
            val simpleName = path.substringAfterLast("/")

            tvFileName.text = "Selected: $simpleName"
            tvFileName.setTextColor(resources.getColor(R.color.borcelle_blue))
            isFileSelected = true
        }
    }
}