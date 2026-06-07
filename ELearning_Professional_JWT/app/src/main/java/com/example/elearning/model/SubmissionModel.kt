package com.example.elearning.model

data class SubmissionModel(
    val id: Int,
    val assignment_id: Int,
    val student_id: Int,
    val student_name: String? = null,
    val file_url: String?,
    val score: Int,
    val status: String
)