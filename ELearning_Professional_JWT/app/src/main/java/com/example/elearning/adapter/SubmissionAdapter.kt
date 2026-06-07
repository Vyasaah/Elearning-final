package com.example.elearning.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast

import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView

import com.example.elearning.R
import com.example.elearning.api.RetrofitClient
import com.example.elearning.model.GradeSubmissionRequest
import com.example.elearning.model.SubmissionModel
import com.example.elearning.ui.common.FileViewerActivity

import com.example.elearning.util.ApiErrorHandler

import kotlinx.coroutines.launch

class SubmissionAdapter(
    private val submissionList: List<SubmissionModel>
) : RecyclerView.Adapter<SubmissionAdapter.SubmissionViewHolder>() {

    class SubmissionViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val tvStudentId: TextView =
            itemView.findViewById(R.id.tvStudentId)

        val tvStatus: TextView =
            itemView.findViewById(R.id.tvStatus)

        val tvScore: TextView =
            itemView.findViewById(R.id.tvScore)

        val etScore: EditText =
            itemView.findViewById(R.id.etScore)

        val btnOpenFile: Button =
            itemView.findViewById(R.id.btnOpenFile)

        val btnSaveScore: Button =
            itemView.findViewById(R.id.btnSaveScore)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): SubmissionViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_submission,
                parent,
                false
            )

        return SubmissionViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: SubmissionViewHolder,
        position: Int
    ) {
        val submission = submissionList[position]
        val context = holder.itemView.context

        val studentName =
            if (!submission.student_name.isNullOrBlank()) {
                submission.student_name
            } else {
                "Siswa ID: ${submission.student_id}"
            }

        holder.tvStudentId.text =
            "Nama Siswa: $studentName"

        holder.tvStatus.text =
            "Status: ${submission.status}"

        holder.tvScore.text =
            "Nilai sekarang: ${submission.score}"

        if (submission.score > 0) {
            holder.etScore.setText(submission.score.toString())
        } else {
            holder.etScore.setText("")
        }

        holder.btnSaveScore.text =
            if (submission.status == "graded" || submission.score > 0) {
                "Edit Nilai"
            } else {
                "Simpan Nilai"
            }

        // =========================
        // LIHAT PEKERJAAN SISWA
        // =========================

        holder.btnOpenFile.setOnClickListener {
            val rawFileUrl = submission.file_url

            if (rawFileUrl.isNullOrEmpty()) {
                Toast.makeText(
                    context,
                    "File submission tidak tersedia",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val finalFileUrl = RetrofitClient.buildFileUrl(rawFileUrl)

            val intent = Intent(
                context,
                FileViewerActivity::class.java
            )

            intent.putExtra("fileUrl", finalFileUrl)

            context.startActivity(intent)
        }

        // =========================
        // SIMPAN / EDIT NILAI
        // =========================

        holder.btnSaveScore.setOnClickListener {

            val scoreText =
                holder.etScore.text.toString().trim()

            if (scoreText.isEmpty()) {
                Toast.makeText(
                    context,
                    "Masukkan nilai dulu",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val score =
                scoreText.toIntOrNull()

            if (score == null) {
                Toast.makeText(
                    context,
                    "Nilai harus angka",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            if (score < 0) {
                Toast.makeText(
                    context,
                    "Nilai tidak boleh negatif",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val lifecycleOwner =
                holder.itemView.findViewTreeLifecycleOwner()

            if (lifecycleOwner == null) {
                Toast.makeText(
                    context,
                    "Lifecycle tidak ditemukan",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            holder.btnSaveScore.isEnabled = false
            holder.btnSaveScore.text = "Menyimpan..."

            lifecycleOwner.lifecycleScope.launch {
                try {
                    val response =
                        RetrofitClient.api.gradeSubmission(
                            GradeSubmissionRequest(
                                submission_id = submission.id,
                                score = score
                            )
                        )

                    holder.tvScore.text =
                        "Nilai sekarang: $score"

                    holder.tvStatus.text =
                        "Status: graded"

                    holder.btnSaveScore.text =
                        "Edit Nilai"

                    Toast.makeText(
                        context,
                        response.message,
                        Toast.LENGTH_LONG
                    ).show()

                } catch (e: Exception) {
                    Toast.makeText(
                        context,
                        "Gagal menyimpan nilai: ${ApiErrorHandler.readableMessage(e)}",
                        Toast.LENGTH_LONG
                    ).show()

                    holder.btnSaveScore.text =
                        if (submission.status == "graded" || submission.score > 0) {
                            "Edit Nilai"
                        } else {
                            "Simpan Nilai"
                        }

                } finally {
                    holder.btnSaveScore.isEnabled = true
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return submissionList.size
    }
}