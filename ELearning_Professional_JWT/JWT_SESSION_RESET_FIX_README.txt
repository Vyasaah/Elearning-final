PERBAIKAN JWT SESSION RESET

Masalah yang terjadi:
- Setelah uninstall/install, aplikasi masih auto-login sendiri.
- Ini bisa terjadi karena SharedPreferences lama masih tersimpan/ter-restore.
- Session lama belum punya token, jadi Profile tetap menampilkan "JWT belum aktif".

Yang sudah diperbaiki:
1. Nama SharedPreferences session diganti ke user_session_jwt_v3.
2. Session lama user_session / PrefHelper dibersihkan otomatis saat LoginActivity dibuka.
3. Auto-login sekarang hanya jalan kalau userId, role, dan token JWT ada.
4. AndroidManifest dibuat android:allowBackup="false" supaya session lama tidak ikut restore lagi.
5. Login sekarang juga membaca token dari response body dan response header.
6. Logcat JWT_CHECK sekarang menampilkan parsed response dan header login.

Cara cek:
1. Install versi ini.
2. Jalankan aplikasi. Seharusnya tidak auto-login lagi dari session lama.
3. Login ulang.
4. Kalau muncul toast "Login berhasil, tetapi token JWT belum diterima dari backend", berarti backend login belum return access_token.
5. Cek Logcat filter: JWT_CHECK.
