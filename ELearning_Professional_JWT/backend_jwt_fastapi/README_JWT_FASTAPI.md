# JWT FastAPI untuk backend E-Learning

Folder ini contoh potongan backend JWT yang bisa ditempel ke project FastAPI kamu.
Android project sudah disiapkan untuk menerima response login seperti ini:

```json
{
  "message": "Login berhasil",
  "user": { "id": 1, "name": "Mack", "email": "mack@mail.com", "role": "siswa" },
  "access_token": "JWT_DI_SINI",
  "token_type": "bearer"
}
```

Setelah login, Android otomatis menyimpan token dan mengirim header:

```http
Authorization: Bearer JWT_DI_SINI
```

## Install dependency backend

```bash
pip install python-jose passlib[bcrypt] python-multipart
```

## Cara pakai cepat

1. Tambahkan isi `jwt_security.py` ke backend FastAPI kamu.
2. Di endpoint `/login`, setelah email/password valid, panggil `create_access_token(...)`.
3. Endpoint yang ingin diproteksi tinggal diberi dependency `Depends(get_current_user)`.

Contoh ada di file `login_endpoint_example.py` dan `protected_endpoint_example.py`.
