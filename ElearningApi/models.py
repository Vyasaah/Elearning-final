from sqlalchemy import Column
from sqlalchemy import Integer
from sqlalchemy import String

from database import Base


# =========================
# USER
# =========================
class User(Base):

    __tablename__ = "users"

    id = Column(
        Integer,
        primary_key=True,
        index=True
    )

    name = Column(String(100))

    email = Column(
        String(100),
        unique=True
    )

    password = Column(String(255))

    role = Column(String(20))

    profile_image = Column(
        String(255),
        default=""
    )


# =========================
# COURSE
# =========================
class Course(Base):

    __tablename__ = "courses"

    id = Column(
        Integer,
        primary_key=True,
        index=True
    )

    name = Column(String(100))

    description = Column(String(255))

    class_code = Column(String(20))

    teacher_id = Column(Integer)


# =========================
# ENROLLMENT
# =========================
class Enrollment(Base):

    __tablename__ = "enrollments"

    id = Column(
        Integer,
        primary_key=True,
        index=True
    )

    course_id = Column(Integer)

    student_id = Column(Integer)


# =========================
# MATERIAL
# =========================
class Material(Base):

    __tablename__ = "materials"

    id = Column(
        Integer,
        primary_key=True,
        index=True
    )

    course_id = Column(Integer)

    title = Column(String(100))

    description = Column(String(255))

    file_url = Column(String(255))


# =========================
# ASSIGNMENT
# =========================
class Assignment(Base):

    __tablename__ = "assignments"

    id = Column(Integer, primary_key=True)

    course_id = Column(Integer)

    title = Column(String)

    description = Column(String)

    max_score = Column(Integer)

    deadline = Column(String)

    file_url = Column(String)

# =========================
# SUBMISSION
# =========================
class Submission(Base):

    __tablename__ = "submissions"

    id = Column(
        Integer,
        primary_key=True,
        index=True
    )

    assignment_id = Column(Integer)

    student_id = Column(Integer)

    file_url = Column(String(255))

    score = Column(Integer)

    status = Column(String(20))