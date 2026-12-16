
## 🗄️ Dokumentasi Pembuatan Database PostgreSQL

Database `kurireview_db` dibuat menggunakan PostgreSQL melalui pgAdmin 4. Database terdiri dari enam tabel yang dilengkapi dengan Primary Key, Foreign Key, UNIQUE, dan CHECK constraint sesuai rancangan database KuriReview.

### 1. Pembuatan Tabel `users`

Tabel untuk menyimpan data akun pengguna dan admin, termasuk informasi autentikasi, role, dan status akun.

<img width="100%" alt="Pembuatan tabel users" src="https://github.com/user-attachments/assets/f85e3b95-2def-4357-b532-58137dcd0354" />

### 2. Pembuatan Tabel `genres`

Tabel untuk menyimpan data genre anime.

<img width="100%" alt="Pembuatan tabel genres" src="https://github.com/user-attachments/assets/196f22f4-8632-4da6-ae5f-a3fc53767ca5" />

### 3. Pembuatan Tabel `studios`

Tabel untuk menyimpan data studio yang memproduksi anime.

<img width="100%" alt="Pembuatan tabel studios" src="https://github.com/user-attachments/assets/30ecb360-8a8a-473c-a8f4-ce60cf6f9774" />

### 4. Pembuatan Tabel `anime`

Tabel untuk menyimpan informasi anime, seperti judul, sinopsis, genre, studio, tahun rilis, status penayangan, dan poster.

<img width="100%" alt="Pembuatan tabel anime" src="https://github.com/user-attachments/assets/da31b23e-c931-45a3-a8f6-2cb1eb0af41e" />

### 5. Pembuatan Tabel `reviews`

Tabel untuk menyimpan rating dan ulasan anime yang diberikan oleh pengguna.

<img width="100%" alt="Pembuatan tabel reviews" src="https://github.com/user-attachments/assets/79f75ccf-5b7c-4e64-aaa3-8bb2109803d1" />

### 6. Pembuatan Tabel `watchlist_items`

Tabel untuk menyimpan daftar tontonan pribadi pengguna beserta status menontonnya.

<img width="100%" alt="Pembuatan tabel watchlist_items" src="https://github.com/user-attachments/assets/b8c7f75c-d619-42b8-9beb-b77d83a2c8b6" />

---

## 🔍 Verifikasi Struktur Database

### 1. Pemeriksaan Jumlah Tabel dan Kolom

Pemeriksaan dilakukan untuk memastikan seluruh tabel berhasil dibuat dan memiliki jumlah kolom sesuai rancangan database.

| No. | Nama Tabel | Jumlah Kolom |
| :---: | :--- | :---: |
| 1 | users | 9 |
| 2 | genres | 5 |
| 3 | studios | 2 |
| 4 | anime | 10 |
| 5 | reviews | 8 |
| 6 | watchlist_items | 6 |
| | **Total** | **40** |

<img width="100%" alt="Hasil pemeriksaan tabel dan jumlah kolom" src="https://github.com/user-attachments/assets/0dd268ac-9381-41b1-9a56-8cce168c63b9" />

### 2. Pemeriksaan Constraint Database

Pemeriksaan constraint dilakukan untuk memastikan keberadaan Primary Key, Foreign Key, UNIQUE, dan CHECK pada seluruh tabel database.

| Jenis Constraint | Jumlah |
| :--- | :---: |
| Primary Key | 6 |
| Foreign Key | 6 |
| UNIQUE | 5 |
| CHECK termasuk NOT NULL | 37 |
| **Total** | **54** |

<p align="center">
  <img width="32%" alt="Hasil pemeriksaan constraint bagian 1" src="https://github.com/user-attachments/assets/938b7e83-b39b-4f15-9e51-5a488424c6c9" />
  <img width="32%" alt="Hasil pemeriksaan constraint bagian 2" src="https://github.com/user-attachments/assets/c352ca98-342d-49d3-ba76-a23c9a5336c8" />
  <img width="32%" alt="Hasil pemeriksaan constraint bagian 3" src="https://github.com/user-attachments/assets/56656666-2b80-4da0-976a-62a01ce93599" />
</p>

**Hasil:** Enam tabel database berhasil dibuat dengan total 40 kolom dan 54 constraint.

---

## 🧪 Pengujian REST API Menggunakan Postman

Pengujian dilakukan untuk memastikan backend Node.js dan Express.js berjalan dengan baik serta berhasil terhubung dengan database PostgreSQL.

**Base URL:** `http://localhost:5000`

### 1. Pengujian Endpoint Utama

- **Method:** GET
- **Endpoint:** `/`
- **HTTP Status:** 200 OK
- **Hasil:** ✅ Berhasil

Endpoint ini digunakan untuk memastikan REST API KuriReview dapat diakses.

<img width="100%" alt="Pengujian endpoint utama menggunakan Postman" src="https://github.com/user-attachments/assets/88be6852-c983-495e-a836-dff6f3a91da8" />

### 2. Pengujian Health Check Server

- **Method:** GET
- **Endpoint:** `/api/health`
- **HTTP Status:** 200 OK
- **Hasil:** ✅ Berhasil

Endpoint ini digunakan untuk memastikan server backend KuriReview berjalan dengan baik.

<img width="100%" alt="Pengujian health check server menggunakan Postman" src="https://github.com/user-attachments/assets/1b708745-7d4e-4707-92b1-5d1963590f4b" />

### 3. Pengujian Health Check Database

- **Method:** GET
- **Endpoint:** `/api/health/database`
- **HTTP Status:** 200 OK
- **Hasil:** ✅ Berhasil

Endpoint ini digunakan untuk memastikan backend berhasil terhubung dengan database PostgreSQL.

<img width="100%" alt="Pengujian koneksi PostgreSQL menggunakan Postman" src="https://github.com/user-attachments/assets/c39d2fd1-983d-4c88-8583-5055676fc4b9" />

### Ringkasan Hasil Pengujian Health Check

| No. | Method | Endpoint | HTTP Status | Hasil |
| :---: | :---: | :--- | :---: | :---: |
| 1 | GET | `/` | 200 OK | ✅ Berhasil |
| 2 | GET | `/api/health` | 200 OK | ✅ Berhasil |
| 3 | GET | `/api/health/database` | 200 OK | ✅ Berhasil |

Berdasarkan hasil pengujian, seluruh endpoint Health Check dapat diakses dan koneksi antara backend dengan database PostgreSQL berhasil dilakukan.

---

## 🔐 Implementasi Autentikasi dan Otorisasi

Sistem autentikasi KuriReview menggunakan JSON Web Token (JWT) dan Bcrypt dengan dua role pengguna, yaitu ADMIN dan USER.

Access Token digunakan untuk mengakses endpoint yang dilindungi dengan masa berlaku 15 menit. Refresh Token digunakan untuk memperbarui token dengan masa berlaku 7 hari.

Password pengguna disimpan dalam bentuk hash Bcrypt, sedangkan refresh token disimpan dalam bentuk hash SHA-256 pada database PostgreSQL.

### Struktur File Autentikasi

| File | Fungsi |
| :--- | :--- |
| `utils/jwt.js` | Membuat dan memverifikasi Access Token serta Refresh Token |
| `models/user.model.js` | Mengelola data pengguna pada PostgreSQL |
| `services/auth.service.js` | Menangani logika registrasi, login, refresh token, dan logout |
| `controllers/auth.controller.js` | Menangani request dan response autentikasi |
| `middleware/auth.middleware.js` | Memvalidasi access token dan status akun |
| `middleware/role.middleware.js` | Membatasi hak akses berdasarkan role |
| `routes/auth.routes.js` | Mengatur endpoint autentikasi |
| `seeders/admin.seeder.js` | Membuat akun Admin secara terkontrol |
| `app.js` | Mengintegrasikan endpoint autentikasi dengan Express.js |

### Daftar Endpoint Autentikasi

| Method | Endpoint | Fungsi | Status Pengujian |
| :---: | :--- | :--- | :---: |
| POST | `/api/auth/register` | Registrasi pengguna baru | ✅ Teruji |
| POST | `/api/auth/login` | Login Admin dan User | ✅ Teruji |
| GET | `/api/auth/me` | Mengambil informasi akun yang sedang login | ✅ Teruji |
| POST | `/api/auth/refresh` | Memperbarui token | 🔄 Belum diuji |
| POST | `/api/auth/logout` | Mencabut refresh token | 🔄 Belum diuji |

---

## 📝 Pengujian Registrasi Pengguna

### 1. Pengujian Registrasi User

- **Method:** POST
- **Endpoint:** `/api/auth/register`
- **HTTP Status:** 201 Created
- **Hasil:** ✅ Berhasil

Pengguna berhasil melakukan registrasi dengan role USER dan status akun aktif secara otomatis.

<img width="100%" alt="Pengujian registrasi pengguna berhasil" src="https://github.com/user-attachments/assets/1b86c7fb-d62b-4667-9811-4f3e3fa56ee1" />

### 2. Verifikasi Data Pengguna di PostgreSQL

Pemeriksaan dilakukan untuk memastikan data pengguna berhasil tersimpan pada tabel users. Password memiliki awalan hash `$2b$12$` dengan panjang 60 karakter, sesuai implementasi Bcrypt dengan cost 12.

<img width="100%" alt="Verifikasi data registrasi pengguna di PostgreSQL" src="https://github.com/user-attachments/assets/98dd3f25-464e-45bb-b1db-f15ba15f9343" />

### 3. Pengujian Registrasi Email Duplikat

- **Method:** POST
- **Endpoint:** `/api/auth/register`
- **HTTP Status:** 409 Conflict
- **Hasil:** ✅ Berhasil

Sistem berhasil menolak registrasi menggunakan email yang sudah terdaftar.

**Response:** Email sudah terdaftar.

<img width="100%" alt="Pengujian validasi email duplikat" src="https://github.com/user-attachments/assets/245561c7-0050-4258-b934-d62de8ad5007" />

### 4. Pengujian Format Email Tidak Valid

- **Method:** POST
- **Endpoint:** `/api/auth/register`
- **HTTP Status:** 400 Bad Request
- **Hasil:** ✅ Berhasil

Sistem menolak registrasi ketika pengguna memasukkan format email yang tidak valid.

**Response:** Format email tidak valid.

<img width="100%" alt="Pengujian validasi format email" src="https://github.com/user-attachments/assets/3d748ae3-b650-4ff5-96b9-6f74a939cc6d" />

### 5. Pengujian Password Kurang dari 8 Karakter

- **Method:** POST
- **Endpoint:** `/api/auth/register`
- **HTTP Status:** 400 Bad Request
- **Hasil:** ✅ Berhasil

Sistem menolak password yang tidak memenuhi batas minimal 8 karakter.

**Response:** Password minimal 8 karakter dan maksimal 72 byte.

<img width="100%" alt="Pengujian validasi panjang password" src="https://github.com/user-attachments/assets/8e8709ff-7b1a-44d6-9441-97cbdf1f0990" />

### 6. Pengujian Kolom Nama Kosong

- **Method:** POST
- **Endpoint:** `/api/auth/register`
- **HTTP Status:** 400 Bad Request
- **Hasil:** ✅ Berhasil

Sistem berhasil menolak registrasi ketika kolom nama tidak diisi.

**Response:** Nama, email, dan password wajib diisi.

<img width="100%" alt="Pengujian registrasi dengan nama kosong" src="https://github.com/user-attachments/assets/ef932d0e-5e9e-4351-af2f-67f3bf884893" />

### 7. Pengujian Validasi Nama Pengguna

- **Method:** POST
- **Endpoint:** `/api/auth/register`
- **HTTP Status:** 400 Bad Request
- **Hasil:** ✅ Berhasil

Sistem berhasil menolak nama pengguna yang mengandung angka. Validasi nama hanya mengizinkan huruf, spasi, dan tanda baca nama yang sesuai.

<img width="100%" alt="Pengujian validasi nama pengguna" src="https://github.com/user-attachments/assets/ff4e1d75-ff19-4279-9696-fc93873c99f7" />

### 8. Pengujian Pencegahan Manipulasi Role Admin

- **Method:** POST
- **Endpoint:** `/api/auth/register`
- **HTTP Status:** 201 Created
- **Hasil:** ✅ Berhasil

Pengujian dilakukan dengan mengirimkan role ADMIN pada request registrasi. Sistem mengabaikan role tersebut dan tetap menetapkan role USER secara otomatis.

Dengan demikian, pengguna tidak dapat memberikan hak akses Admin kepada dirinya sendiri melalui registrasi biasa.

<img width="100%" alt="Pengujian pencegahan manipulasi role Admin" src="https://github.com/user-attachments/assets/54ea1eba-8a44-49e0-b2d4-2b79eb2eeba1" />

---

## 🔑 Pengujian Login Pengguna

### 1. Pengujian Login User

- **Method:** POST
- **Endpoint:** `/api/auth/login`
- **HTTP Status:** 200 OK
- **Hasil:** ✅ Berhasil

Pengguna berhasil melakukan login menggunakan email dan password yang telah terdaftar. Sistem menghasilkan Access Token dan Refresh Token serta menampilkan informasi akun dengan role USER.

<img width="100%" alt="Pengujian login User berhasil" src="https://github.com/user-attachments/assets/55184531-8cab-4c87-9761-094b726ae060" />

### 2. Verifikasi Refresh Token di PostgreSQL

Pemeriksaan dilakukan untuk memastikan refresh token berhasil disimpan dalam bentuk hash SHA-256 dengan panjang 64 karakter.

Akun yang sudah melakukan login memiliki refresh token hash, sedangkan akun yang belum melakukan login masih memiliki nilai NULL.

<img width="100%" alt="Verifikasi hash refresh token di PostgreSQL" src="https://github.com/user-attachments/assets/f81b61df-6127-4e36-a402-44a0d789c8f3" />

### 3. Pengujian Login dengan Password Salah

- **Method:** POST
- **Endpoint:** `/api/auth/login`
- **HTTP Status:** 401 Unauthorized
- **Hasil:** ✅ Berhasil

Sistem berhasil menolak login menggunakan password yang tidak sesuai dengan akun terdaftar.

**Response:** Email atau password salah.

<img width="100%" alt="Pengujian login dengan password salah" src="https://github.com/user-attachments/assets/863b0cb0-389b-407c-8608-abcd902c6aad" />

### 4. Pengujian Login dengan Email Tidak Terdaftar

- **Method:** POST
- **Endpoint:** `/api/auth/login`
- **HTTP Status:** 401 Unauthorized
- **Hasil:** ✅ Berhasil

Sistem berhasil menolak login menggunakan email yang belum terdaftar pada database.

**Response:** Email atau password salah.

<img width="100%" alt="Pengujian login dengan email tidak terdaftar" src="https://github.com/user-attachments/assets/eaeebf7a-1502-4869-99d4-4b1c09fe7436" />

### 5. Pengujian Login dengan Password Kosong

- **Method:** POST
- **Endpoint:** `/api/auth/login`
- **HTTP Status:** 400 Bad Request
- **Hasil:** ✅ Berhasil

Sistem menolak proses login apabila kolom password tidak diisi.

**Response:** Email dan password wajib diisi.

<img width="100%" alt="Pengujian login dengan password kosong" src="https://github.com/user-attachments/assets/a339aafb-6665-492c-a9f0-939c0b43a313" />

---

## 🛡️ Pengujian Middleware Autentikasi

### 1. Pengujian GET /me dengan Bearer Token

- **Method:** GET
- **Endpoint:** `/api/auth/me`
- **Authorization:** Bearer Token
- **HTTP Status:** 200 OK
- **Hasil:** ✅ Berhasil

Sistem berhasil memverifikasi access token dan menampilkan informasi pengguna yang sedang login berdasarkan data pada PostgreSQL.

<img width="100%" alt="Pengujian profil User menggunakan Bearer Token" src="https://github.com/user-attachments/assets/177a6400-8854-43b0-b7fc-1139f604b753" />

### 2. Pengujian GET /me Tanpa Token

- **Method:** GET
- **Endpoint:** `/api/auth/me`
- **Authorization:** No Auth
- **HTTP Status:** 401 Unauthorized
- **Hasil:** ✅ Berhasil

Sistem berhasil menolak akses terhadap endpoint yang dilindungi ketika pengguna tidak menyertakan access token.

**Response:** Access token tidak ditemukan.

<img width="100%" alt="Pengujian akses profil tanpa token" src="https://github.com/user-attachments/assets/7c392d21-ab53-4e86-b5e7-ceaa3501158e" />

### 3. Pengujian Access Token Tidak Valid

- **Method:** GET
- **Endpoint:** `/api/auth/me`
- **Authorization:** Bearer Token
- **HTTP Status:** 401 Unauthorized
- **Hasil:** ✅ Berhasil

Sistem menolak akses menggunakan access token yang tidak valid.

**Response:** Access token tidak valid atau kedaluwarsa.

<img width="100%" alt="Pengujian access token tidak valid" src="https://github.com/user-attachments/assets/784338f8-50c0-4726-80b3-aa95e7dcab4a" />

---

## 👤 Pembuatan dan Pengujian Akun Admin

### 1. Pembuatan Akun Admin Menggunakan Seeder

Akun Admin dibuat menggunakan file `seeders/admin.seeder.js`. Konfigurasi akun Admin disimpan pada file `.env` agar password tidak dituliskan langsung pada source code.

Seeder dijalankan menggunakan perintah:

```bash
node seeders/admin.seeder.js
```

Akun Admin berhasil dibuat dengan role ADMIN dan status akun aktif.

### 2. Verifikasi Akun Admin di PostgreSQL

Pemeriksaan dilakukan untuk memastikan akun Admin berhasil tersimpan pada tabel users dan password telah di-hash menggunakan Bcrypt.

| User ID | Nama | Role | Status |
| :---: | :--- | :---: | :---: |
| 1 | Resya Glamoda Suhendri | USER | Aktif |
| 2 | User Testing | USER | Aktif |
| 3 | Admin KuriReview | ADMIN | Aktif |

<img width="100%" alt="Verifikasi akun Admin di PostgreSQL" src="https://github.com/user-attachments/assets/6b51aafa-f9d8-458d-8af5-8cd584d551ab" />

### 3. Pengujian Login Admin

- **Method:** POST
- **Endpoint:** `/api/auth/login`
- **HTTP Status:** 200 OK
- **Hasil:** ✅ Berhasil

Admin berhasil melakukan login dan memperoleh Access Token serta Refresh Token. Sistem juga berhasil mengenali role ADMIN berdasarkan data akun pada PostgreSQL.

<img width="100%" alt="Pengujian login Admin berhasil" src="https://github.com/user-attachments/assets/b7b66a0f-e78d-46d1-b535-0843bd125584" />

### 4. Pengujian GET /me Admin

- **Method:** GET
- **Endpoint:** `/api/auth/me`
- **Authorization:** Bearer Token
- **HTTP Status:** 200 OK
- **Hasil:** ✅ Berhasil

Sistem berhasil memverifikasi access token milik Admin dan menampilkan informasi akun dengan role ADMIN.

<img width="100%" alt="Pengujian profil Admin menggunakan Bearer Token" src="https://github.com/user-attachments/assets/c3cabec4-ce67-45bc-afe1-cc8e28e0da34" />

---

## 🚫 Pengujian Akun Tidak Aktif

### 1. Verifikasi Status Akun di PostgreSQL

Pengujian dilakukan dengan mengubah status `is_active` pada akun User Testing menjadi FALSE melalui pgAdmin.

Akun utama pengguna dan akun Admin tetap aktif selama pengujian berlangsung.

| User ID | Nama | Role | is_active |
| :---: | :--- | :---: | :---: |
| 1 | Resya Glamoda Suhendri | USER | true |
| 2 | User Testing | USER | false |
| 3 | Admin KuriReview | ADMIN | true |

<img width="100%" alt="Verifikasi status akun tidak aktif di PostgreSQL" src="https://github.com/user-attachments/assets/2f45a074-3bfc-4ed1-923a-cd3cab721dd5" />

### 2. Pengujian Login Akun Tidak Aktif

- **Method:** POST
- **Endpoint:** `/api/auth/login`
- **HTTP Status:** 403 Forbidden
- **Hasil:** ✅ Berhasil

Sistem berhasil menolak login pada akun yang sudah dinonaktifkan meskipun email dan password yang dimasukkan benar.

**Response:** Akun tidak aktif.

<img width="100%" alt="Pengujian login akun tidak aktif" src="https://github.com/user-attachments/assets/495d2895-4427-412b-bc5f-f9b5d107512c" />

---

## 📋 Ringkasan Hasil Pengujian Autentikasi

| No. | Skenario Pengujian | HTTP Status | Hasil |
| :---: | :--- | :---: | :---: |
| 1 | Registrasi pengguna berhasil | 201 Created | ✅ Berhasil |
| 2 | Registrasi email duplikat | 409 Conflict | ✅ Berhasil |
| 3 | Registrasi format email tidak valid | 400 Bad Request | ✅ Berhasil |
| 4 | Registrasi password terlalu pendek | 400 Bad Request | ✅ Berhasil |
| 5 | Registrasi dengan nama kosong | 400 Bad Request | ✅ Berhasil |
| 6 | Registrasi dengan nama tidak valid | 400 Bad Request | ✅ Berhasil |
| 7 | Pencegahan manipulasi role Admin | 201 Created | ✅ Berhasil |
| 8 | Login User | 200 OK | ✅ Berhasil |
| 9 | Login dengan password salah | 401 Unauthorized | ✅ Berhasil |
| 10 | Login dengan email tidak terdaftar | 401 Unauthorized | ✅ Berhasil |
| 11 | Login dengan password kosong | 400 Bad Request | ✅ Berhasil |
| 12 | GET /me User dengan token valid | 200 OK | ✅ Berhasil |
| 13 | GET /me tanpa token | 401 Unauthorized | ✅ Berhasil |
| 14 | GET /me dengan token tidak valid | 401 Unauthorized | ✅ Berhasil |
| 15 | Login Admin | 200 OK | ✅ Berhasil |
| 16 | GET /me Admin | 200 OK | ✅ Berhasil |
| 17 | Login akun tidak aktif | 403 Forbidden | ✅ Berhasil |

### Kesimpulan Pengujian

Berdasarkan hasil pengujian yang telah dilakukan, seluruh 17 skenario pengujian autentikasi berhasil menghasilkan response sesuai dengan kondisi yang diharapkan.

Sistem telah berhasil melakukan registrasi pengguna, validasi input, login Admin dan User, pembuatan JWT, penyimpanan hash password dan refresh token, serta pemeriksaan status akun pengguna.

Pengujian Refresh Token, Logout, dan pembatasan hak akses pada fitur CRUDS akan dilanjutkan pada tahap pengembangan berikutnya.

---

## 📊 Status Pengembangan Backend

| No. | Modul / Fitur | Status |
| :---: | :--- | :---: |
| 1 | Inisialisasi Node.js dan Express.js | ✅ Selesai |
| 2 | Pembuatan Database PostgreSQL | ✅ Selesai |
| 3 | Pembuatan Enam Tabel Database | ✅ Selesai |
| 4 | Koneksi Backend dengan PostgreSQL | ✅ Selesai |
| 5 | Health Check Server dan Database | ✅ Selesai |
| 6 | Konfigurasi JWT dan Bcrypt | ✅ Selesai |
| 7 | Registrasi Pengguna | ✅ Selesai |
| 8 | Validasi Input Registrasi | ✅ Selesai |
| 9 | Login User | ✅ Selesai |
| 10 | Pembuatan Akun Admin | ✅ Selesai |
| 11 | Login Admin | ✅ Selesai |
| 12 | Pengujian Auth Middleware | 🔄 Dalam Proses |
| 13 | Implementasi Role Middleware | ✅ Selesai |
| 14 | Pengujian Login Akun Tidak Aktif | ✅ Selesai |
| 15 | Pengujian Refresh Token | 🔄 Belum Diuji |
| 16 | Pengujian Logout | 🔄 Belum Diuji |
| 17 | CRUDS Genre | ⏳ Belum Dikerjakan |
| 18 | CRUDS Anime | ⏳ Belum Dikerjakan |
| 19 | CRUDS Rating dan Review | ⏳ Belum Dikerjakan |
| 20 | CRUDS Watchlist | ⏳ Belum Dikerjakan |
| 21 | CRUDS Kelola Akun | ⏳ Belum Dikerjakan |
| 22 | Upload Poster Anime | ⏳ Belum Dikerjakan |
| 23 | Integrasi REST API dengan Android | ⏳ Belum Dikerjakan |

**Terakhir diperbarui: 16 Desember 2026**
