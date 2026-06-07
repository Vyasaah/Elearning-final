from fastapi import HTTPException
from pydantic import BaseModel

from jwt_security import create_access_token


class LoginRequest(BaseModel):
    email: str
    password: str


# Contoh endpoint. Sesuaikan bagian cek_user_dari_database dengan kode backend kamu.
@app.post("/login")
def login(request: LoginRequest):
    user = cek_user_dari_database(request.email, request.password)

    if not user:
        raise HTTPException(status_code=401, detail="Email atau password salah")

    access_token = create_access_token(
        data={
            "sub": str(user.id),
            "email": user.email,
            "role": user.role,
        }
    )

    return {
        "message": "Login berhasil",
        "user": {
            "id": user.id,
            "name": user.name,
            "email": user.email,
            "role": user.role,
        },
        "access_token": access_token,
        "token_type": "bearer",
    }
