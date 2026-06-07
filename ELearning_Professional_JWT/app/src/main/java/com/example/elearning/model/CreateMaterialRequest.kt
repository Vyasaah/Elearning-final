package com.example.elearning.model

data class CreateMaterialRequest(

    val course_id: Int,

    val title: String,

    val description: String,

    val file_url: String
)