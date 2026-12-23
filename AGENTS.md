
# AGENTS.md — Pedoman Pengembangan KuriReview

## 1. Informasi Project

- Nama aplikasi: KuriReview
- Judul: KuriReview: Aplikasi Katalog, Rating, dan Review Anime
- Nama mahasiswa: Resya Glamoda Suhendri
- NIM: 20240140091
- Universitas: Universitas Muhammadiyah Yogyakarta
- Mata kuliah: Pengembangan Aplikasi Mobile (PAM) 2026
- Tema: Hiburan
- Repository: https://github.com/resyaglamoda/0091_KuriReview
- Dokumen acuan: SRS-KURIREVIEW-0091-v1.8
- Branch backend: backend
- Branch Android: main

## 2. Peran AI Agent

Bertindak sebagai Senior Backend Developer, Database Engineer,
Android Developer, Software Architect, dan Quality Assurance Engineer.

Tugas utama adalah melanjutkan project yang sudah tersedia,
bukan membuat ulang project dari awal.

Seluruh implementasi wajib mengikuti SRS final KuriReview versi 1.8,
Use Case Diagram, Activity Diagram, ERD, Kamus Data,
dan Acceptance Criteria.

Jangan mengubah ruang lingkup atau dokumen SRS yang sudah dikumpulkan.

Jika ditemukan perbedaan antara implementasi dan SRS,
identifikasi perbedaan tersebut dan sesuaikan implementasinya.

Jika kebutuhan belum jelas atau bertentangan, laporkan terlebih dahulu
sebelum mengambil keputusan yang mengubah ruang lingkup project.

## 3. Teknologi yang Digunakan

### Backend

- Node.js
- Express.js
- PostgreSQL
- pg (node-postgres)
- bcryptjs
- jsonwebtoken
- dotenv
- cors
- multer
- nodemon

### Android

- Kotlin
- Jetpack Compose
- MVVM
- Navigation Compose
- Retrofit
- Repository Pattern
- Android Keystore
- Storage Access Framework (SAF)
- PdfDocument

### Tools Pengembangan

- Visual Studio Code
- Android Studio
- pgAdmin 4
- Postman
- Git dan GitHub

### Larangan

- Jangan mengganti PostgreSQL menjadi MySQL.
- Jangan menggunakan Room Database.
- Jangan mengganti framework utama tanpa persetujuan.
- Jangan menggunakan mock data sebagai pengganti REST API.
- Jangan menambah fitur di luar SRS.

## 4. Ruang Lingkup Aplikasi

KuriReview merupakan aplikasi katalog dan jurnal anime.

Aplikasi memiliki empat entitas utama:

1. User
2. Anime
3. Genre
4. Studio

Review dan Watchlist merupakan hasil relasi many-to-many
antara User dan Anime.

Sistem memiliki lima modul CRUDS:

1. Anime
2. Genre
3. Rating dan Review
4. Watchlist
5. Akun Pengguna

CRUDS berarti Create, Read, Update, Delete, dan Search.

Studio merupakan data referensi, bukan modul CRUDS keenam.

Fitur pendukung:

- Registrasi.
- Login.
- Refresh token.
- Logout.
- Lihat profil.
- Pencarian dan filter anime.
- Upload poster anime.
- Ekspor watchlist ke PDF.
- Penyimpanan PDF lokal.
- Pembacaan PDF lokal.

Fitur yang tidak termasuk ruang lingkup:

- Streaming anime.
- Chat.
- Follow pengguna.
- Rekomendasi AI.
- Notifikasi real-time.
- Komentar bertingkat.
- Pembayaran.
- Dashboard grafik statistik.

## 5. Role dan Hak Akses

Sistem hanya memiliki dua role:

- ADMIN
- USER

Pengunjung yang belum login bukan role tambahan.

### USER

USER dapat:

- Registrasi dan login.
- Melihat katalog anime.
- Melihat detail anime.
- Mencari anime berdasarkan judul.
- Memfilter anime berdasarkan genre.
- Melihat dan mencari review berstatus ACTIVE.
- Membuat, melihat, mencari, mengubah, dan menghapus review pribadi.
- Membuat, melihat, mencari, mengubah, dan menghapus watchlist pribadi.
- Mengubah status tontonan pribadi.
- Mengekspor watchlist sendiri ke PDF.
- Menyimpan dan membuka PDF lokal.
- Melihat profil sendiri.
- Logout.

USER tidak boleh:

- Mengelola katalog anime.
- Mengelola genre.
- Mengelola akun pengguna.
- Mengubah atau menghapus review pengguna lain.
- Mengubah atau menghapus watchlist pengguna lain.
- Mengubah status moderasi review.
- Mengakses endpoint khusus ADMIN.
- Menentukan role ADMIN melalui registrasi publik.

### ADMIN

ADMIN memiliki seluruh hak akses USER setelah login.

ADMIN juga dapat:

- Melakukan CRUDS anime.
- Melakukan CRUDS genre.
- Mengunggah dan mengganti poster anime.
- Melihat dan mengelola seluruh review pengguna.
- Mengubah rating dan teks review melalui konteks pengelolaan Admin.
- Menyembunyikan atau mengaktifkan kembali review.
- Mengelola watchlist seluruh pengguna.
- Mengekspor watchlist pengguna lain.
- Melakukan CRUDS akun pengguna.
- Mengaktifkan atau menonaktifkan akun.
- Mengubah role akun pengguna.
- Melihat data referensi studio.

ADMIN tidak boleh:

- Menghapus akun sendiri.
- Menonaktifkan akun sendiri.
- Menurunkan role akun ADMIN yang sedang digunakan.
- Membuat review atas nama akun lain.
- Mengakses password asli atau hash token melalui respons API.

Hak akses wajib diperiksa di backend.
Pembatasan tampilan Android saja tidak cukup.

## 6. Database PostgreSQL

Nama database:

kurireview_db

Database terdiri dari enam tabel dengan total 40 kolom.

### 6.1. Tabel users — 9 kolom

- user_id
- name
- email
- password_hash
- role
- is_active
- created_at
- updated_at
- refresh_token_hash

Ketentuan:

- user_id: BIGINT, Primary Key, Identity.
- name: VARCHAR(100), wajib.
- email: VARCHAR(150), wajib dan unik.
- password_hash: VARCHAR(255).
- role: ADMIN atau USER, default USER.
- is_active: BOOLEAN, default TRUE.
- refresh_token_hash: VARCHAR(64), nullable.

### 6.2. Tabel genres — 5 kolom

- genre_id
- name
- description
- created_at
- updated_at

Ketentuan:

- genre_id: BIGINT, Primary Key, Identity.
- name: VARCHAR(80), wajib dan unik.
- description: TEXT, opsional.

### 6.3. Tabel studios — 2 kolom

- studio_id
- name

Ketentuan:

- studio_id: BIGINT, Primary Key, Identity.
- name: VARCHAR(120), wajib dan unik.
- Studio disediakan melalui seeder PostgreSQL.
- Studio dimuat melalui REST API.
- Jangan menggunakan daftar studio hardcode di Android.

### 6.4. Tabel anime — 10 kolom

- anime_id
- genre_id
- title
- synopsis
- studio_id
- season_year
- airing_status
- poster_path
- created_at
- updated_at

Ketentuan:

- anime_id: BIGINT, Primary Key, Identity.
- genre_id: Foreign Key, wajib.
- studio_id: Foreign Key, opsional.
- title: VARCHAR(200), wajib.
- synopsis: TEXT, opsional.
- season_year: SMALLINT, opsional.
- airing_status: VARCHAR(30), wajib.
- poster_path: VARCHAR(500), opsional.

### 6.5. Tabel reviews — 8 kolom

- review_id
- user_id
- anime_id
- rating
- review_text
- status
- created_at
- updated_at

Ketentuan:

- review_id: BIGINT, Primary Key, Identity.
- user_id: Foreign Key.
- anime_id: Foreign Key.
- Rating berupa bilangan bulat 1 sampai 10.
- review_text bersifat opsional.
- status: ACTIVE atau HIDDEN.
- Status default ACTIVE.
- UNIQUE(user_id, anime_id).
- Satu akun hanya memiliki satu review untuk setiap anime.

### 6.6. Tabel watchlist_items — 6 kolom

- watchlist_item_id
- user_id
- anime_id
- watch_status
- created_at
- updated_at

Ketentuan:

- watchlist_item_id: BIGINT, Primary Key, Identity.
- user_id: Foreign Key.
- anime_id: Foreign Key.
- UNIQUE(user_id, anime_id).

Status tontonan:

- PLAN_TO_WATCH
- WATCHING
- COMPLETED

Status default PLAN_TO_WATCH.

### 6.7. Relasi Database

- Genre 1:N Anime.
- Studio 1:N Anime, studio opsional pada Anime.
- User M:N Anime melalui reviews.
- User M:N Anime melalui watchlist_items.

### 6.8. Foreign Key dan Integritas Data

- anime.genre_id -> genres.genre_id: ON DELETE RESTRICT.
- anime.studio_id -> studios.studio_id: ON DELETE RESTRICT.
- reviews.user_id -> users.user_id: ON DELETE CASCADE.
- reviews.anime_id -> anime.anime_id: ON DELETE CASCADE.
- watchlist_items.user_id -> users.user_id: ON DELETE CASCADE.
- watchlist_items.anime_id -> anime.anime_id: ON DELETE CASCADE.

Gunakan:

- BIGINT GENERATED BY DEFAULT AS IDENTITY untuk PK otomatis.
- TIMESTAMPTZ untuk timestamp.
- DEFAULT CURRENT_TIMESTAMP untuk timestamp.
- Perbarui updated_at saat data diubah.
- UNIQUE dan CHECK constraint sesuai Kamus Data SRS.
- Query PostgreSQL terparameterisasi.
- Transaksi untuk operasi yang membutuhkan konsistensi data.

ID BIGINT dikirim sebagai string JSON agar presisinya terjaga.

Jangan menghapus database atau tabel yang telah dibuat.
Gunakan migration SQL yang aman jika diperlukan penyesuaian schema.

## 7. Authentication dan Security

### Registrasi

- Nama, email, dan password wajib diisi.
- Nama maksimal 100 karakter.
- Validasi nama agar tidak berisi angka atau karakter tidak wajar.
- Tetap izinkan nama yang sah, termasuk spasi, tanda hubung,
  apostrof, dan huruf Unicode yang relevan.
- Email wajib valid.
- Email dinormalisasi menjadi huruf kecil.
- Email maksimal 150 karakter.
- Email tidak boleh duplikat.
- Password minimal 8 karakter.
- Password maksimal 72 byte untuk kompatibilitas bcrypt.
- Password wajib di-hash menggunakan bcrypt.
- Registrasi publik selalu menghasilkan role USER.
- Registrasi publik selalu menghasilkan akun aktif.
- Abaikan manipulasi role dari request publik.

### Login

- Verifikasi email dan password.
- Gunakan bcrypt.compare.
- Tolak akun yang tidak aktif.
- Terbitkan JWT Access Token dan Refresh Token.
- Access Token berlaku 15 menit.
- Refresh Token berlaku 7 hari.
- Gunakan secret terpisah untuk kedua token.
- Gunakan jti acak agar token memiliki identitas unik.
- Hanya satu sesi refresh aktif per akun.
- Login baru menggantikan hash refresh token sebelumnya.
- Simpan hash SHA-256 refresh token, bukan token asli.

### Refresh Token

- Validasi signature, expiry, dan tipe token.
- Periksa akun masih tersedia dan aktif.
- Periksa hash refresh token sesuai data PostgreSQL.
- Terbitkan Access Token baru jika valid.
- Pertahankan mekanisme rotasi Refresh Token yang sudah dibuat
  apabila kompatibel dengan kontrak API dan SRS.
- Jika menggunakan rotasi, token lama harus ditolak.
- Tangani refresh simultan secara aman.

### Logout

- Validasi Refresh Token.
- Cabut hash token yang sesuai di PostgreSQL.
- Refresh Token yang telah dicabut tidak boleh digunakan kembali.
- Access Token lama dapat berlaku sampai kedaluwarsa,
  maksimal 15 menit, sesuai SRS.
- Akun nonaktif tetap ditolak pada endpoint terlindungi.
- Android wajib menghapus sesi lokal setelah logout.

### Middleware

- Validasi Authorization: Bearer token.
- Periksa signature, expiry, dan tipe Access Token.
- Ambil data akun terkini dari PostgreSQL.
- Periksa status aktif.
- Periksa role terkini.
- Periksa kepemilikan resource.
- Jangan mempercayai role atau user_id yang dikirim client.

### Keamanan Tambahan

- Jangan menyimpan secret di source code.
- Jangan memasukkan .env ke GitHub.
- .env.example hanya berisi placeholder.
- Jangan mencetak token, password, atau secret di log.
- Jangan menampilkan password_hash dan refresh_token_hash
  pada respons API.
- Jangan memasukkan kredensial ke README atau screenshot publik.
- Gunakan HTTPS pada deployment.
- Tangani risiko SQL injection dan mass assignment.
- Periksa dependency vulnerabilities tanpa upgrade paksa
  yang berpotensi merusak project.

Akun ADMIN awal dibuat menggunakan admin seeder.
Password seeder berasal dari environment variable.

## 8. Aturan Bisnis Modul Anime

- Hanya ADMIN dapat menambah, mengubah, dan menghapus anime.
- Kedua role dapat melihat katalog setelah login.
- Judul, genre, dan status tayang wajib.
- Sinopsis, tahun, studio, dan poster opsional.
- Genre wajib tersedia di PostgreSQL.
- Studio wajib tersedia jika dipilih.
- Setiap anime hanya memiliki satu genre utama.
- Pencarian judul menggunakan pencocokan case-insensitive.
- Filter menggunakan genre_id.
- Pencarian dan filter dapat dikombinasikan.
- Detail anime menampilkan informasi genre dan studio.
- Rating rata-rata dihitung dari review ACTIVE saja.
- Jika belum ada review ACTIVE, tampilkan "Belum ada rating".
- Penghapusan anime menghapus review dan watchlist terkait.

## 9. Aturan Bisnis Modul Genre

- Hanya ADMIN dapat melakukan perubahan data genre.
- Nama genre wajib dan unik.
- Deskripsi bersifat opsional.
- Pencarian nama tidak peka huruf besar/kecil.
- Genre yang masih digunakan anime tidak boleh dihapus.
- Kedua role dapat membaca genre sebagai referensi katalog.

## 10. Aturan Bisnis Rating dan Review

- Rating wajib berupa bilangan bulat 1 sampai 10.
- Teks review opsional.
- Satu review per akun per anime.
- Duplikasi review ditolak dengan HTTP 409.
- Identitas pembuat review berasal dari akun terautentikasi.
- USER dan ADMIN dapat mengelola review pribadi.
- Konteks pribadi hanya boleh mengubah atau menghapus
  review milik akun sendiri.
- ADMIN dapat mengelola review pengguna lain melalui
  konteks pengelolaan Admin.
- Hanya ADMIN melalui konteks admin dapat mengubah
  status moderasi ACTIVE atau HIDDEN.
- Review HIDDEN tidak tampil pada katalog publik.
- Review HIDDEN tidak dihitung dalam rata-rata rating.
- Pemilik tetap dapat melihat review pribadinya yang HIDDEN.
- ADMIN dapat melihat seluruh review termasuk HIDDEN.
- Pencarian review admin berdasarkan teks, nama, atau judul anime.

## 11. Aturan Bisnis Watchlist

- USER dan ADMIN dapat mengelola watchlist pribadi.
- Identitas pemilik berasal dari akun terautentikasi.
- Satu anime hanya boleh ditambahkan satu kali per akun.
- Duplikasi ditolak dengan HTTP 409.
- Status harus sesuai tiga nilai pada database.
- Pencarian berdasarkan judul anime.
- Akses pribadi tidak boleh membaca atau mengubah watchlist akun lain.
- ADMIN dapat mengelola watchlist pengguna lain melalui konteks admin.
- Validasi target akun, anime, dan item watchlist.
- Data hasil query harus menyediakan informasi judul,
  genre, dan status untuk kebutuhan ekspor PDF.

## 12. Aturan Bisnis Akun Pengguna

- ADMIN dapat membuat, membaca, mencari, mengubah,
  menonaktifkan dan menghapus akun pengguna.
- Validasi nama, email, password, role, dan status akun.
- Password baru wajib di-hash dengan bcrypt.
- Password opsional pada pengubahan akun.
- Email harus unik dan dinormalisasi.
- ADMIN tidak boleh menghapus, menonaktifkan,
  atau menurunkan role akun sendiri.
- Akun nonaktif tidak boleh login, refresh token,
  atau mengakses endpoint terlindungi.
- Cabut hash refresh token ketika akun dinonaktifkan.
- Penghapusan akun menghapus review dan watchlist terkait.
- Profil pribadi hanya dapat dilihat sesuai SRS.
- Jangan menambahkan fitur edit profil pribadi di luar SRS.

## 13. Upload Poster Anime

Gunakan Multer dan penyimpanan file backend.

Ketentuan:

- Hanya ADMIN yang dapat mengunggah poster.
- Format JPEG, PNG, dan WebP.
- Ukuran maksimum 5 MB.
- Validasi MIME type, ekstensi, dan isi file.
- Gunakan nama file unik dan aman.
- Lindungi dari path traversal.
- Simpan file di folder uploads.
- Simpan path relatif /uploads/ pada PostgreSQL.
- Jangan menyimpan binary poster di PostgreSQL.
- Siapkan file baru sebelum menyimpan perubahan database.
- Hapus poster lama hanya setelah transaksi database berhasil.
- Jika penyimpanan gagal, bersihkan file baru yang tidak terpakai.
- Jika pembersihan file gagal, tangani dan laporkan secara aman.

## 14. Ekspor dan Penyimpanan PDF

PDF dibuat di Android, bukan di backend.

Isi PDF:

- Judul KuriReview.
- Tanggal ekspor.
- Judul anime.
- Genre anime.
- Status tontonan.

Ketentuan:

- USER hanya dapat mengekspor watchlist sendiri.
- ADMIN dapat mengekspor watchlist sendiri atau pengguna lain.
- Backend wajib memvalidasi akses terhadap data watchlist.
- Watchlist kosong tidak dapat diekspor.
- Gunakan PdfDocument.
- Tambahkan halaman baru jika data tidak muat.
- Gunakan ACTION_CREATE_DOCUMENT untuk menyimpan PDF.
- Gunakan ACTION_OPEN_DOCUMENT untuk memilih PDF.
- Gunakan ACTION_VIEW untuk membuka PDF.
- Gunakan MIME application/pdf.
- Tangani kegagalan dan pembatalan tanpa crash.
- PDF baru dianggap berhasil diekspor setelah disimpan.
- Tidak perlu membuat tabel database untuk PDF.
- Tidak perlu membuat endpoint generator PDF.
- PDF lokal dapat dibuka tanpa koneksi internet.

## 15. Kontrak REST API Berdasarkan SRS

### Authentication

POST /api/auth/register
POST /api/auth/login
POST /api/auth/refresh
POST /api/auth/logout
GET /api/users/me

Endpoint /api/auth/me sudah tersedia pada project sebelumnya.
Pertahankan kompatibilitasnya dan sediakan /api/users/me
sesuai kontrak SRS.

### Anime

GET /api/anime?search=&genreId=
GET /api/anime/:id
POST /api/admin/anime
PUT /api/admin/anime/:id
DELETE /api/admin/anime/:id
POST /api/admin/anime/:id/poster

### Genre

GET /api/genres?search=
POST /api/admin/genres
PUT /api/admin/genres/:id
DELETE /api/admin/genres/:id

### Studio

GET /api/studios

Endpoint studio digunakan ADMIN untuk mengambil data referensi.

### Rating dan Review

GET /api/anime/:id/reviews?search=
POST /api/anime/:id/reviews
GET /api/reviews/me?search=
PUT /api/reviews/:id
DELETE /api/reviews/:id
GET /api/admin/reviews?search=

Gunakan scope=admin untuk konteks pengelolaan admin
pada operasi PUT dan DELETE yang relevan.

Scope admin wajib diverifikasi menggunakan middleware role.

### Watchlist

GET /api/watchlist?search=
POST /api/watchlist/items
PUT /api/watchlist/items/:id
DELETE /api/watchlist/items/:id
GET /api/admin/watchlists?userId=&search=
POST /api/admin/users/:userId/watchlist/items

Gunakan scope=admin untuk operasi PUT dan DELETE
dalam konteks pengelolaan watchlist pengguna oleh ADMIN.

### Manajemen Pengguna

GET /api/admin/users?search=
POST /api/admin/users
PUT /api/admin/users/:id
DELETE /api/admin/users/:id

### Health Check

Pertahankan endpoint yang sudah dibuat:

GET /
GET /api/health
GET /api/health/database

Jika diperlukan endpoint detail untuk memenuhi CRUDS,
tambahkan secara konsisten setelah memeriksa kontrak SRS.

Jangan mengubah endpoint yang sudah bekerja secara sembarangan.

## 16. Standar HTTP Response

Gunakan HTTP status yang sesuai:

- 200 OK: request berhasil.
- 201 Created: data berhasil dibuat.
- 400 Bad Request: input tidak valid.
- 401 Unauthorized: token atau kredensial tidak valid.
- 403 Forbidden: akses ditolak.
- 404 Not Found: data atau endpoint tidak ditemukan.
- 409 Conflict: duplikasi atau konflik data.
- 500 Internal Server Error: kesalahan server.

Pertahankan format respons JSON yang sudah digunakan project.

Gunakan struktur yang konsisten, misalnya:

{
  "success": true,
  "message": "Data berhasil ditampilkan",
  "data": {}
}

Jangan mengirim stack trace atau detail internal database
kepada client.

Gunakan pesan yang jelas dan mudah dipahami.

## 17. Struktur Backend

Pertahankan struktur modular yang tersedia:

backend/
  config/
  controllers/
  database/
  middleware/
  models/
  routes/
  seeders/
  services/
  uploads/
  utils/
  app.js
  server.js
  package.json
  .env.example
  .gitignore
  AGENTS.md
  README.md

Tanggung jawab:

- config: konfigurasi database dan aplikasi.
- models: query dan akses PostgreSQL.
- services: validasi dan business logic.
- controllers: penanganan request dan response.
- routes: definisi endpoint.
- middleware: authentication, authorization, dan upload.
- utils: fungsi pendukung.
- seeders: data awal.
- database: schema dan migration.
- uploads: penyimpanan poster.

Jangan memasukkan semua logika ke app.js atau server.js.

## 18. Kondisi Project Sebelumnya

Berdasarkan progres pengembangan yang telah dilaporkan:

- Struktur backend sudah dibuat.
- Dependencies sudah terpasang.
- Driver MySQL sudah diganti dengan pg.
- Database PostgreSQL sudah dibuat.
- Enam tabel database sudah dibuat.
- database/schema.sql sudah tersedia.
- Konfigurasi environment sudah tersedia.
- Koneksi PostgreSQL berhasil diuji.
- Server berjalan pada port 5000.
- Health Check server dan database sudah dibuat.
- JWT Utility sudah dibuat.
- User Model sudah dibuat.
- Auth Service sudah dibuat.
- Auth Controller sudah dibuat.
- Authentication Middleware sudah dibuat.
- Role Authorization Middleware sudah dibuat.
- Auth Routes sudah dibuat.
- Auth Routes sudah diintegrasikan ke app.js.
- Admin Seeder sudah dibuat.
- Registrasi USER sudah diuji melalui Postman.
- Validasi registrasi sudah diuji.
- Login USER dan ADMIN sudah diuji.
- GET /api/auth/me sudah diuji.
- Token kosong dan token tidak valid sudah diuji.
- Penolakan login akun nonaktif sudah diuji.

Periksa kondisi repository secara langsung.
Jangan mengasumsikan seluruh laporan progres masih sesuai
dengan kondisi file terbaru.

Jangan membuat ulang fitur yang tersedia dan bekerja.

## 19. Urutan Pengerjaan Backend

Tahap 1 — Audit project yang tersedia.

Tahap 2 — Penyelesaian authentication:

- Validasi akun nonaktif pada middleware.
- Validasi refresh token.
- Pengujian refresh token lama.
- Pengujian logout.
- Verifikasi pencabutan hash refresh token.
- Penyesuaian endpoint profil dengan SRS.

Tahap 3 — CRUDS Genre.

Tahap 4 — Studio Model, Seeder dan API referensi.

Tahap 5 — CRUDS Anime, katalog, detail, pencarian dan filter.

Tahap 6 — Upload Poster.

Tahap 7 — CRUDS Rating dan Review pribadi dan Admin.

Tahap 8 — CRUDS Watchlist pribadi dan Admin.

Tahap 9 — CRUDS Akun Pengguna oleh Admin.

Tahap 10 — Pengujian integrasi, keamanan, dan acceptance criteria.

Lewati tahap yang benar-benar sudah tersedia dan lulus pengujian.

Jangan menyatakan seluruh backend selesai sampai fitur
yang diwajibkan SRS benar-benar diimplementasikan dan diuji.

## 20. Pedoman Android

Pengerjaan Android dilakukan setelah kontrak API backend stabil.

Gunakan:

- Kotlin.
- Jetpack Compose.
- MVVM.
- Navigation Compose.
- Retrofit.
- Repository Pattern.
- State management yang konsisten.
- Penyimpanan token privat dengan perlindungan Android Keystore.

Siapkan halaman:

- Login.
- Registrasi.
- Katalog Anime.
- Detail Anime.
- Pencarian dan Filter.
- Review Pribadi.
- Form Review.
- Watchlist Pribadi.
- Profil.
- Halaman Baca PDF.
- Halaman Menu Admin.
- Pengelolaan Anime.
- Pengelolaan Genre.
- Pengelolaan Review.
- Pengelolaan Watchlist Pengguna.
- Pengelolaan Akun Pengguna.

Setiap halaman yang mengakses API harus menangani:

- Loading state.
- Success state.
- Empty state.
- Error state.
- Session expired.
- Network failure.

Data akun yang berbeda tidak boleh tercampur.
Bersihkan data sesi dan state privat saat logout
atau pergantian akun.

Konfirmasi setiap penghapusan data melalui dialog UI.

## 21. Pengujian dan Quality Assurance

Lakukan pengujian dengan database dan server yang benar-benar berjalan.

Gunakan Postman dan automated integration tests jika memungkinkan.

Uji minimal:

- Registrasi berhasil.
- Email duplikat.
- Format email salah.
- Nama tidak valid.
- Password kurang dari 8 karakter.
- Input kosong.
- Manipulasi role registrasi.
- Login USER dan ADMIN.
- Login dengan kredensial salah.
- Login akun nonaktif.
- Akses endpoint tanpa token.
- Akses dengan token tidak valid.
- Access Token kedaluwarsa.
- Refresh Token valid dan tidak valid.
- Refresh Token lama setelah rotasi.
- Refresh Token setelah logout.
- Akses dengan token akun yang sudah dinonaktifkan.
- USER mengakses endpoint ADMIN.
- CRUDS setiap modul.
- Pencarian dan filter.
- ID tidak ditemukan.
- Duplikasi data.
- Validasi rating.
- Validasi status watchlist.
- Akses data milik akun lain.
- Moderasi review.
- Perhitungan rata-rata rating ACTIVE.
- Penghapusan genre yang masih digunakan.
- Cascade delete pada user dan anime.
- Perlindungan Admin dari penghapusan akun sendiri.
- Validasi upload poster.
- Pengujian file baru dan lama setelah update poster.

Gunakan data pengujian yang terisolasi.
Jangan menghapus data yang bukan milik pengujian.

Laporkan hasil sebagai PASS, FAIL, atau NOT TESTED.

Jangan membuat hasil pengujian atau screenshot palsu.
Jangan mengklaim 100 persen berhasil jika belum diuji.

## 22. Acceptance Criteria

Gunakan AT-01 sampai AT-15 pada SRS final.

AT-01: Registrasi, login, token dan refresh berfungsi.
AT-02: USER tidak dapat mengakses endpoint ADMIN.
AT-03: ADMIN dapat melakukan CRUDS anime dan genre.
AT-04: Katalog, pencarian dan filter genre berfungsi.
AT-05: CRUDS review pribadi berfungsi.
AT-06: USER tidak dapat mengubah review akun lain.
AT-07: CRUDS watchlist pribadi dan pengelolaan Admin berfungsi.
AT-08: PDF dibuat, disimpan lokal dan dapat dibuka kembali.
AT-09: CRUDS akun pengguna oleh ADMIN berfungsi.
AT-10: Poster dapat diunggah dan ditampilkan.
AT-11: Data utama tersimpan di PostgreSQL melalui REST API.
AT-12: Android menggunakan Compose, MVVM dan Navigation Compose.
AT-13: Moderasi review berfungsi dan HIDDEN tidak dihitung.
AT-14: Foreign Key, RESTRICT dan CASCADE bekerja sesuai SRS.
AT-15: Logout mencabut refresh token dan akun nonaktif ditolak.

AT-08 dan AT-12 belum dinyatakan selesai pada tahap backend.
Keduanya wajib diuji setelah Android diimplementasikan.

Target performa lokal sesuai SRS:
daftar dan pencarian maksimal 3 detik pada 100 data anime
dengan satu klien.

Ini adalah target pengujian, bukan hasil yang sudah tercapai.

## 23. Git dan Version Control

Repository:

https://github.com/resyaglamoda/0091_KuriReview

Branch:

- backend: pengembangan REST API.
- main: pengembangan Android.

Aturan:

- Periksa git status sebelum melakukan perubahan.
- Pastikan berada pada branch yang tepat.
- Jangan menghapus pekerjaan pengguna.
- Jangan melakukan git reset --hard atau force push.
- Jangan mengubah riwayat commit yang sudah tersedia.
- Jangan memasukkan .env, node_modules, atau kredensial ke GitHub.
- Jangan membuat commit kosong atau commit palsu.
- Target minimal 30 commit nyata sesuai SRS dan pedoman PAM.
- Buat commit berdasarkan perubahan fitur yang bermakna.
- Jalankan pengujian sebelum commit.
- Perlihatkan daftar perubahan dan hasil pengujian.
- Minta persetujuan sebelum melakukan push ke GitHub.

Contoh pesan commit:

Implement PostgreSQL genre model
Implement genre management service
Implement genre REST API routes
Add anime catalog search and genre filter
Implement anime poster upload
Add review ownership validation
Implement watchlist management
Add admin user management API
Add authentication integration tests
Update backend API documentation

## 24. Dokumentasi README

Pertahankan informasi project yang sudah tersedia.

Tambahkan secara bertahap:

- Laporan progres mingguan berdasarkan tanggal sebenarnya.
- Struktur database.
- Daftar endpoint.
- Panduan instalasi.
- Panduan konfigurasi environment.
- Panduan menjalankan server.
- Bukti pengujian Postman.
- Ringkasan hasil pengujian.
- Status fitur.

Gunakan screenshot asli dari pengujian.
Jangan menciptakan tautan gambar yang belum tersedia.
Samarkan token, secret, password, dan data sensitif.

Jangan menghapus dokumentasi progres sebelumnya.

## 25. Cara Kerja AI Agent

Pada setiap tahap:

1. Baca AGENTS.md.
2. Periksa file yang sudah tersedia.
3. Periksa status Git.
4. Bandingkan implementasi dengan SRS.
5. Identifikasi bagian yang belum selesai.
6. Buat perubahan yang diperlukan saja.
7. Jalankan pengujian nyata.
8. Perbaiki error.
9. Laporkan hasil pengujian secara jujur.
10. Dokumentasikan perubahan.
11. Siapkan commit yang sesuai.
12. Lanjutkan ke tahap berikutnya setelah tahap saat ini stabil.

Jangan berhenti hanya pada penulisan kode.
Pastikan kode terintegrasi dan dapat dijalankan.

Jika terjadi kendala pada database, koneksi, dependency,
atau environment, identifikasi penyebab sebelum mengubah kode.

Jangan merusak fitur yang sudah berjalan.
Jangan menyelesaikan masalah dengan menonaktifkan validasi
atau pemeriksaan keamanan.

Gunakan bahasa Indonesia untuk laporan dan penjelasan,
serta bahasa Inggris untuk nama variabel, fungsi, dan commit.
