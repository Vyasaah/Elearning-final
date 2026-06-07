package com.example.elearning.ui.guru

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.lifecycle.lifecycleScope

import com.example.elearning.R
import com.example.elearning.api.RetrofitClient
import com.example.elearning.model.AssignmentModel
import com.example.elearning.model.MaterialModel
import com.google.android.material.bottomnavigation.BottomNavigationView

import kotlinx.coroutines.launch

class DetailClassTeacherActivity : AppCompatActivity() {

    private lateinit var tvClassName: TextView
    private lateinit var tvClassCode: TextView

    private lateinit var btnAddMaterial: Button
    private lateinit var btnAddAssignment: Button

    private lateinit var layoutModul: LinearLayout
    private lateinit var layoutTugas: LinearLayout

    private lateinit var scrollContent: ScrollView

    private lateinit var tvModul: TextView
    private lateinit var tvTugas: TextView

    private lateinit var bottomNav: BottomNavigationView

    private var courseId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(
            R.layout.activity_detail_class_teacher
        )

        // =========================
        // INIT VIEW
        // =========================

        tvClassName =
            findViewById(R.id.tvClassName)

        tvClassCode =
            findViewById(R.id.tvClassCode)

        btnAddMaterial =
            findViewById(R.id.btnAddMaterial)

        btnAddAssignment =
            findViewById(R.id.btnAddAssignment)

        layoutModul =
            findViewById(R.id.layoutModul)

        layoutTugas =
            findViewById(R.id.layoutTugas)

        scrollContent =
            findViewById(R.id.scrollContent)

        tvModul =
            findViewById(R.id.tvModul)

        tvTugas =
            findViewById(R.id.tvTugas)

        bottomNav =
            findViewById(R.id.bottomNav)

        // =========================
        // GET DATA
        // =========================

        val className =
            intent.getStringExtra(
                "class_name"
            ) ?: "Kelas"

        val classCode =
            intent.getStringExtra(
                "class_code"
            ) ?: "-"

        courseId =
            intent.getIntExtra(
                "courseId",
                0
            )

        tvClassName.text =
            className

        tvClassCode.text =
            "Kode kelas: $classCode"

        // =========================
        // BUTTON TAMBAH MODUL
        // =========================

        btnAddMaterial.setOnClickListener {

            val intent =
                Intent(
                    this,
                    CreateMaterialActivity::class.java
                )

            intent.putExtra(
                "courseId",
                courseId
            )

            startActivity(intent)
        }

        // =========================
        // BUTTON TAMBAH TUGAS
        // =========================

        btnAddAssignment.setOnClickListener {

            val intent =
                Intent(
                    this,
                    CreateAssignmentActivity::class.java
                )

            intent.putExtra(
                "courseId",
                courseId
            )

            startActivity(intent)
        }

        // =========================
        // BOTTOM NAV
        // =========================

        bottomNav.setOnItemSelectedListener {

            when (it.itemId) {

                R.id.nav_modul -> {

                    scrollContent.smoothScrollTo(
                        0,
                        tvModul.top
                    )

                    true
                }

                R.id.nav_tugas -> {

                    scrollContent.smoothScrollTo(
                        0,
                        tvTugas.top
                    )

                    true
                }

                R.id.nav_siswa -> {

                    Toast.makeText(
                        this,
                        "Fitur siswa",
                        Toast.LENGTH_SHORT
                    ).show()

                    true
                }

                else -> false
            }
        }

        loadMaterials()
        loadAssignments()
    }

    // =========================
    // LOAD MATERIALS
    // =========================

    private fun loadMaterials() {

        lifecycleScope.launch {

            try {

                val materials =
                    RetrofitClient.api
                        .getCourseMaterials(courseId)

                layoutModul.removeAllViews()

                for (material in materials) {

                    addMaterialCard(material)
                }

            } catch (e: Exception) {

                Toast.makeText(
                    this@DetailClassTeacherActivity,
                    e.message,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // =========================
    // LOAD ASSIGNMENTS
    // =========================

    private fun loadAssignments() {

        lifecycleScope.launch {

            try {

                val assignments =
                    RetrofitClient.api
                        .getCourseAssignments(courseId)

                layoutTugas.removeAllViews()

                for (assignment in assignments) {

                    addAssignmentCard(assignment)
                }

            } catch (e: Exception) {

                Toast.makeText(
                    this@DetailClassTeacherActivity,
                    e.message,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // =========================
    // MATERIAL CARD
    // =========================

    private fun addMaterialCard(
        material: MaterialModel
    ) {

        val card = CardView(this)

        val params =
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

        params.setMargins(0,0,0,30)

        card.layoutParams = params

        card.radius = 35f

        card.cardElevation = 12f

        card.setCardBackgroundColor(
            Color.WHITE
        )

        // CONTAINER

        val container =
            LinearLayout(this)

        container.orientation =
            LinearLayout.VERTICAL

        container.setPadding(
            45,
            45,
            45,
            45
        )

        // TITLE

        val tvTitle =
            TextView(this)

        tvTitle.text =
            material.title

        tvTitle.textSize = 22f

        tvTitle.setTextColor(
            Color.parseColor("#212121")
        )

        // DESCRIPTION

        val tvDesc =
            TextView(this)

        tvDesc.text =
            material.description

        tvDesc.textSize = 15f

        tvDesc.setTextColor(
            Color.parseColor("#616161")
        )

        tvDesc.setPadding(
            0,
            15,
            0,
            0
        )

        // BUTTON LAYOUT

        val buttonLayout =
            LinearLayout(this)

        buttonLayout.orientation =
            LinearLayout.HORIZONTAL

        buttonLayout.gravity =
            Gravity.START

        buttonLayout.setPadding(
            0,
            35,
            0,
            0
        )

        // EDIT BUTTON

        val btnEdit =
            Button(this)

        btnEdit.text = "Edit"

        btnEdit.setTextColor(
            Color.WHITE
        )

        btnEdit.background =
            getDrawable(
                R.drawable.bg_button_blue
            )

        btnEdit.setOnClickListener {

            val intent =
                Intent(
                    this,
                    EditMaterialActivity::class.java
                )

            intent.putExtra(
                "materialId",
                material.id
            )

            intent.putExtra(
                "title",
                material.title
            )

            intent.putExtra(
                "description",
                material.description
            )

            startActivity(intent)
        }

        // DELETE BUTTON

        val btnDelete =
            Button(this)

        btnDelete.text = "Delete"

        btnDelete.setTextColor(
            Color.WHITE
        )

        btnDelete.background =
            getDrawable(
                R.drawable.bg_button_red
            )

        btnDelete.setOnClickListener {

            lifecycleScope.launch {

                try {

                    RetrofitClient.api.deleteMaterial(
                        material.id
                    )

                    Toast.makeText(
                        this@DetailClassTeacherActivity,
                        "Modul dihapus",
                        Toast.LENGTH_SHORT
                    ).show()

                    loadMaterials()

                } catch (e: Exception) {

                    Toast.makeText(
                        this@DetailClassTeacherActivity,
                        e.message,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        buttonLayout.addView(btnEdit)
        buttonLayout.addView(btnDelete)

        container.addView(tvTitle)
        container.addView(tvDesc)
        container.addView(buttonLayout)

        card.addView(container)

        layoutModul.addView(card)
    }

    // =========================
    // ASSIGNMENT CARD
    // =========================

    private fun addAssignmentCard(
        assignment: AssignmentModel
    ) {

        val card = CardView(this)

        val params =
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

        params.setMargins(0,0,0,30)

        card.layoutParams = params

        card.radius = 35f

        card.cardElevation = 12f

        card.setCardBackgroundColor(
            Color.WHITE
        )

        val container =
            LinearLayout(this)

        container.orientation =
            LinearLayout.VERTICAL

        container.setPadding(
            45,
            45,
            45,
            45
        )

        // TITLE

        val tvTitle =
            TextView(this)

        tvTitle.text =
            assignment.title

        tvTitle.textSize = 22f

        // DESC

        val tvDesc =
            TextView(this)

        tvDesc.text =
            assignment.description

        tvDesc.textSize = 15f

        tvDesc.setPadding(
            0,
            15,
            0,
            0
        )

        // DEADLINE

        val tvDeadline =
            TextView(this)

        tvDeadline.text =
            "Deadline: ${assignment.deadline}"

        tvDeadline.setTextColor(
            Color.RED
        )

        tvDeadline.setPadding(
            0,
            15,
            0,
            0
        )

        // SCORE

        val tvScore =
            TextView(this)

        tvScore.text =
            "${assignment.max_score} Point"

        tvScore.setTextColor(
            Color.parseColor("#5E35B1")
        )

        tvScore.setPadding(
            0,
            10,
            0,
            0
        )

        // BUTTON LAYOUT

        val buttonLayout =
            LinearLayout(this)

        buttonLayout.orientation =
            LinearLayout.HORIZONTAL

        buttonLayout.gravity =
            Gravity.START

        buttonLayout.setPadding(
            0,
            35,
            0,
            0
        )

        // EDIT BUTTON

        val btnEdit =
            Button(this)

        btnEdit.text = "Edit"

        btnEdit.setTextColor(
            Color.WHITE
        )

        btnEdit.background =
            getDrawable(
                R.drawable.bg_button_blue
            )

        btnEdit.setOnClickListener {

            val intent =
                Intent(
                    this,
                    EditAssignmentActivity::class.java
                )

            intent.putExtra(
                "assignmentId",
                assignment.id
            )

            intent.putExtra(
                "title",
                assignment.title
            )

            intent.putExtra(
                "description",
                assignment.description
            )

            intent.putExtra(
                "deadline",
                assignment.deadline
            )

            intent.putExtra(
                "maxScore",
                assignment.max_score
            )

            startActivity(intent)
        }

        // DELETE BUTTON

        val btnDelete =
            Button(this)

        btnDelete.text = "Delete"

        btnDelete.setTextColor(
            Color.WHITE
        )

        btnDelete.background =
            getDrawable(
                R.drawable.bg_button_red
            )

        btnDelete.setOnClickListener {

            lifecycleScope.launch {

                try {

                    RetrofitClient.api.deleteAssignment(
                        assignment.id
                    )

                    Toast.makeText(
                        this@DetailClassTeacherActivity,
                        "Tugas dihapus",
                        Toast.LENGTH_SHORT
                    ).show()

                    loadAssignments()

                } catch (e: Exception) {

                    Toast.makeText(
                        this@DetailClassTeacherActivity,
                        e.message,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        buttonLayout.addView(btnEdit)
        buttonLayout.addView(btnDelete)

        container.addView(tvTitle)
        container.addView(tvDesc)
        container.addView(tvDeadline)
        container.addView(tvScore)
        container.addView(buttonLayout)

        card.addView(container)

        layoutTugas.addView(card)
    }

    override fun onResume() {
        super.onResume()

        loadMaterials()
        loadAssignments()
    }
}