package com.example.elearning.model

data class CreateCourseRequest(
    val name: String,
    val description: String,
    val teacher_id: Int
)