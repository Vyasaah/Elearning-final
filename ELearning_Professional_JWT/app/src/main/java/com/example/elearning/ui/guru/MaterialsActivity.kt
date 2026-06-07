package com.example.elearning.ui.guru

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.elearning.R
import com.example.elearning.adapter.MaterialAdapter
import com.example.elearning.api.RetrofitClient
import com.example.elearning.util.ApiErrorHandler

import kotlinx.coroutines.launch

class MaterialsActivity : AppCompatActivity() {

    private lateinit var recyclerMaterial: RecyclerView
    private var courseId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_materials)

        courseId = intent.getIntExtra("courseId", 0)

        recyclerMaterial = findViewById(R.id.recyclerMaterial)
        recyclerMaterial.layoutManager = LinearLayoutManager(this)

        loadMaterials()
    }

    private fun loadMaterials() {
        lifecycleScope.launch {
            try {
                val list =
                    if (courseId != 0) {
                        RetrofitClient.api.getCourseMaterials(courseId)
                    } else {
                        RetrofitClient.api.getMaterials()
                    }

                recyclerMaterial.adapter =
                    MaterialAdapter(list)

            } catch (e: Exception) {
                Toast.makeText(
                    this@MaterialsActivity,
                    "Gagal memuat modul: ${ApiErrorHandler.readableMessage(e)}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}