package com.example.elearning.model

data class MaterialModel(
    val id: Int,
    val course_id: Int,
    val title: String,
    val description: String,
    val file_url: String?
)