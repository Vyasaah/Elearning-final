package com.example.elearning.model

data class CreateAssignmentRequest(

    val course_id: Int,

    val title: String,

    val description: String,

    val file_url: String,

    val max_score: Int,

    val deadline: String
)