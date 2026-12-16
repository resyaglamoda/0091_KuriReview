
# KuriReview - Project Akhir PAM 2026

## 📌 Informasi Project
- **Nama**: Resya Glamoda Suhendri (20240140091)
- **Tema**: Hiburan
- **Judul**: KuriReview: Aplikasi Katalog, Rating, dan Review Anime

## 📈 Laporan Progres Mingguan

| Minggu | Tanggal | Aktivitas / Fitur | Status |
| :---: | :--- | :--- | :---: |
| 1 | 9 Nov 2026 | Menentukan Judul Project dan Tema | ✅ Selesai |
| 2 | 19 Nov 2026 | Menyusun Dokumen SRS KuriReview | ✅ Selesai |
| 3 | 26 Nov 2026 | Pembuatan struktur backend, instalasi dependencies, dan konfigurasi REST API menggunakan Node.js dan Express.js | ✅ Selesai |
| 4 | 12 Des 2026 | Mengganti database MySQL menjadi PostgreSQL dan melakukan penyesuaian dependencies backend | ✅ Selesai |
| 4 | 12 Des 2026 | Membuat database kurireview_db beserta enam tabel, Primary Key, Foreign Key, dan constraint | ✅ Selesai |
| 4 | 12 Des 2026 | Membuat file schema.sql sebagai dokumentasi struktur database | ✅ Selesai |
| 4 | 12 Des 2026 | Konfigurasi environment dan koneksi backend dengan PostgreSQL | ✅ Selesai |
| 4 | 12 Des 2026 | Integrasi koneksi database dengan server Node.js | ✅ Selesai |
| 4 | 12 Des 2026 | Membuat endpoint Health Check server dan database serta melakukan pengujian menggunakan Postman | ✅ Selesai |
| 4 | 12 Des 2026 | Konfigurasi JWT Access Token dan Refresh Token | ✅ Selesai |
| 4 | 12 Des 2026 | Membuat JWT Utility untuk pembuatan dan verifikasi token | ✅ Selesai |
| 4 | 12 Des 2026 | Membuat User Model untuk pengelolaan data pengguna pada PostgreSQL | ✅ Selesai |
| 4 | 12 Des 2026 | Membuat Auth Service untuk registrasi, login, refresh token, dan logout menggunakan JWT dan Bcrypt | ✅ Selesai |
| 4 | 12 Des 2026 | Membuat Auth Controller untuk menangani request dan response autentikasi | ✅ Selesai |
| 4 | 12 Des 2026 | Pembuatan middleware autentikasi untuk validasi access token dan pemeriksaan akun pengguna | ✅ Selesai |
| 5 | 16 Des 2026 | Membuat Role Middleware untuk mengatur hak akses berdasarkan role Admin dan User | ✅ Selesai |
| 5 | 16 Des 2026 | Membuat Auth Routes untuk endpoint register, login, refresh token, logout, dan informasi akun pengguna | ✅ Selesai |
| 5 | 16 Des 2026 | Mengintegrasikan Auth Routes ke dalam app.js pada Express.js | ✅ Selesai |
| 5 | 16 Des 2026 | Melakukan pengujian registrasi akun pengguna melalui Postman | ✅ Selesai |
| 5 | 16 Des 2026 | Memverifikasi penyimpanan data pengguna dan hash password Bcrypt pada PostgreSQL | ✅ Selesai |
| 5 | 16 Des 2026 | Melakukan pengujian validasi registrasi untuk email duplikat, format email tidak valid, password terlalu pendek, dan kolom nama kosong | ✅ Selesai |
| 5 | 16 Des 2026 | Memperbaiki Auth Service dengan menambahkan validasi format nama pengguna dan normalisasi input | ✅ Selesai |
| 5 | 16 Des 2026 | Melakukan pengujian pencegahan manipulasi role Admin pada proses registrasi | ✅ Selesai |
| 5 | 16 Des 2026 | Melakukan pengujian Login User serta pembuatan JWT Access Token dan Refresh Token | ✅ Selesai |
| 5 | 16 Des 2026 | Memverifikasi penyimpanan refresh token dalam bentuk hash SHA-256 pada PostgreSQL | ✅ Selesai |
| 5 | 16 Des 2026 | Melakukan pengujian login dengan password salah, email tidak terdaftar, dan password kosong | ✅ Selesai |
| 5 | 16 Des 2026 | Melakukan pengujian pengambilan informasi akun pengguna melalui endpoint GET /api/auth/me menggunakan Bearer Token | ✅ Selesai |
| 5 | 16 Des 2026 | Melakukan pengujian keamanan middleware autentikasi terhadap request tanpa token dan token tidak valid | ✅ Selesai |
| 5 | 16 Des 2026 | Membuat Admin Seeder untuk menghasilkan akun Admin dengan password yang di-hash menggunakan Bcrypt | ✅ Selesai |
| 5 | 16 Des 2026 | Memverifikasi data akun Admin dan User pada database PostgreSQL melalui pgAdmin | ✅ Selesai |
| 5 | 16 Des 2026 | Melakukan pengujian Login Admin dan memastikan sistem menghasilkan role ADMIN beserta token autentikasi | ✅ Selesai |
| 5 | 16 Des 2026 | Melakukan pengujian pengambilan informasi akun Admin melalui endpoint GET /api/auth/me | ✅ Selesai |
| 5 | 16 Des 2026 | Melakukan pengujian penonaktifan akun pengguna pada PostgreSQL | ✅ Selesai |
| 5 | 16 Des 2026 | Melakukan pengujian penolakan login pada akun yang tidak aktif dengan response 403 Forbidden | ✅ Selesai |
| 5 | 16 Des 2026 | Menyusun dokumentasi hasil pengujian registrasi, login, autentikasi JWT, dan akun Admin pada README GitHub | ✅ Selesai |
| 5 | 16 Des 2026 | Melanjutkan pengujian keamanan autentikasi, Refresh Token, Logout, dan pembatasan hak akses Admin dan User | 🔄 Dalam Proses |
