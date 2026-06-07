package com.example.elearning

import android.os.Bundle
import android.widget.Toast

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

import com.example.elearning.adapter.MaterialAdapter
import com.example.elearning.api.RetrofitClient

import kotlinx.coroutines.launch

class MaterialsActivity :
    AppCompatActivity() {

    private lateinit var recyclerMaterial:
            RecyclerView

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(savedInstanceState)

        setContentView(
            R.layout.activity_materials
        )

        recyclerMaterial =
            findViewById(
                R.id.recyclerMaterial
            )

        recyclerMaterial.layoutManager =
            LinearLayoutManager(this)

        loadMaterials()
    }

    private fun loadMaterials() {

        lifecycleScope.launch {

            try {

                val materialList =
                    RetrofitClient.api
                        .getMaterials()

                recyclerMaterial.adapter =

                    MaterialAdapter(
                        materialList
                    )

            } catch (e: Exception) {

                Toast.makeText(

                    this@MaterialsActivity,

                    e.message.toString(),

                    Toast.LENGTH_LONG

                ).show()
            }
        }
    }
}