package com.example.elearning.model

data class CourseModel(

    val id: Int,

    val name: String,

    val description: String,

    val class_code: String,

    // teacher_id digunakan untuk memfilter kelas milik guru yang sedang login
    val teacher_id: Int = 0
)