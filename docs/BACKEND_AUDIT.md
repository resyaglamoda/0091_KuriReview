# Audit backend KuriReview — 23 Desember 2026

Resya Glamoda Suhendri · 20240140091 · PAM 2026 · Universitas Muhammadiyah Yogyakarta

Acuan AGENTS.md dan docs/KuriReview_SRS_0091.docx (SRS-KURIREVIEW-0091-v1.8, termasuk Appendix B). SRS tidak diubah. Fokus audit dan autentikasi.

## Kondisi awal dan inventaris

Branch backend, HEAD 4fd36fb, 22 commit lokal. Tertinggal satu commit dari referensi lokal origin/backend (README.md). AGENTS.md dan docs/ sudah untracked sebelum pekerjaan. Tidak ada pull, commit atau push. Sinkronkan README sebelum memperbarui dokumentasi mingguan.

- Root berisi app.js, server.js, package.json, package-lock.json, README.md, AGENTS.md, .gitignore, .env dan .env.example.
- Modul tersedia di config/database.js, models/user.model.js, services/auth.service.js, controllers/auth.controller.js, routes/auth.routes.js, middleware/auth.middleware.js, middleware/role.middleware.js, utils/jwt.js dan seeders/admin.seeder.js.
- database/schema.sql tersedia. uploads/ kosong dan disajikan lewat /uploads. node_modules/, .env, uploads/ dan *.log diabaikan Git.
- Node 22.14.0, Express 5.3.0, pg 8.23.1, bcryptjs 3.0.3, jsonwebtoken 9.0.3, dotenv 18.0.10, cors 2.8.6, multer 2.5.0, nodemon 3.1.14. npm ls --depth=0 dan npm audit PASS, 0 kerentanan dilaporkan. Tidak ada upgrade.
- Semua 13 kunci konfigurasi tersedia. Secret JWT terpisah, durasi 15m dan 7d. Tidak ditemukan .env terlacak atau pola JWT lengkap dalam riwayat lokal yang diperiksa. Gambar eksternal dan log lama tidak diverifikasi. Jika kredensial pernah terlihat di sana, ganti yang terdampak, rotasi kedua secret JWT jika bocor dan cabut sesi terkait.

## PostgreSQL 18

Awalnya ECONNREFUSED karena postgresql-x64-18 berhenti. Setelah layanan dijalankan, koneksi kurireview_db berhasil. Pemeriksaan information_schema.columns dan pg_constraint mengonfirmasi 6 tabel, 40 kolom, 6 PK BIGINT, 5 UNIQUE selain PK, 4 CHECK dan 6 FK. Tipe, panjang, nullable dan default sesuai Appendix B kecuali mode identity awal. Semua timestamp TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP. Backend memperbarui updated_at saat mutasi sesi.

| Tabel | Kolom | Hasil setelah migrasi |
|---|---:|---|
| users | 9 | Email unik, role ADMIN/USER default USER, aktif TRUE, hash refresh VARCHAR(64) nullable |
| genres | 5 | Nama unik VARCHAR(80), deskripsi opsional |
| studios | 2 | Nama unik VARCHAR(120) |
| anime | 10 | Genre wajib, studio opsional, keduanya RESTRICT. Judul dan status wajib |
| reviews | 8 | Pasangan user dan anime unik, rating SMALLINT 1–10, ACTIVE default atau HIDDEN, dua CASCADE |
| watchlist_items | 6 | Pasangan unik, PLAN_TO_WATCH default atau WATCHING/COMPLETED, dua CASCADE |

Dua ketidaksesuaian awal di SQL dan database nyata diperbaiki lewat database/001_srs_auth.sql dalam transaksi. Enam identity ALWAYS menjadi BY DEFAULT dan fk_anime_studio berubah dari SET NULL menjadi RESTRICT. Trigger membuang hash saat akun nonaktif, termasuk perubahan langsung lewat SQL. Sebelum migrasi tidak ada akun nonaktif dengan hash tersisa. database/schema.sql diselaraskan untuk instalasi baru. Jangan menjalankan schema.sql pada database yang sudah ada. Migrasi sudah diterapkan di database lokal ini. Tidak ada tabel atau database dihapus. Sequence dapat melompati ID setelah uji.

## Implementasi dan temuan

- GET /, /api/health dan /api/health/database tetap tersedia. POST /api/auth/register, /api/auth/login, /api/auth/refresh dan /api/auth/logout tetap memakai format JSON sebelumnya.
- GET /api/users/me sebelumnya belum ada. app.js, routes/auth.routes.js dan controllers/auth.controller.js sekarang berbagi handler profil dengan GET /api/auth/me serta pemeriksaan token, akun dan role.
- services/auth.service.js kini menolak logout dengan hash tidak cocok (sebelumnya sukses palsu), email bertitik ganda, karakter NUL pada email login yang berisiko error PostgreSQL, dan password kurang dari delapan titik kode Unicode. Domain registrasi memakai label ASCII dan akhiran alfabetis 2–63 karakter. Validasi seeder masih terpisah.
- app.js tidak lagi mencetak stack parser yang dapat berisi potongan input. Belum ada bukti kebocoran aktual. CORS masih terbuka dan uploads statis. Tinjau akses deployment dan HTTPS sebelum publikasi.
- Dipertahankan query berparameter, bcrypt, sanitasi respons, JWT HS256, jti acak, hash SHA-256, satu sesi refresh dan rotasi atomik berdasarkan hash lama. Access token setelah logout tetap dapat dipakai sampai expiry maksimal 15 menit selama akun aktif. Middleware memuat ulang role dan status.
- package.json kini menjalankan tests/auth.test.js melalui npm test. Server Express mendengarkan pada port loopback dinamis selama tes. Akun acak @example.invalid dibersihkan setelah pengujian. ADMIN dibuat lewat fixture SQL dengan bcrypt. Seeder asli tidak dijalankan.

## Hasil pengujian

Satu rangkaian integrasi HTTP nyata dengan PostgreSQL. Runner pertama terhalang spawn EPERM, lalu helper GET mengirim body null. Keduanya diperbaiki. Eksekusi akhir npm test PASS, 1 suite integrasi, 0 gagal. Pemeriksaan FK terpisah menggunakan transaksi dan ROLLBACK. PostgreSQL mengembalikan 23001 untuk RESTRICT, sehingga pemeriksaan menerima restrict_violation selain foreign_key_violation.

| Skenario | Hasil | Bukti |
|---|---|---|
| Root dan kedua health check | PASS | 200 |
| Registrasi, nama Unicode, email dinormalisasi, manipulasi ADMIN dan is_active | PASS | 201 USER aktif, ID string, bcrypt cocok |
| Input kosong, nama angka/terlalu panjang, email salah/terlalu panjang, password pendek/lebih dari 72 byte | PASS | 400 |
| Email duplikat | PASS | 409 |
| Login USER dan ADMIN, kredensial salah, akun nonaktif | PASS | 200, 200, 401, 403 |
| Kedua profil, perubahan role setelah login | PASS | 200, respons sama, role terbaru |
| Profil tanpa token, token salah, refresh sebagai access, access kedaluwarsa | PASS | 401 |
| Profil setelah penonaktifan | PASS | 403 |
| Durasi JWT, jti, login ulang | PASS | 900 dan 604800 detik, jti tersedia, refresh lama 401 |
| Refresh salah atau memakai access | PASS | 401 |
| Refresh valid simultan dan rotasi | PASS | Satu 200 dan satu 401, kedua token berganti, hash baru cocok |
| Refresh dan logout dengan token lama | PASS | 401, sesi baru tetap utuh |
| Logout valid, hash diperiksa langsung | PASS | 200 dan NULL |
| Refresh dan logout setelah logout, profil dengan access lama | PASS | 401, 401, 200 |
| Refresh setelah penonaktifan | PASS | 401 dan hash NULL |
| FK genre/studio dan penghapusan user/anime | PASS | Dua penghapusan ditolak, empat relasi terhapus secara cascade |
| Postman baru, startup server.js pada port tetap, seeder, beban 100 anime | NOT TESTED | Di luar eksekusi tes ini |

## Acceptance criteria dan urutan berikutnya

| Kriteria | Status | Cakupan |
|---|---|---|
| AT-01 | PASS | Autentikasi backend |
| AT-02 | NOT TESTED | Middleware role ada, endpoint khusus ADMIN belum tersedia |
| AT-03, AT-04 | NOT TESTED | CRUDS genre, anime, katalog, pencarian, filter dan referensi studio belum tersedia |
| AT-05, AT-06, AT-13 | NOT TESTED | Review, kepemilikan, moderasi dan rata-rata ACTIVE belum tersedia |
| AT-07, AT-09, AT-10 | NOT TESTED | Watchlist, pengelolaan akun dan unggah poster belum tersedia |
| AT-08, AT-12 | NOT TESTED | PDF dan arsitektur Android |
| AT-11 | NOT TESTED | Persistensi akun via REST lulus, modul lain belum tersedia |
| AT-14 | PASS | FK RESTRICT dan CASCADE diuji langsung |
| AT-15 | PASS untuk backend | Pencabutan dan penolakan akun nonaktif lulus. Navigasi Android ke login NOT TESTED |

Lanjutkan CRUDS Genre dengan uji USER 403 dan konflik FK, kemudian referensi Studio, Anime dan katalog, poster, Review, Watchlist, serta akun pengguna. Terakhir jalankan integrasi lintas modul dan ukur pencarian 100 anime dengan satu klien terhadap target 3 detik. Belum ada modul CRUDS baru yang dibuat.

## Usulan commit

1. Align PostgreSQL identity and studio constraints and revoke inactive sessions
2. Add compatible user profile route and fix authentication validation and logout
3. Add PostgreSQL authentication integration tests and backend audit report
