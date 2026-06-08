package com.example.elearning.api

import com.example.elearning.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.Part
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    // =========================
    // AUTH
    // =========================

    @POST("register")
    suspend fun register(
        @Body request: RegisterRequest
    ): BasicResponse

    @POST("login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>


    // =========================
    // COURSE
    // =========================

    @GET("courses")
    suspend fun getCourses(): List<CourseModel>

    @GET("teacher-courses/{teacher_id}")
    suspend fun getTeacherCourses(
        @Path("teacher_id") teacherId: Int
    ): List<CourseModel>

    @GET("student-courses/{student_id}")
    suspend fun getStudentCourses(
        @Path("student_id") studentId: Int
    ): List<CourseModel>

    @POST("create-course")
    suspend fun createCourse(
        @Body request: CreateCourseRequest
    ): BasicResponse

    @POST("join-course")
    suspend fun joinCourse(
        @Body request: JoinCourseRequest
    ): BasicResponse


    // =========================
    // MATERIAL
    // =========================

    @GET("materials")
    suspend fun getMaterials(): List<MaterialModel>

    @GET("course-materials/{course_id}")
    suspend fun getCourseMaterials(
        @Path("course_id") courseId: Int
    ): List<MaterialModel>

    @Multipart
    @POST("create-material")
    suspend fun createMaterial(
        @Part("course_id") courseId: RequestBody,
        @Part("title") title: RequestBody,
        @Part("description") description: RequestBody,
        @Part file: MultipartBody.Part
    ): BasicResponse

    @PUT("edit-material")
    suspend fun editMaterial(
        @Body request: EditMaterialRequest
    ): BasicResponse

    @DELETE("delete-material/{material_id}")
    suspend fun deleteMaterial(
        @Path("material_id") materialId: Int
    ): BasicResponse


    // =========================
    // ASSIGNMENT
    // =========================

    @GET("assignments")
    suspend fun getAssignments(): List<AssignmentModel>

    @GET("course-assignments/{course_id}")
    suspend fun getCourseAssignments(
        @Path("course_id") courseId: Int
    ): List<AssignmentModel>

    @GET("student-assignments/{student_id}")
    suspend fun getStudentAssignments(
        @Path("student_id") studentId: Int
    ): List<AssignmentModel>

    @Multipart
    @POST("create-assignment")
    suspend fun createAssignment(
        @Part("course_id") courseId: RequestBody,
        @Part("title") title: RequestBody,
        @Part("description") description: RequestBody,
        @Part("max_score") maxScore: RequestBody,
        @Part("deadline") deadline: RequestBody,
        @Part file: MultipartBody.Part
    ): BasicResponse

    @PUT("edit-assignment")
    suspend fun editAssignment(
        @Body request: EditAssignmentRequest
    ): BasicResponse

    @DELETE("delete-assignment/{assignment_id}")
    suspend fun deleteAssignment(
        @Path("assignment_id") assignmentId: Int
    ): BasicResponse


    // =========================
    // SUBMISSION
    // =========================

    @GET("submissions")
    suspend fun getSubmissions(): List<SubmissionModel>

    @GET("assignment-submissions/{assignment_id}")
    suspend fun getAssignmentSubmissions(
        @Path("assignment_id") assignmentId: Int
    ): List<SubmissionModel>

    @GET("student-submissions/{student_id}")
    suspend fun getStudentSubmissions(
        @Path("student_id") studentId: Int
    ): List<SubmissionModel>

    @Multipart
    @POST("submit-assignment")
    suspend fun submitAssignmentFile(
        @Part("assignment_id") assignmentId: RequestBody,
        @Part("student_id") studentId: RequestBody,
        @Part file: MultipartBody.Part
    ): BasicResponse

    @PUT("grade-submission")
    suspend fun gradeSubmission(
        @Body request: GradeSubmissionRequest
    ): BasicResponse
}