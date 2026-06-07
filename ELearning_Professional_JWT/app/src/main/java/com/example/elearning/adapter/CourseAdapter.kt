package com.example.elearning.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView

import androidx.recyclerview.widget.RecyclerView

import com.example.elearning.R
import com.example.elearning.model.CourseModel
import com.example.elearning.ui.guru.DetailClassTeacherActivity
import com.example.elearning.ui.siswa.DetailStudentClassActivity

/**
 * CourseAdapter — menampilkan daftar kelas.
 *
 * @param courseList  daftar kelas
 * @param isTeacher   true → tap buka DetailClassTeacherActivity
 *                    false → tap buka DetailStudentClassActivity
 */
class CourseAdapter(
    private val courseList: List<CourseModel>,
    private val isTeacher: Boolean = false
) : RecyclerView.Adapter<CourseAdapter.CourseViewHolder>() {

    class CourseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvCourseName: TextView = itemView.findViewById(R.id.tvCourseName)
        val tvCourseDesc: TextView = itemView.findViewById(R.id.tvCourseDesc)
        val btnOpen: Button        = itemView.findViewById(R.id.btnOpen)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CourseViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_course, parent, false)
        return CourseViewHolder(view)
    }

    override fun onBindViewHolder(holder: CourseViewHolder, position: Int) {
        val course = courseList[position]

        holder.tvCourseName.text = course.name
        holder.tvCourseDesc.text = course.description

        holder.btnOpen.setOnClickListener {
            val ctx = holder.itemView.context

            // Arahkan ke detail yang sesuai role
            val dest = if (isTeacher) {
                DetailClassTeacherActivity::class.java
            } else {
                DetailStudentClassActivity::class.java
            }

            val intent = Intent(ctx, dest)
            intent.putExtra("courseId", course.id)
            intent.putExtra("courseName", course.name)
            intent.putExtra("classCode", course.class_code)
            ctx.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = courseList.size
}
