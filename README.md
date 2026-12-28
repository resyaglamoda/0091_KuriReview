
# 🎬 KuriReview — Aplikasi Katalog, Rating, dan Review Anime

**Project Akhir Pengembangan Aplikasi Mobile (PAM) 2026**

## 📌 1. Informasi Project

| Keterangan | Informasi |
|---|---|
| Nama | Resya Glamoda Suhendri |
| NIM | 20240140091 |
| Tema | Hiburan |
| Nama Aplikasi | KuriReview |
| Platform | Android |
| Bahasa Pemrograman | Kotlin, JavaScript |
| UI Framework | Jetpack Compose |
| Arsitektur | MVVM |
| Backend | Node.js dan Express.js |
| Database | PostgreSQL |
| API | REST API |
| Autentikasi | JWT Access Token dan Refresh Token |

## 📖 2. Deskripsi Aplikasi

KuriReview adalah aplikasi Android yang digunakan untuk mencari informasi anime, memberikan rating dan review, serta mengelola daftar anime yang ingin ditonton melalui fitur Watchlist.

Aplikasi ini dikembangkan menggunakan Kotlin dan Jetpack Compose dengan arsitektur MVVM. Seluruh data utama disimpan dalam database PostgreSQL dan diakses melalui REST API berbasis Node.js dan Express.js.

KuriReview memiliki dua hak akses, yaitu **ADMIN** dan **USER**.

**ADMIN** bertugas mengelola data anime, genre, akun pengguna, moderasi review, watchlist pengguna, serta poster anime.

**USER** dapat mencari anime, melihat detail anime, memberikan rating dan review, mengelola watchlist pribadi, serta mengekspor watchlist menjadi PDF.

Data pribadi seperti My Reviews dan Watchlist dibatasi berdasarkan identitas akun yang sedang login.

## 🛠️ 3. Teknologi yang Digunakan

### Android
- Kotlin
- Jetpack Compose
- Material Design 3
- MVVM
- Navigation Compose
- Retrofit
- Coil
- Kotlin Coroutines

### Backend
- Node.js
- Express.js
- REST API
- PostgreSQL
- JWT Authentication
- Bcrypt
- JSON

### Penyimpanan File
- Android PdfDocument
- Storage Access Framework
- Upload poster JPEG, PNG, dan WebP

## 🔐 4. Hak Akses Pengguna

| Fitur | ADMIN | USER |
|---|:---:|:---:|
| Login dan Logout | ✅ | ✅ |
| Melihat profil | ✅ | ✅ |
| Melihat katalog anime | ✅ | ✅ |
| Mencari dan memfilter anime | ✅ | ✅ |
| Melihat detail anime | ✅ | ✅ |
| Rating dan review pribadi | ✅ | ✅ |
| Watchlist pribadi | ✅ | ✅ |
| Ekspor dan baca PDF | ✅ | ✅ |
| Mengelola anime | ✅ | ❌ |
| Mengelola genre | ✅ | ❌ |
| Mengelola akun pengguna | ✅ | ❌ |
| Moderasi review | ✅ | ❌ |
| Mengelola watchlist pengguna lain | ✅ | ❌ |
| Mengunggah dan menghapus poster | ✅ | ❌ |
| Melihat referensi studio | ✅ | ✅ |

## 📈 5. Laporan Progres Mingguan

Progres pengembangan KuriReview dicatat berdasarkan aktivitas yang dilakukan selama pengerjaan Project Akhir PAM 2026.

### 📅 Pertemuan 9 — 9 November 2026

**Perencanaan Project**

- Menentukan tema aplikasi yaitu Hiburan.
- Menentukan judul KuriReview.
- Menyusun konsep awal aplikasi katalog, rating, dan review anime.
- Mengidentifikasi fitur utama yang diperlukan.

### 📅 Pertemuan 10 — 19 November 2026

**Penyusunan SRS**

- Menyusun dokumen Software Requirements Specification.
- Menentukan hak akses ADMIN dan USER.
- Merancang fitur aplikasi.
- Menyusun kebutuhan database.
- Membuat rancangan use case dan alur sistem.

### 📅 Pertemuan 11 — 26 November 2026

**Persiapan Backend**

- Membuat struktur project Node.js dan Express.js.
- Menginstal dependencies backend.
- Menyiapkan konfigurasi REST API.
- Membuat struktur folder controllers, models, routes, services, dan middleware.

### 📅 Pertemuan 12 — 12 Desember 2026

**Implementasi Database dan Authentication**

- Menggunakan PostgreSQL sebagai database.
- Membuat tabel dan relasi database.
- Mengonfigurasi koneksi database.
- Membuat JWT Access Token dan Refresh Token.
- Mengimplementasikan Register, Login, Refresh Token, dan Logout.
- Mengimplementasikan password hashing menggunakan Bcrypt.
- Melakukan pengujian koneksi database dan server.

### 📅 Pertemuan 13 — 16 Desember 2026

**Authorization dan Pengujian Authentication**

- Membuat Role Middleware ADMIN dan USER.
- Mengimplementasikan proteksi endpoint menggunakan JWT.
- Membuat Admin Seeder.
- Menguji Login ADMIN dan USER.
- Menguji validasi nama, email, dan password.
- Menguji penolakan email duplikat.
- Menguji pembatasan akses berdasarkan role.
- Melakukan pengujian Authentication menggunakan Postman.

### 📅 Pertemuan 14 — 23 Desember 2026

**Implementasi Fitur Backend**

- Mengimplementasikan CRUDS Anime.
- Mengimplementasikan CRUDS Genre.
- Mengimplementasikan CRUDS Review.
- Mengimplementasikan CRUDS Watchlist.
- Mengimplementasikan manajemen akun pengguna.
- Membuat referensi Studio.
- Mengimplementasikan upload dan penghapusan poster.
- Membuat fitur moderasi review.
- Melakukan pengujian endpoint REST API.
- Melakukan audit backend dan keamanan.
- Menyesuaikan implementasi dengan SRS KuriReview.

### 📅 Pertemuan 15 — 27–28 Desember 2026

**Pengembangan Aplikasi Android**

- Mengintegrasikan aplikasi Android dengan REST API.
- Mengimplementasikan Login dan Register.
- Membuat navigasi menggunakan Navigation Compose.
- Mengimplementasikan dashboard ADMIN dan USER.
- Membuat katalog dan detail anime.
- Mengimplementasikan pencarian dan filter anime.
- Membuat fitur Rating dan Review.
- Membuat fitur Watchlist.
- Mengimplementasikan CRUDS ADMIN.
- Mengimplementasikan upload poster.
- Membuat fitur ekspor, simpan, dan baca PDF.
- Mengintegrasikan ViewModel dan Repository.

### 📅 Pertemuan 16 — 28 Desember 2026

**Pengujian dan Finalisasi Project**

- Melakukan pengujian seluruh fitur ADMIN.
- Melakukan pengujian seluruh fitur USER.
- Menguji operasi Create, Read, Update, Delete, dan Search.
- Menambahkan validasi teks review.
- Menguji fitur ekspor dan baca PDF.
- Menguji moderasi review.
- Merapikan struktur project Android dan backend.
- Menjalankan build Android dengan hasil berhasil.
- Melakukan commit dan push source code ke GitHub.
- Menyiapkan dokumentasi README dan screenshot pengujian.

> Catatan: Tanggal di atas merupakan tanggal aktivitas pengembangan. Nomor pertemuan dapat disesuaikan dengan jadwal resmi perkuliahan.

## 📱 6. Dokumentasi Hasil Running Aplikasi

Dokumentasi berikut menjelaskan alur penggunaan aplikasi KuriReview berdasarkan hak akses ADMIN dan USER.

Klik bagian di bawah untuk melihat screenshot setiap fitur.

---

<details>
<summary><b>👑 ADMIN — Dokumentasi Hasil Running dan Pengujian</b></summary>

### 1. Tampilan Awal Aplikasi

Saat aplikasi pertama kali dijalankan, sistem menampilkan Splash Screen sebagai halaman pembuka sebelum pengguna masuk ke proses autentikasi.

<img width="290" src="https://github.com/user-attachments/assets/a7174517-8327-45a7-b251-b3bd18e9efb4" />

### 2. Login ADMIN

ADMIN memasukkan email dan password yang telah terdaftar. Sistem melakukan autentikasi melalui REST API dan memeriksa hak akses pengguna.

Jika berhasil, ADMIN diarahkan ke dashboard khusus administrator.

<img width="290" src="https://github.com/user-attachments/assets/f9cc1992-c4cf-4752-9bf7-28cc898e4a49" />

### 3. Dashboard ADMIN

Dashboard merupakan halaman utama administrator yang menyediakan menu pengelolaan Anime, Genre, Studio, Users, Review, dan Watchlist.

<img width="290" src="https://github.com/user-attachments/assets/475f6c5e-0656-4f6c-adc2-e67dc92a6013" />

### 4. Kelola Anime

ADMIN dapat melihat daftar seluruh anime yang tersimpan dalam database.

Menu ini menyediakan operasi tambah, lihat, cari, edit, dan hapus anime.

<img width="290" src="https://github.com/user-attachments/assets/f8fb7931-6611-4d66-93a5-cdabd9500d14" />

### 5. Edit Anime

ADMIN dapat mengubah informasi anime seperti judul, sinopsis, genre, studio, tahun rilis, dan status penayangan.

Perubahan disimpan melalui REST API dan diperbarui pada database PostgreSQL.

<img width="290" src="https://github.com/user-attachments/assets/e9784987-e11c-40c4-874f-700c2d735be5" />

### 6. Upload dan Update Poster Anime

ADMIN dapat memilih gambar dari penyimpanan perangkat untuk dijadikan poster anime.

Poster yang berhasil diunggah akan ditampilkan pada katalog dan halaman detail anime.

<img width="290" src="https://github.com/user-attachments/assets/4cc61e4d-41e3-437a-bb59-a7d3db664995" />

<img width="290" src="https://github.com/user-attachments/assets/4b3bbc8b-d928-4653-8bc3-ceaaba1782b2" />

### 7. Hapus Anime

ADMIN dapat menghapus anime yang tidak diperlukan dari database melalui fitur Delete.

<img width="290" src="https://github.com/user-attachments/assets/ecc521f1-2310-47fe-bc50-0f0a1eef0be4" />

### 8. Hapus Poster Anime

ADMIN dapat menghapus poster anime tanpa harus menghapus data anime tersebut.

<img width="290" src="https://github.com/user-attachments/assets/56d477df-eaef-4521-96dc-cecf795b7707" />

### 9. Tambah Anime

ADMIN mengisi form tambah anime, kemudian menyimpan data baru ke database menggunakan REST API.

<img width="290" src="https://github.com/user-attachments/assets/85ae2436-4efd-43f5-8eb5-a36f32efef05" />

### 10. Cari Anime

Fitur Search memungkinkan ADMIN menemukan anime berdasarkan judul tanpa harus mencari satu per satu.

<img width="290" src="https://github.com/user-attachments/assets/53cd88cd-5afb-4d5a-a105-4b65f3c6e21f" />

### 11. Kelola Genre

ADMIN dapat melihat dan mengelola kategori genre yang digunakan untuk mengelompokkan anime.

<img width="290" src="https://github.com/user-attachments/assets/d23e5c1c-9c65-4e36-8898-870567f1500e" />

### 12. Cari Genre

ADMIN dapat mencari genre tertentu menggunakan fitur pencarian.

<img width="290" src="https://github.com/user-attachments/assets/d0f3e5dc-8cad-414d-a193-a00d4786593f" />

### 13. Edit Genre

ADMIN dapat memperbarui informasi genre yang telah tersimpan.

<img width="290" src="https://github.com/user-attachments/assets/2e357760-272c-44e9-a6f0-c1509b635a49" />

### 14. Hapus Genre

ADMIN dapat menghapus genre yang sudah tidak diperlukan.

Genre yang masih digunakan oleh anime tidak dapat dihapus karena terdapat aturan relasi database.

<img width="290" src="https://github.com/user-attachments/assets/047b83dd-b6c3-4503-b9e2-8737f8c5e0c4" />

### 15. Tambah Genre

ADMIN dapat menambahkan genre baru untuk digunakan dalam pengelompokan anime.

<img width="290" src="https://github.com/user-attachments/assets/e6695d5c-04f8-4e3a-8629-2fbd9adb4c5d" />

### 16. Daftar Studio

Halaman Studio menampilkan daftar studio produksi anime.

Studio digunakan sebagai data referensi dan pilihan pada informasi anime, bukan sebagai modul CRUD.

<img width="290" src="https://github.com/user-attachments/assets/2d34dcda-b7ca-42be-af55-f3f91716a0b1" />

### 17. Kelola Users

ADMIN dapat melihat daftar akun pengguna yang terdaftar beserta identitas dan statusnya.

<img width="290" src="https://github.com/user-attachments/assets/0e52445b-f6d0-401b-a9f0-27fdb9ce8151" />

### 18. Cari User

ADMIN dapat mencari pengguna tertentu melalui fitur Search.

<img width="290" src="https://github.com/user-attachments/assets/c55890f6-df8e-4b5d-a767-b69472728705" />

### 19. Edit User

ADMIN dapat memperbarui informasi akun serta melakukan pengelolaan status dan hak akses sesuai aturan sistem.

<img width="290" src="https://github.com/user-attachments/assets/ffd2908a-0c80-4393-9646-e4421cde65be" />

### 20. Hapus User

ADMIN dapat menghapus akun pengguna melalui fitur manajemen pengguna.

<img width="290" src="https://github.com/user-attachments/assets/13226f43-3665-4ef1-ac92-5c1795ccc004" />

### 21. Tambah User

ADMIN dapat membuat akun pengguna baru melalui halaman pengelolaan akun.

<img width="290" src="https://github.com/user-attachments/assets/123371f9-d3b5-4ea0-96b5-c6f77da25eaa" />

### 22. Moderasi Review

ADMIN dapat melihat review yang dikirim pengguna, termasuk identitas pemilik, rating, isi komentar, dan status review.

<img width="290" src="https://github.com/user-attachments/assets/c62ce850-94d7-4832-b5e0-d6352bb69850" />

### 23. Sembunyikan dan Pulihkan Review

ADMIN dapat menyembunyikan review yang dianggap tidak sesuai dengan mengubah status ACTIVE menjadi HIDDEN.

Review yang disembunyikan tidak ditampilkan pada daftar review publik, tetapi masih tersimpan dalam database.

ADMIN juga dapat memulihkannya menjadi ACTIVE.

<img width="290" src="https://github.com/user-attachments/assets/09758233-5d7b-4128-a421-202630e6463a" />

### 24. Hapus Review

ADMIN dapat menghapus review melalui fitur moderasi jika diperlukan.

<img width="290" src="https://github.com/user-attachments/assets/64681773-093e-4be5-8519-f16fc55ee348" />

### 25. Kelola Watchlist Pengguna

ADMIN dapat melihat dan mengelola data watchlist pengguna yang tersimpan dalam database.

<img width="290" src="https://github.com/user-attachments/assets/eb6c6426-5aff-4103-9994-0e9812775cb9" />

### 26. Memilih Pengguna dan Ekspor Watchlist ke PDF

ADMIN memasukkan ID pengguna untuk mengambil watchlist pemilik tersebut.

Data watchlist kemudian dapat diekspor menjadi dokumen PDF dan disimpan ke perangkat.

<img width="290" src="https://github.com/user-attachments/assets/c03c89c4-d7c0-465d-826e-b827e4cb37bc" />

<img width="290" src="https://github.com/user-attachments/assets/97b1d720-4c65-426c-8f43-1b9ab2a28c01" />

### 27. Baca PDF Watchlist

ADMIN dapat memilih dan membuka kembali file PDF yang telah disimpan pada perangkat.

<img width="290" src="https://github.com/user-attachments/assets/ca185e4d-1e36-46ec-8a1a-36c7b254d429" />

### 28. Tambah Watchlist

ADMIN dapat menambahkan data watchlist dalam menu pengelolaan watchlist.

<img width="290" src="https://github.com/user-attachments/assets/f65b5819-037e-4576-a709-3ec78d5d0891" />

### 29. Hapus Watchlist

ADMIN dapat menghapus item watchlist dalam konteks pengelolaan data pengguna.

<img width="290" src="https://github.com/user-attachments/assets/df48c27e-3cdd-4356-9224-149af0618c29" />

### 30. Cari Watchlist

ADMIN dapat mencari data watchlist untuk mempermudah proses pengelolaan.

<img width="290" src="https://github.com/user-attachments/assets/12a49cc0-8806-4c30-9699-72c99a5bce80" />

### 31. Logout ADMIN

Setelah selesai melakukan pengelolaan, ADMIN dapat logout untuk mengakhiri sesi dan kembali ke halaman Login.

<img width="290" src="https://github.com/user-attachments/assets/5f623395-4788-40aa-bac9-364d5b74edec" />

</details>

---

<details>
<summary><b>👤 USER — Dokumentasi Hasil Running dan Pengujian</b></summary>

### 1. Register Akun

Pengguna baru membuat akun dengan memasukkan nama, email, dan password.

Sistem melakukan validasi input sebelum menyimpan akun pada database.

<img width="290" src="https://github.com/user-attachments/assets/307b0bad-2587-4987-8ef8-a233539cc6a1" />

### 2. Login USER

Setelah registrasi, pengguna dapat login menggunakan email dan password.

Sistem melakukan autentikasi JWT dan mengarahkan pengguna ke halaman utama USER.

<img width="290" src="https://github.com/user-attachments/assets/d5f77d26-a587-4dae-af8b-e1f16529ee9c" />

### 3. Dashboard USER

Dashboard USER merupakan halaman utama untuk mengakses katalog anime, My Reviews, Watchlist, dan profil pribadi.

<img width="290" src="https://github.com/user-attachments/assets/15b42d4d-4df6-499a-b955-f7a7001f3937" />

### 4. Cari Anime

Pengguna dapat mencari anime berdasarkan judul menggunakan fitur Search.

<img width="290" src="https://github.com/user-attachments/assets/0940b71f-529b-49ff-9020-58bdf6b489bf" />

### 5. Filter Anime Berdasarkan Genre

Pengguna dapat memilih genre tertentu untuk menampilkan anime sesuai kategori yang diinginkan.

<img width="290" src="https://github.com/user-attachments/assets/9f2a7beb-0b4a-4a9f-8309-abd2e4aba63c" />

### 6. Detail Anime

Ketika pengguna memilih anime, aplikasi menampilkan informasi seperti judul, poster, sinopsis, genre, studio, dan informasi lainnya.

<img width="290" src="https://github.com/user-attachments/assets/fda25a7e-abb8-4e4f-a920-90e08173e558" />

### 7. Rating dan Review Anime

Pengguna dapat memberikan rating dengan nilai 1 sampai 10 dan menulis review mengenai anime yang dipilih.

Komentar bersifat opsional, tetapi jika diisi akan melalui proses validasi.

Setiap pengguna hanya dapat memberikan satu review untuk satu anime.

<img width="290" src="https://github.com/user-attachments/assets/23971c8b-aab9-4c17-9d67-93ca5debd0be" />

### 8. Tambah Anime ke Watchlist

Pengguna dapat menyimpan anime ke dalam watchlist pribadi untuk mencatat anime yang ingin atau sedang ditonton.

<img width="290" src="https://github.com/user-attachments/assets/302caaa5-e141-4c97-b55b-85ba9d94eb5f" />

### 9. Watchlist Pribadi

Halaman Watchlist menampilkan anime yang telah disimpan oleh akun pengguna.

Watchlist mempunyai tiga status:
- PLAN_TO_WATCH
- WATCHING
- COMPLETED

Data watchlist setiap akun dipisahkan berdasarkan identitas pengguna.

<img width="290" src="https://github.com/user-attachments/assets/65f048cb-c079-41bb-8a7d-8e712d086570" />

### 10. Hapus Watchlist

Pengguna dapat menghapus anime yang tidak ingin lagi disimpan dalam watchlist.

<img width="290" src="https://github.com/user-attachments/assets/b3e25df0-4a80-4fe5-8cf2-6735ae6115f6" />

### 11. Ekspor Watchlist ke PDF

Pengguna dapat mengekspor data watchlist pribadi menjadi file PDF.

Dokumen dibuat menggunakan Android PdfDocument dan disimpan secara lokal ke perangkat.

<img width="290" src="https://github.com/user-attachments/assets/75024d21-b7bf-45cd-ae42-34c43af494c3" />

### 12. Buka dan Baca PDF

Pengguna dapat memilih file PDF yang telah disimpan dan membukanya menggunakan aplikasi pembaca PDF.

<img width="290" src="https://github.com/user-attachments/assets/f11b035b-ec1f-4d93-ba64-b07508d98a2f" />

<img width="290" src="https://github.com/user-attachments/assets/805d092f-2f00-4b30-8a96-c2d4a997a311" />

### 13. My Reviews

Halaman My Reviews menampilkan seluruh rating dan review yang dibuat oleh akun yang sedang login.

Review milik pengguna lain tidak dimasukkan ke daftar review pribadi.

<img width="290" src="https://github.com/user-attachments/assets/889752b6-4496-4b88-a1d9-7bfcde9a80bd" />

### 14. Edit Review

Pengguna dapat memperbarui rating atau isi komentar pada review miliknya sendiri.

<img width="290" src="https://github.com/user-attachments/assets/c41a1ce5-20c7-4ce2-9fa8-1597ab08f860" />

### 15. Hapus Review

Pengguna dapat menghapus review miliknya sendiri melalui menu My Reviews.

<img width="290" src="https://github.com/user-attachments/assets/15b45d49-3bc1-442d-a777-cde73f76d3ba" />

### 16. Profil dan Logout

Pengguna dapat melihat informasi akun pribadi, seperti nama, email, dan role.

Fitur Logout digunakan untuk mengakhiri sesi dan kembali ke halaman Login.

<img width="290" src="https://github.com/user-attachments/assets/0bcce4f1-478f-450c-ac41-aed13b9b8da4" />

</details>

---

## ✅ 7. Validasi dan Pengujian

Aplikasi KuriReview menerapkan validasi untuk menjaga konsistensi data dan mencegah input yang tidak sesuai.

| Pengujian | Hasil yang Diharapkan |
|---|---|
| Login dengan akun valid | Berhasil masuk |
| Login dengan password salah | Ditolak |
| Registrasi email duplikat | Ditolak |
| USER mengakses fitur ADMIN | Akses ditolak |
| Rating di luar 1–10 | Ditolak |
| Review kosong dengan rating valid | Diterima |
| Review hanya angka atau simbol | Ditolak |
| Review satu huruf | Ditolak |
| Review dengan kalimat yang valid | Diterima |
| Review anime yang sama dua kali | Ditolak |
| Watchlist anime duplikat | Ditolak |
| Edit atau hapus data pengguna lain | Ditolak |
| Ekspor PDF | Berhasil membuat dokumen |
| Baca PDF | Berhasil membuka dokumen |
| Upload poster | Berhasil menampilkan poster |
| Logout | Sesi berakhir |

### Bukti Pengujian Backend

Dokumentasi pengujian backend tersedia pada branch backend:

- BACKEND_AUDIT.md
- BACKEND_TEST_RESULT.txt
- NPM_AUDIT_RESULT.txt
- POSTMAN_AUTH_RESULT.txt
- POSTMAN_MODULES_RESULT.txt

[📂 Lihat Dokumentasi Testing Backend](https://github.com/resyaglamoda/0091_KuriReview/tree/backend/docs)

## 🗂️ 8. Struktur Project

### Android

```text
app/src/main/java/com/example/kurireview/
├── data/
│   ├── local/
│   ├── model/
│   ├── remote/
│   └── repository/
├── di/
├── navigation/
├── ui/
│   ├── components/
│   ├── screens/
│   │   ├── admin/
│   │   ├── auth/
│   │   └── user/
│   └── theme/
├── viewmodel/
├── KuriReviewApplication.kt
└── MainActivity.kt
```

### Backend

```text
backend/
├── config/
├── controllers/
├── database/
├── docs/
├── middleware/
├── models/
├── routes/
├── seeders/
├── services/
├── tests/
├── uploads/
├── utils/
├── package.json
└── server.js
```

## ▶️ 9. Cara Menjalankan Aplikasi

### Menjalankan Backend

1. Siapkan Node.js dan PostgreSQL.
2. Buka source code backend.
3. Jalankan instalasi dependencies:

```bash
npm install
```

4. Konfigurasi `.env` berdasarkan `.env.example`.
5. Siapkan database PostgreSQL sesuai konfigurasi project.
6. Jalankan server:

```bash
npm run dev
```

### Menjalankan Android

1. Buka project melalui Android Studio.
2. Lakukan Gradle Sync.
3. Jalankan backend REST API.
4. Pastikan alamat server pada konfigurasi API Android sudah sesuai.
5. Jalankan aplikasi menggunakan emulator atau perangkat Android.
6. Login atau registrasi akun untuk mulai menggunakan aplikasi.

## 🔗 10. Repository GitHub

### Mobile — Android KuriReview

https://github.com/resyaglamoda/0091_KuriReview

Branch: `main`

### REST API — Backend KuriReview

Source backend saat ini:

https://github.com/resyaglamoda/0091_KuriReview/tree/backend

Repository API terpisah sesuai format pengumpulan:

https://github.com/resyaglamoda/0091_API_KuriReview.git

Link repository API terpisah ditambahkan setelah repository tersebut dibuat dan diunggah ke GitHub.

---

**KuriReview — Project Akhir Pengembangan Aplikasi Mobile 2026**

**Resya Glamoda Suhendri — 20240140091**
