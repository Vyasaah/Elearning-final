package com.example.elearning.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast

import androidx.recyclerview.widget.RecyclerView

import com.example.elearning.R
import com.example.elearning.api.RetrofitClient
import com.example.elearning.data.SessionManager
import com.example.elearning.model.AssignmentModel
import com.example.elearning.model.SubmissionModel
import com.example.elearning.ui.common.FileViewerActivity
import com.example.elearning.ui.guru.EditAssignmentActivity
import com.example.elearning.ui.guru.SubmissionListActivity
import com.example.elearning.ui.siswa.UploadSubmissionActivity

class AssignmentAdapter(
    private val assignmentList: List<AssignmentModel>,
    private val studentId: Int = 0,
    private val isTeacher: Boolean = false,
    private val studentSubmissionMap: Map<Int, SubmissionModel> = emptyMap()
) : RecyclerView.Adapter<AssignmentAdapter.AssignmentViewHolder>() {

    class AssignmentViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val tvTitle: TextView =
            itemView.findViewById(R.id.tvTitle)

        val tvDescription: TextView =
            itemView.findViewById(R.id.tvDescription)

        val tvDeadline: TextView =
            itemView.findViewById(R.id.tvDeadline)

        val tvScore: TextView =
            itemView.findViewById(R.id.tvScore)

        val btnEdit: Button =
            itemView.findViewById(R.id.btnEdit)

        val btnSubmission: Button =
            itemView.findViewById(R.id.btnSubmission)

        val btnOpenFile: Button =
            itemView.findViewById(R.id.btnOpenFile)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): AssignmentViewHolder {

        val view =
            LayoutInflater.from(parent.context)
                .inflate(
                    R.layout.item_assignment,
                    parent,
                    false
                )

        return AssignmentViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: AssignmentViewHolder,
        position: Int
    ) {
        val assignment = assignmentList[position]
        val context = holder.itemView.context

        holder.tvTitle.text = assignment.title
        holder.tvDescription.text = assignment.description
        holder.tvDeadline.text = "Deadline: ${assignment.deadline}"

        // =========================
        // TAMPILAN NILAI
        // =========================

        if (isTeacher) {

            holder.tvScore.text =
                "${assignment.max_score} Point"

        } else {

            val submission =
                studentSubmissionMap[assignment.id]

            if (submission == null) {

                holder.tvScore.text =
                    "Belum submit"

            } else {

                val status =
                    submission.status.trim().lowercase()

                holder.tvScore.text =
                    if (status == "graded") {
                        "Nilai: ${submission.score} / ${assignment.max_score}"
                    } else {
                        "Belum dinilai"
                    }
            }
        }

        // =========================
        // MODE GURU / SISWA
        // =========================

        if (isTeacher) {
            holder.btnEdit.visibility = View.VISIBLE
            holder.btnSubmission.visibility = View.VISIBLE
            holder.btnSubmission.text = "Lihat Submit"
        } else {
            holder.btnEdit.visibility = View.GONE
            holder.btnSubmission.visibility = View.VISIBLE
            holder.btnSubmission.text = "Submission"
        }

        // =========================
        // EDIT TUGAS - GURU
        // =========================

        holder.btnEdit.setOnClickListener {
            val intent = Intent(
                context,
                EditAssignmentActivity::class.java
            )

            intent.putExtra("assignmentId", assignment.id)
            intent.putExtra("title", assignment.title)
            intent.putExtra("description", assignment.description)
            intent.putExtra("deadline", assignment.deadline)
            intent.putExtra("maxScore", assignment.max_score)

            context.startActivity(intent)
        }

        // =========================
        // SUBMISSION
        // GURU  -> LIHAT SUBMISSION SISWA
        // SISWA -> UPLOAD SUBMISSION
        // =========================

        holder.btnSubmission.setOnClickListener {

            if (isTeacher) {

                val intent = Intent(
                    context,
                    SubmissionListActivity::class.java
                )

                intent.putExtra("assignmentId", assignment.id)
                intent.putExtra("assignmentTitle", assignment.title)

                context.startActivity(intent)

            } else {

                var finalStudentId = studentId

                if (finalStudentId == 0) {
                    finalStudentId =
                        SessionManager.getUserId(context)
                }

                if (finalStudentId == 0) {
                    Toast.makeText(
                        context,
                        "Student ID tidak ditemukan. Login ulang sebagai murid.",
                        Toast.LENGTH_LONG
                    ).show()

                    return@setOnClickListener
                }

                val intent = Intent(
                    context,
                    UploadSubmissionActivity::class.java
                )

                intent.putExtra("assignmentId", assignment.id)
                intent.putExtra("studentId", finalStudentId)

                context.startActivity(intent)
            }
        }

        // =========================
        // LIHAT FILE TUGAS
        // =========================

        holder.btnOpenFile.setOnClickListener {
            val rawFileUrl = assignment.file_url

            if (rawFileUrl.isNullOrEmpty()) {
                Toast.makeText(
                    context,
                    "File tidak tersedia",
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
    }

    override fun getItemCount(): Int {
        return assignmentList.size
    }
}