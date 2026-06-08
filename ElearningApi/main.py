from passlib.context import CryptContext

from fastapi import FastAPI
from fastapi import Depends
from fastapi import UploadFile
from fastapi import File
from fastapi import Form
from fastapi import HTTPException
from fastapi import Header
from fastapi.staticfiles import StaticFiles

from sqlalchemy.orm import Session

from database import SessionLocal
from database import engine

from models import Base
from models import User
from models import Course
from models import Enrollment
from models import Material
from models import Assignment
from models import Submission

from schemas import CourseCreate
from schemas import JoinCourse
from schemas import EditMaterial
from schemas import EditAssignment
from schemas import RegisterSchema
from schemas import LoginSchema
from schemas import GradeSubmission

import random
import string
import os
import shutil
from pathlib import Path
import base64
import hashlib
import hmac
import json
from datetime import datetime
from datetime import timedelta
from datetime import timezone


# =========================
# CREATE DATABASE
# =========================

Base.metadata.create_all(bind=engine)


# =========================
# FASTAPI
# =========================

app = FastAPI()


# =========================
# UPLOAD FOLDER
# =========================

UPLOAD_ROOT = Path("uploads")

UPLOAD_ROOT.mkdir(exist_ok=True)


# =========================
# STATIC FILES
# =========================

app.mount(
    "/uploads",
    StaticFiles(directory=str(UPLOAD_ROOT)),
    name="uploads"
)


# =========================
# SAVE UPLOAD FILE
# =========================

def save_upload_file(upload_file: UploadFile, subfolder: str) -> str:

    folder = UPLOAD_ROOT / subfolder

    folder.mkdir(
        parents=True,
        exist_ok=True
    )

    random_name = ''.join(
        random.choice(
            string.ascii_letters + string.digits
        )
        for _ in range(10)
    )

    original_filename = os.path.basename(
        upload_file.filename or "uploaded_file"
    )

    safe_filename = original_filename.replace(" ", "_")

    saved_filename = f"{random_name}_{safe_filename}"

    file_path = folder / saved_filename

    with open(file_path, "wb") as buffer:

        shutil.copyfileobj(
            upload_file.file,
            buffer
        )

    return f"/uploads/{subfolder}/{saved_filename}"


# =========================
# PASSWORD
# =========================

pwd_context = CryptContext(
    schemes=["bcrypt"],
    deprecated="auto"
)


# =========================
# JWT CONFIG
# =========================
# Ganti JWT_SECRET_KEY di server production lewat environment variable.
JWT_SECRET_KEY = os.getenv(
    "JWT_SECRET_KEY",
    "ganti-secret-key-ini-di-production"
)
JWT_ALGORITHM = "HS256"
JWT_EXPIRE_MINUTES = int(
    os.getenv("JWT_EXPIRE_MINUTES", "1440")
)


# =========================
# JWT HELPER
# =========================
def _base64url_encode(data: bytes) -> str:

    return base64.urlsafe_b64encode(data).rstrip(b"=").decode("utf-8")


def _base64url_decode(data: str) -> bytes:

    padding = "=" * (-len(data) % 4)

    return base64.urlsafe_b64decode(data + padding)


def create_access_token(data: dict, expires_delta: timedelta | None = None) -> str:

    expire = datetime.now(timezone.utc) + (
        expires_delta or timedelta(minutes=JWT_EXPIRE_MINUTES)
    )

    payload = data.copy()

    payload.update({
        "exp": int(expire.timestamp()),
        "iat": int(datetime.now(timezone.utc).timestamp())
    })

    header = {
        "alg": JWT_ALGORITHM,
        "typ": "JWT"
    }

    header_b64 = _base64url_encode(
        json.dumps(header, separators=(",", ":")).encode("utf-8")
    )

    payload_b64 = _base64url_encode(
        json.dumps(payload, separators=(",", ":")).encode("utf-8")
    )

    signing_input = f"{header_b64}.{payload_b64}".encode("utf-8")

    signature = hmac.new(
        JWT_SECRET_KEY.encode("utf-8"),
        signing_input,
        hashlib.sha256
    ).digest()

    signature_b64 = _base64url_encode(signature)

    return f"{header_b64}.{payload_b64}.{signature_b64}"


def decode_access_token(token: str) -> dict:

    try:
        header_b64, payload_b64, signature_b64 = token.split(".")

        signing_input = f"{header_b64}.{payload_b64}".encode("utf-8")

        expected_signature = hmac.new(
            JWT_SECRET_KEY.encode("utf-8"),
            signing_input,
            hashlib.sha256
        ).digest()

        actual_signature = _base64url_decode(signature_b64)

        if not hmac.compare_digest(expected_signature, actual_signature):
            raise HTTPException(status_code=401, detail="Token JWT tidak valid")

        payload = json.loads(
            _base64url_decode(payload_b64).decode("utf-8")
        )

        exp = payload.get("exp")

        if exp is not None and datetime.now(timezone.utc).timestamp() > exp:
            raise HTTPException(status_code=401, detail="Token JWT sudah kedaluwarsa")

        return payload

    except HTTPException:
        raise

    except Exception:
        raise HTTPException(status_code=401, detail="Token JWT tidak valid")


# =========================
# DATABASE SESSION
# =========================

def get_db():

    db = SessionLocal()

    try:
        yield db

    finally:
        db.close()


def get_current_user(
    authorization: str | None = Header(default=None),
    db: Session = Depends(get_db)
):

    if not authorization or not authorization.lower().startswith("bearer "):
        raise HTTPException(status_code=401, detail="Authorization Bearer token belum dikirim")

    token = authorization.split(" ", 1)[1].strip()

    payload = decode_access_token(token)

    user_id = payload.get("user_id") or payload.get("sub")

    if user_id is None:
        raise HTTPException(status_code=401, detail="Payload token tidak memiliki user_id")

    db_user = db.query(User).filter(User.id == int(user_id)).first()

    if not db_user:
        raise HTTPException(status_code=401, detail="User token tidak ditemukan")

    return db_user



# =========================
# HASH PASSWORD
# =========================

def hash_password(password: str):

    if len(password.encode("utf-8")) > 72:

        raise HTTPException(
            status_code=400,
            detail="Password terlalu panjang"
        )

    return pwd_context.hash(password)


# =========================
# VERIFY PASSWORD
# =========================

def verify_password(
    plain_password,
    hashed_password
):

    try:

        if hashed_password is None:
            return False

        return pwd_context.verify(
            plain_password,
            hashed_password
        )

    except Exception:

        return False


# =========================
# GENERATE CLASS CODE
# =========================

def generate_class_code():

    characters = (
        string.ascii_uppercase +
        string.digits
    )

    return ''.join(
        random.choice(characters)
        for _ in range(6)
    )


# =========================
# HOME
# =========================

@app.get("/")
def home():

    return {
        "message": "E-Learning API Running"
    }


# =========================
# CURRENT USER / JWT CHECK
# =========================

@app.get("/me")
def me(current_user: User = Depends(get_current_user)):

    return {
        "id": current_user.id,
        "name": current_user.name,
        "email": current_user.email,
        "role": current_user.role
    }


# =========================
# REGISTER
# =========================

@app.post("/register")
def register(
    user: RegisterSchema,
    db: Session = Depends(get_db)
):

    existing_user = db.query(User).filter(
        User.email == user.email
    ).first()

    if existing_user:

        raise HTTPException(
            status_code=400,
            detail="Email sudah digunakan"
        )

    hashed_pw = hash_password(
        user.password
    )

    new_user = User(

        name=user.name,

        email=user.email,

        password=hashed_pw,

        role=user.role
    )

    db.add(new_user)

    db.commit()

    db.refresh(new_user)

    return {

        "message": "Register berhasil",

        "user": {

            "id": new_user.id,

            "name": new_user.name,

            "email": new_user.email,

            "role": new_user.role
        }
    }


# =========================
# LOGIN
# =========================

@app.post("/login")
def login(
    user: LoginSchema,
    db: Session = Depends(get_db)
):

    db_user = db.query(User).filter(
        User.email == user.email
    ).first()

    if not db_user:

        return {
            "message": "Email tidak ditemukan",
            "user": None
        }

    if not verify_password(
        user.password,
        db_user.password
    ):

        return {
            "message": "Password salah",
            "user": None
        }

    access_token = create_access_token(
        data={
            "sub": str(db_user.id),
            "user_id": db_user.id,
            "email": db_user.email,
            "role": db_user.role
        }
    )

    return {

        "message": "Login berhasil",

        "user": {

            "id": db_user.id,

            "name": db_user.name,

            "email": db_user.email,

            "role": db_user.role
        },

        "access_token": access_token,

        "token_type": "bearer"
    }


# =========================
# CREATE COURSE
# =========================

@app.post("/create-course")
def create_course(
    course: CourseCreate,
    db: Session = Depends(get_db)
):

    code = generate_class_code()

    new_course = Course(

        name=course.name,

        description=course.description,

        class_code=code,

        teacher_id=course.teacher_id
    )

    db.add(new_course)

    db.commit()

    db.refresh(new_course)

    return {

        "message": "Class dibuat",

        "course": {

            "id": new_course.id,

            "name": new_course.name,

            "description": new_course.description,

            "class_code": new_course.class_code,

            "teacher_id": new_course.teacher_id
        }
    }


# =========================
# JOIN COURSE
# =========================

@app.post("/join-course")
def join_course(
    data: JoinCourse,
    db: Session = Depends(get_db)
):

    course = db.query(Course).filter(
        Course.class_code == data.class_code
    ).first()

    if course is None:

        return {

            "success": False,

            "message": "Kode kelas salah"
        }

    existing_enrollment = db.query(Enrollment).filter(
        Enrollment.course_id == course.id,
        Enrollment.student_id == data.student_id
    ).first()

    if existing_enrollment:

        return {

            "success": True,

            "message": "Kamu sudah join class ini"
        }

    enrollment = Enrollment(

        course_id=course.id,

        student_id=data.student_id
    )

    db.add(enrollment)

    db.commit()

    return {

        "success": True,

        "message": "Berhasil join class"
    }


# =========================
# CREATE MATERIAL
# =========================

@app.post("/create-material")
def create_material(

    course_id: int = Form(...),

    title: str = Form(...),

    description: str = Form(...),

    file: UploadFile = File(...),

    db: Session = Depends(get_db)

):

    file_url = save_upload_file(
        file,
        "materials"
    )

    new_material = Material(

        course_id=course_id,

        title=title,

        description=description,

        file_url=file_url
    )

    db.add(new_material)

    db.commit()

    db.refresh(new_material)

    return {

        "message": "Material berhasil dibuat",

        "material": {

            "id": new_material.id,

            "course_id": new_material.course_id,

            "title": new_material.title,

            "description": new_material.description,

            "file_url": new_material.file_url
        }
    }


# =========================
# EDIT MATERIAL
# =========================

@app.put("/edit-material")
def edit_material(
    data: EditMaterial,
    db: Session = Depends(get_db)
):

    material = db.query(Material).filter(
        Material.id == data.material_id
    ).first()

    if material is None:

        return {

            "success": False,

            "message": "Material tidak ditemukan"
        }

    material.title = data.title

    material.description = data.description

    material.file_url = data.file_url

    db.commit()

    return {

        "success": True,

        "message": "Material berhasil diupdate"
    }


# =========================
# DELETE MATERIAL
# =========================

@app.delete("/delete-material/{material_id}")
def delete_material(
    material_id: int,
    db: Session = Depends(get_db)
):

    material = db.query(Material).filter(
        Material.id == material_id
    ).first()

    if material is None:

        return {

            "success": False,

            "message": "Material tidak ditemukan"
        }

    db.delete(material)

    db.commit()

    return {

        "success": True,

        "message": "Material berhasil dihapus"
    }


# =========================
# CREATE ASSIGNMENT
# =========================

@app.post("/create-assignment")
def create_assignment(

    course_id: int = Form(...),

    title: str = Form(...),

    description: str = Form(...),

    max_score: int = Form(...),

    deadline: str = Form(...),

    file: UploadFile = File(...),

    db: Session = Depends(get_db)

):

    file_url = save_upload_file(
        file,
        "assignments"
    )

    new_assignment = Assignment(

        course_id=course_id,

        title=title,

        description=description,

        max_score=max_score,

        deadline=deadline,

        file_url=file_url
    )

    db.add(new_assignment)

    db.commit()

    db.refresh(new_assignment)

    return {

        "message": "Assignment berhasil dibuat",

        "assignment": {

            "id": new_assignment.id,

            "course_id": new_assignment.course_id,

            "title": new_assignment.title,

            "description": new_assignment.description,

            "max_score": new_assignment.max_score,

            "deadline": new_assignment.deadline,

            "file_url": new_assignment.file_url
        }
    }


# =========================
# EDIT ASSIGNMENT
# =========================

@app.put("/edit-assignment")
def edit_assignment(
    data: EditAssignment,
    db: Session = Depends(get_db)
):

    assignment = db.query(Assignment).filter(
        Assignment.id == data.assignment_id
    ).first()

    if assignment is None:

        return {

            "success": False,

            "message": "Assignment tidak ditemukan"
        }

    assignment.title = data.title

    assignment.description = data.description

    assignment.file_url = data.file_url

    assignment.max_score = data.max_score

    assignment.deadline = data.deadline

    db.commit()

    return {

        "success": True,

        "message": "Assignment berhasil diupdate"
    }


# =========================
# DELETE ASSIGNMENT
# =========================

@app.delete("/delete-assignment/{assignment_id}")
def delete_assignment(
    assignment_id: int,
    db: Session = Depends(get_db)
):

    assignment = db.query(Assignment).filter(
        Assignment.id == assignment_id
    ).first()

    if assignment is None:

        return {

            "success": False,

            "message": "Assignment tidak ditemukan"
        }

    db.delete(assignment)

    db.commit()

    return {

        "success": True,

        "message": "Assignment berhasil dihapus"
    }


# =========================
# SUBMIT ASSIGNMENT
# =========================

@app.post("/submit-assignment")
def submit_assignment(

    assignment_id: int = Form(...),

    student_id: int = Form(...),

    file: UploadFile = File(...),

    db: Session = Depends(get_db)

):

    assignment = db.query(Assignment).filter(
        Assignment.id == assignment_id
    ).first()

    if assignment is None:

        raise HTTPException(
            status_code=404,
            detail="Assignment tidak ditemukan"
        )

    file_url = save_upload_file(
        file,
        "submissions"
    )

    submission = db.query(Submission).filter(
        Submission.assignment_id == assignment_id,
        Submission.student_id == student_id
    ).first()

    if submission is None:

        submission = Submission(

            assignment_id=assignment_id,

            student_id=student_id,

            file_url=file_url,

            score=0,

            status="submitted"
        )

        db.add(submission)

    else:

        submission.file_url = file_url

        submission.status = "submitted"

        # Kalau siswa submit ulang, nilai dikosongkan lagi agar guru menilai ulang
        submission.score = 0

    db.commit()

    db.refresh(submission)

    return {

        "message": "Tugas berhasil dikumpulkan",

        "submission": {

            "id": submission.id,

            "assignment_id": submission.assignment_id,

            "student_id": submission.student_id,

            "file_url": submission.file_url,

            "score": submission.score,

            "status": submission.status
        }
    }


# =========================
# GRADE SUBMISSION
# =========================

@app.put("/grade-submission")
def grade_submission(
    data: GradeSubmission,
    db: Session = Depends(get_db)
):

    submission = db.query(Submission).filter(
        Submission.id == data.submission_id
    ).first()

    if submission is None:

        return {

            "success": False,

            "message": "Submission tidak ditemukan"
        }

    submission.score = data.score

    submission.status = "graded"

    db.commit()

    db.refresh(submission)

    return {

        "success": True,

        "message": "Nilai berhasil diberikan",

        "submission": {

            "id": submission.id,

            "assignment_id": submission.assignment_id,

            "student_id": submission.student_id,

            "file_url": submission.file_url,

            "score": submission.score,

            "status": submission.status
        }
    }


# =========================
# GET ALL COURSES
# =========================

@app.get("/courses")
def get_courses(
    db: Session = Depends(get_db)
):

    return db.query(Course).all()


# =========================
# GET TEACHER COURSES
# =========================

@app.get("/teacher-courses/{teacher_id}")
def get_teacher_courses(
    teacher_id: int,
    db: Session = Depends(get_db)
):

    return db.query(Course).filter(
        Course.teacher_id == teacher_id
    ).all()


# =========================
# GET STUDENT COURSES
# =========================

@app.get("/student-courses/{student_id}")
def get_student_courses(
    student_id: int,
    db: Session = Depends(get_db)
):

    enrollments = db.query(Enrollment).filter(
        Enrollment.student_id == student_id
    ).all()

    course_ids = [

        enrollment.course_id

        for enrollment in enrollments
    ]

    if not course_ids:

        return []

    courses = db.query(Course).filter(
        Course.id.in_(course_ids)
    ).all()

    return courses


# =========================
# GET MATERIALS
# =========================

@app.get("/materials")
def get_materials(
    db: Session = Depends(get_db)
):

    return db.query(Material).all()


# =========================
# GET MATERIALS BY COURSE
# =========================

@app.get("/course-materials/{course_id}")
def get_course_materials(
    course_id: int,
    db: Session = Depends(get_db)
):

    return db.query(Material).filter(
        Material.course_id == course_id
    ).all()


# =========================
# GET ASSIGNMENTS
# =========================

@app.get("/assignments")
def get_assignments(
    db: Session = Depends(get_db)
):

    return db.query(Assignment).all()


# =========================
# GET ASSIGNMENT BY COURSE
# =========================

@app.get("/course-assignments/{course_id}")
def get_course_assignments(
    course_id: int,
    db: Session = Depends(get_db)
):

    return db.query(Assignment).filter(
        Assignment.course_id == course_id
    ).all()

@app.get("/student-assignments/{student_id}")
def get_student_assignments(
    student_id: int,
    db: Session = Depends(get_db)
):
    enrollments = db.query(Enrollment).filter(
        Enrollment.student_id == student_id
    ).all()

    course_ids = [
        enrollment.course_id
        for enrollment in enrollments
    ]

    if not course_ids:
        return []

    return db.query(Assignment).filter(
        Assignment.course_id.in_(course_ids)
    ).all()


# =========================
# GET SUBMISSIONS
# =========================

@app.get("/submissions")
def get_submissions(
    db: Session = Depends(get_db)
):

    return db.query(Submission).all()


# =========================
# GET SUBMISSIONS BY ASSIGNMENT
# =========================

@app.get("/assignment-submissions/{assignment_id}")
def get_assignment_submissions(
    assignment_id: int,
    db: Session = Depends(get_db)
):

    submissions = db.query(Submission).filter(
        Submission.assignment_id == assignment_id
    ).all()

    result = []

    for submission in submissions:

        student = db.query(User).filter(
            User.id == submission.student_id
        ).first()

        result.append({

            "id": submission.id,

            "assignment_id": submission.assignment_id,

            "student_id": submission.student_id,

            "student_name": student.name if student else "Siswa tidak ditemukan",

            "file_url": submission.file_url,

            "score": submission.score,

            "status": submission.status
        })

    return result


# =========================
# GET SUBMISSIONS BY STUDENT
# =========================

@app.get("/student-submissions/{student_id}")
def get_student_submissions(
    student_id: int,
    db: Session = Depends(get_db)
):

    submissions = db.query(Submission).filter(
        Submission.student_id == student_id
    ).all()

    result = []

    for submission in submissions:

        result.append({

            "id": submission.id,

            "assignment_id": submission.assignment_id,

            "student_id": submission.student_id,

            "file_url": submission.file_url,

            "score": submission.score,

            "status": submission.status
        })

    return result