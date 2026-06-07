from fastapi import Depends

from jwt_security import get_current_user


@app.get("/courses")
def get_courses(current_user: dict = Depends(get_current_user)):
    # current_user berisi id/email/role dari JWT.
    # Di sini kamu bisa filter data berdasarkan role guru/siswa.
    return ambil_courses_dari_database(current_user)
