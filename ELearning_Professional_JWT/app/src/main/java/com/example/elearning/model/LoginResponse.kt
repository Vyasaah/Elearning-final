package com.example.elearning.model

import com.google.gson.annotations.SerializedName

/**
 * Dibuat fleksibel karena response login dari backend sering berbeda-beda.
 * Support contoh:
 * 1) { "user": {...}, "access_token": "..." }
 * 2) { "data": { "user": {...}, "token": "..." } }
 * 3) { "auth": { "accessToken": "..." }, "user": {...} }
 */
data class LoginResponse(

    val message: String = "Login berhasil",

    // Format utama: { "user": { ... } }
    val user: UserModel? = null,

    // Format nested: { "data": { "user": {...}, "access_token": "..." } }
    val data: LoginPayload? = null,
    val result: LoginPayload? = null,
    val auth: LoginPayload? = null,

    // Format lama / alternatif jika backend mengirim data user langsung di root JSON.
    @SerializedName(value = "id", alternate = ["user_id", "uid", "student_id", "studentId", "siswa_id", "siswaId", "murid_id", "muridId", "teacher_id", "teacherId", "guru_id", "guruId"])
    val id: Int? = null,

    @SerializedName(value = "name", alternate = ["nama", "username", "full_name", "fullName", "nama_lengkap"])
    val name: String? = null,

    @SerializedName(value = "email", alternate = ["user_email", "userEmail"])
    val email: String? = null,

    @SerializedName(value = "role", alternate = ["level", "tipe_user", "tipeUser"])
    val role: String? = null,

    // Support banyak nama field token di root JSON.
    @SerializedName(
        value = "access_token",
        alternate = ["accessToken", "jwt_token", "jwtToken", "auth_token", "authToken", "bearer_token", "bearerToken", "api_token", "apiToken", "access"]
    )
    val accessToken: String? = null,

    @SerializedName(value = "token", alternate = ["jwt", "authorization", "Authorization"])
    val token: String? = null,

    @SerializedName(value = "token_type", alternate = ["tokenType", "type"])
    val tokenType: String? = "bearer"
) {
    fun jwtToken(): String {
        val source = user ?: data?.user ?: result?.user ?: auth?.user

        return firstNotBlank(
            accessToken,
            token,
            source?.accessToken,
            source?.token,
            data?.accessToken,
            data?.token,
            result?.accessToken,
            result?.token,
            auth?.accessToken,
            auth?.token
        ).removeBearerPrefix()
    }

    fun resolvedTokenType(): String {
        return firstNotBlank(
            tokenType,
            user?.tokenType,
            data?.user?.tokenType,
            result?.user?.tokenType,
            auth?.user?.tokenType,
            data?.tokenType,
            result?.tokenType,
            auth?.tokenType,
            "bearer"
        )
    }

    fun resolvedUser(loginEmail: String): UserModel {
        val source = user ?: data?.user ?: result?.user ?: auth?.user

        return UserModel(
            id = source?.id?.takeIf { it != 0 } ?: id ?: data?.id ?: result?.id ?: auth?.id ?: 0,
            name = source?.name?.takeIf { it.isNotBlank() }
                ?: name?.takeIf { it.isNotBlank() }
                ?: data?.name?.takeIf { it.isNotBlank() }
                ?: result?.name?.takeIf { it.isNotBlank() }
                ?: auth?.name?.takeIf { it.isNotBlank() }
                ?: loginEmail.substringBefore("@").replaceFirstChar { char ->
                    if (char.isLowerCase()) char.titlecase() else char.toString()
                },
            email = source?.email?.takeIf { it.isNotBlank() }
                ?: email?.takeIf { it.isNotBlank() }
                ?: data?.email?.takeIf { it.isNotBlank() }
                ?: result?.email?.takeIf { it.isNotBlank() }
                ?: auth?.email?.takeIf { it.isNotBlank() }
                ?: loginEmail,
            role = source?.role?.takeIf { it.isNotBlank() }
                ?: role?.takeIf { it.isNotBlank() }
                ?: data?.role?.takeIf { it.isNotBlank() }
                ?: result?.role?.takeIf { it.isNotBlank() }
                ?: auth?.role?.takeIf { it.isNotBlank() }
                ?: "siswa"
        )
    }

    private fun firstNotBlank(vararg values: String?): String {
        return values.firstOrNull { !it.isNullOrBlank() }.orEmpty()
    }

    private fun String.removeBearerPrefix(): String {
        return this.trim()
            .removePrefix("Bearer ")
            .removePrefix("bearer ")
            .trim()
    }
}

data class LoginPayload(
    val user: UserModel? = null,

    @SerializedName(value = "id", alternate = ["user_id", "uid", "student_id", "studentId", "siswa_id", "siswaId", "murid_id", "muridId", "teacher_id", "teacherId", "guru_id", "guruId"])
    val id: Int? = null,

    @SerializedName(value = "name", alternate = ["nama", "username", "full_name", "fullName", "nama_lengkap"])
    val name: String? = null,

    @SerializedName(value = "email", alternate = ["user_email", "userEmail"])
    val email: String? = null,

    @SerializedName(value = "role", alternate = ["level", "tipe_user", "tipeUser"])
    val role: String? = null,

    @SerializedName(
        value = "access_token",
        alternate = ["accessToken", "jwt_token", "jwtToken", "auth_token", "authToken", "bearer_token", "bearerToken", "api_token", "apiToken", "access"]
    )
    val accessToken: String? = null,

    @SerializedName(value = "token", alternate = ["jwt", "authorization", "Authorization"])
    val token: String? = null,

    @SerializedName(value = "token_type", alternate = ["tokenType", "type"])
    val tokenType: String? = "bearer"
)
