package com.example.elearning.model

import com.google.gson.annotations.SerializedName

data class UserModel(

    @SerializedName(value = "id", alternate = ["user_id", "uid", "student_id", "studentId", "siswa_id", "siswaId", "murid_id", "muridId", "teacher_id", "teacherId", "guru_id", "guruId"])
    val id: Int = 0,

    @SerializedName(value = "name", alternate = ["nama", "username", "full_name", "fullName", "nama_lengkap"])
    val name: String? = null,

    @SerializedName(value = "email", alternate = ["user_email", "userEmail"])
    val email: String? = null,

    @SerializedName(value = "role", alternate = ["level", "tipe_user", "tipeUser"])
    val role: String? = null,

    // Beberapa backend menaruh token di dalam object user, misal:
    // { "user": { "id": 1, "name": "...", "access_token": "..." } }
    @SerializedName(
        value = "access_token",
        alternate = ["accessToken", "jwt_token", "jwtToken", "auth_token", "authToken", "bearer_token", "bearerToken", "api_token", "apiToken"]
    )
    val accessToken: String? = null,

    @SerializedName(value = "token", alternate = ["jwt", "authorization", "Authorization"])
    val token: String? = null,

    @SerializedName(value = "token_type", alternate = ["tokenType", "type"])
    val tokenType: String? = null
)
