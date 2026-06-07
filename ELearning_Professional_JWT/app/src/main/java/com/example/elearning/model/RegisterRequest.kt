package com.example.elearning.model

data class RegisterRequest(

    val name: String,

    val email: String,

    val password: String,

    val role: String,

    val profile_image: String = ""

)