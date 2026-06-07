package com.example.elearning.model

data class SubmitAssignmentRequest(

    val assignment_id: Int,

    val student_id: Int,

    val file_url: String
)