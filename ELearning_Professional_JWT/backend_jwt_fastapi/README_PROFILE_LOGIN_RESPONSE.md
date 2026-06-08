# Penting: agar Profile menampilkan nama dan email

Android sekarang membaca data profile dari response login dan menyimpannya ke `SessionManager`.
Agar halaman Profile tidak menampilkan `User` atau `-`, endpoint `/login` backend harus mengirim minimal:

```json
{
  "message": "Login berhasil",
  "user": {
    "id": 1,
    "name": "Mack Theo",
    "email": "mack@gmail.com",
    "role": "siswa"
  },
  "access_token": "JWT_TOKEN",
  "token_type": "bearer"
}
```

Android juga masih support nama field alternatif seperti `nama`, `username`, `full_name`, `user_id`, dan `token`.
