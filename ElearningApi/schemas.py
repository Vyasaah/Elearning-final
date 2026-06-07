from pydantic import BaseModel
from pydantic import Field
from pydantic import EmailStr


# =========================
# USER CREATE
# =========================
class UserCreate(BaseModel):

    name: str

    email: EmailStr

    password: str = Field(
        ...,
        min_length=6,
        max_length=32
    )

    role: str


# =========================
# USER LOGIN
# =========================
class UserLogin(BaseModel):

    email: EmailStr

    password: str


# =========================
# COURSE CREATE
# =========================
class CourseCreate(BaseModel):

    name: str

    description: str

    teacher_id: int


# =========================
# JOIN COURSE
# =========================
class JoinCourse(BaseModel):

    class_code: str

    student_id: int


# =========================
# MATERIAL CREATE
# =========================
class MaterialCreate(BaseModel):

    course_id: int

    title: str

    description: str

    file_url: str


# =========================
# ASSIGNMENT CREATE
# =========================
class AssignmentCreate(BaseModel):

    course_id: int

    title: str

    description: str

    file_url: str

    max_score: int

    deadline: str


# =========================
# SUBMISSION CREATE
# =========================
class SubmissionCreate(BaseModel):

    assignment_id: int

    student_id: int

    file_url: str


# =========================
# EDIT MATERIAL
# =========================
class EditMaterial(BaseModel):

    material_id: int

    title: str

    description: str

    file_url: str


# =========================
# EDIT ASSIGNMENT
# =========================
class EditAssignment(BaseModel):

    assignment_id: int

    title: str

    description: str

    file_url: str

    max_score: int

    deadline: str


# =========================
# GRADE SUBMISSION
# =========================
class GradeSubmission(BaseModel):

    submission_id: int

    score: int


# =========================
# REGISTER
# =========================
class RegisterSchema(BaseModel):

    name: str

    email: str

    password: str

    role: str


# =========================
# LOGIN
# =========================
class LoginSchema(BaseModel):

    email: EmailStr

    password: str