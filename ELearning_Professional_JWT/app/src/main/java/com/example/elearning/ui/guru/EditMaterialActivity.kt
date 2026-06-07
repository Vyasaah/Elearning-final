package com.example.elearning.ui.guru

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope

import com.example.elearning.R
import com.example.elearning.api.RetrofitClient
import com.example.elearning.model.EditMaterialRequest

import kotlinx.coroutines.launch

class EditMaterialActivity : AppCompatActivity() {

    private var materialId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_edit_material)

        materialId =
            intent.getIntExtra(
                "materialId",
                0
            )

        val etTitle =
            findViewById<EditText>(R.id.etTitle)

        val etDescription =
            findViewById<EditText>(R.id.etDescription)

        val btnUpdate =
            findViewById<Button>(R.id.btnSave)

        etTitle.setText(
            intent.getStringExtra("title")
        )

        etDescription.setText(
            intent.getStringExtra("description")
        )

        btnUpdate.setOnClickListener {

            val title =
                etTitle.text.toString()

            val description =
                etDescription.text.toString()

            lifecycleScope.launch {

                try {

                    val response =
                        RetrofitClient.api.editMaterial(

                            EditMaterialRequest(
                                materialId,
                                title,
                                description
                            )
                        )

                    Toast.makeText(
                        this@EditMaterialActivity,
                        response.message,
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()

                } catch (e: Exception) {

                    Toast.makeText(
                        this@EditMaterialActivity,
                        e.message,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}