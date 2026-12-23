# KuriReview - REST API Backend

![Node.js](https://img.shields.io/badge/Node.js-22-green)
![Express](https://img.shields.io/badge/Express-REST_API-black)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-blue)
![JWT](https://img.shields.io/badge/JWT-Authentication-orange)
![Testing](https://img.shields.io/badge/Testing-Passed-brightgreen)

## Informasi Project

| Keterangan | Informasi |
|---|---|
| Nama | Resya Glamoda Suhendri |
| NIM | 20240140091 |
| Mata Kuliah | Pengembangan Aplikasi Mobile (PAM) |
| Tema | Hiburan |
| Judul | KuriReview: Aplikasi Katalog, Rating, dan Review Anime |

## Deskripsi

KuriReview merupakan aplikasi Android untuk melihat katalog anime, memberikan rating dan review, serta mengelola watchlist. Backend menggunakan REST API dengan Node.js, Express.js, PostgreSQL, dan autentikasi JWT.

## Progres Pengembangan

| Tanggal | Aktivitas | Status |
|---|---|---|
| November 2026 | Penentuan tema, judul, dan penyusunan SRS | Selesai |
| November 2026 | Inisialisasi REST API | Selesai |
| Desember 2026 | Implementasi database dan autentikasi | Selesai |
| 23 Desember 2026 | Implementasi lima modul CRUDS | Selesai |
| 23 Desember 2026 | Studio reference dan upload poster | Selesai |
| 23 Desember 2026 | Automated testing dan Postman | Selesai |
| 23 Desember 2026 | Performance testing dan dokumentasi | Selesai |
| Tahap berikutnya | Integrasi dan pengujian Android | Belum diverifikasi |

## Teknologi

- Node.js dan Express.js
- PostgreSQL
- JWT dan Bcrypt
- Multer
- Postman CLI
- Node Test Runner

## Fitur Backend

| Modul | Create | Read | Update | Delete | Search |
|---|---|---|---|---|---|
| Genre | Ya | Ya | Ya | Ya | Ya |
| Anime | Ya | Ya | Ya | Ya | Ya |
| Rating dan Review | Ya | Ya | Ya | Ya | Ya |
| Watchlist | Ya | Ya | Ya | Ya | Ya |
| Manajemen Akun | Ya | Ya | Ya | Ya | Ya |

Fitur tambahan meliputi autentikasi JWT, refresh token, logout, filter genre, moderasi review, studio reference, serta upload poster JPEG, PNG, dan WebP maksimal 5 MB.

## Hak Akses

| Fitur | User | Admin |
|---|---|---|
| Katalog dan detail anime | Ya | Ya |
| Pencarian dan filter | Ya | Ya |
| Review pribadi | Ya | Ya |
| Watchlist pribadi | Ya | Ya |
| Profil akun | Ya | Ya |
| Manajemen anime dan genre | Tidak | Ya |
| Manajemen poster | Tidak | Ya |
| Moderasi review | Tidak | Ya |
| Manajemen watchlist pengguna | Tidak | Ya |
| Manajemen akun | Tidak | Ya |

## Database PostgreSQL

Database: `kurireview_db`

| Tabel | Jumlah Kolom |
|---|---:|
| users | 9 |
| genres | 5 |
| studios | 2 |
| anime | 10 |
| reviews | 8 |
| watchlist_items | 6 |
| **Total** | **40** |

Database menggunakan Primary Key, Foreign Key, UNIQUE, CHECK, RESTRICT, dan CASCADE.

## Instalasi

```bash
git clone -b backend https://github.com/resyaglamoda/0091_KuriReview.git
cd 0091_KuriReview
npm ci
```

Salin `.env.example` menjadi `.env` dan sesuaikan konfigurasi PostgreSQL, JWT, serta akun Admin.

Buat database `kurireview_db` dan jalankan `database/schema.sql` untuk database baru. Untuk database lama, periksa migrasi `database/001_srs_auth.sql` apabila diperlukan.

```bash
node seeders/admin.seeder.js
node seeders/studio.seeder.js
npm run dev
```

- Base URL: `http://localhost:5000`
- Android Emulator: `http://10.0.2.2:5000`

## Dokumentasi REST API

| Modul | Endpoint Utama |
|---|---|
| Health Check | `/api/health`, `/api/health/database` |
| Authentication | `/api/auth/register`, `/api/auth/login`, `/api/auth/refresh`, `/api/auth/logout` |
| Profile | `/api/users/me` |
| Genre | `/api/genres`, `/api/admin/genres` |
| Studio | `/api/studios` |
| Anime | `/api/anime`, `/api/admin/anime` |
| Poster | `/api/admin/anime/:id/poster` |
| Review | `/api/anime/:id/reviews`, `/api/reviews/me`, `/api/reviews/:id`, `/api/admin/reviews` |
| Watchlist | `/api/watchlist`, `/api/watchlist/items`, `/api/admin/watchlists`, `/api/admin/users/:userId/watchlist/items` |
| Manajemen Akun | `/api/admin/users` |

Detail method, parameter, dan request tersedia pada folder [routes](routes/) serta koleksi Postman.

## Hasil Pengujian Backend

Pengujian terakhir dilakukan pada 23 Desember 2026 menggunakan Express REST API dan PostgreSQL.

| Pengujian | Total | Berhasil | Gagal |
|---|---:|---:|---:|
| Automated Testing | 17 | 17 | 0 |
| Postman Authentication | 10 | 10 | 0 |
| Postman Backend Modules | 51 | 51 | 0 |
| Postman Assertions | 116 | 116 | 0 |
| Performance Testing | 4 | 4 | 0 |

**NPM Audit: 0 vulnerabilities.**

## Performance Testing

Pengujian menggunakan 100 data anime sementara, satu client, dan lima pengulangan per skenario.

| Skenario | Rata-rata | Maksimum | Hasil |
|---|---:|---:|---|
| Full catalog | 9,87 ms | 22,70 ms | PASS |
| Search anime | 12,04 ms | 24,19 ms | PASS |
| Filter genre | 12,64 ms | 22,95 ms | PASS |
| Search dan filter | 9,30 ms | 22,98 ms | PASS |

Seluruh skenario memenuhi target SRS maksimal 3.000 ms pada lingkungan lokal.

## Hasil Postman

| Koleksi | Requests | Assertions | Failed |
|---|---:|---:|---:|
| Authentication | 10 | 11 | 0 |
| Backend Modules | 51 | 105 | 0 |
| **Total** | **61** | **116** | **0** |

### Postman Authentication

```text
|                         |            executed |              failed |
|              iterations |                   1 |                   0 |
|                requests |                  10 |                   0 |
|            test-scripts |                  10 |                   0 |
|      prerequest-scripts |                   1 |                   0 |
|              assertions |                  11 |                   0 |
| total run duration: 1478 ms                                         |
| total data received: 2.44 KB (approx)                               |
| average response time: 59 ms [min: 3 ms, max: 318 ms, s.d.: 110 ms] |
```

### Postman Backend Modules

```text
|                         |            executed |             failed |
|              iterations |                   1 |                  0 |
|                requests |                  51 |                  0 |
|            test-scripts |                  51 |                  0 |
|      prerequest-scripts |                   0 |                  0 |
|              assertions |                 105 |                  0 |
| total run duration: 4 s                                            |
| total data received: 14.79 KB (approx)                             |
| average response time: 31 ms [min: 4 ms, max: 257 ms, s.d.: 64 ms] |
```

Upload poster multipart diuji melalui automated testing.

## Dokumentasi Screenshot

Screenshot berikut merupakan dokumentasi pengujian manual selama pengembangan.

<details>
<summary>🗄️ Dokumentasi Pembuatan Database PostgreSQL</summary>

#### 1. Pembuatan Tabel `users`

<img width="100%" alt="Pembuatan tabel users" src="https://github.com/user-attachments/assets/f85e3b95-2def-4357-b532-58137dcd0354" />

#### 2. Pembuatan Tabel `genres`

<img width="100%" alt="Pembuatan tabel genres" src="https://github.com/user-attachments/assets/196f22f4-8632-4da6-ae5f-a3fc53767ca5" />

#### 3. Pembuatan Tabel `studios`

<img width="100%" alt="Pembuatan tabel studios" src="https://github.com/user-attachments/assets/30ecb360-8a8a-473c-a8f4-ce60cf6f9774" />

#### 4. Pembuatan Tabel `anime`

<img width="100%" alt="Pembuatan tabel anime" src="https://github.com/user-attachments/assets/da31b23e-c931-45a3-a8f6-2cb1eb0af41e" />

#### 5. Pembuatan Tabel `reviews`

<img width="100%" alt="Pembuatan tabel reviews" src="https://github.com/user-attachments/assets/79f75ccf-5b7c-4e64-aaa3-8bb2109803d1" />

#### 6. Pembuatan Tabel `watchlist_items`

<img width="100%" alt="Pembuatan tabel watchlist_items" src="https://github.com/user-attachments/assets/b8c7f75c-d619-42b8-9beb-b77d83a2c8b6" />

</details>


<details>
<summary>🔍 Verifikasi Struktur Database</summary>

#### 1. Pemeriksaan Jumlah Tabel dan Kolom

<img width="100%" alt="Hasil pemeriksaan tabel dan jumlah kolom" src="https://github.com/user-attachments/assets/0dd268ac-9381-41b1-9a56-8cce168c63b9" />

#### 2. Pemeriksaan Constraint Database

<img width="32%" alt="Hasil pemeriksaan constraint bagian 1" src="https://github.com/user-attachments/assets/938b7e83-b39b-4f15-9e51-5a488424c6c9" />

<img width="32%" alt="Hasil pemeriksaan constraint bagian 2" src="https://github.com/user-attachments/assets/c352ca98-342d-49d3-ba76-a23c9a5336c8" />

<img width="32%" alt="Hasil pemeriksaan constraint bagian 3" src="https://github.com/user-attachments/assets/56656666-2b80-4da0-976a-62a01ce93599" />

</details>


<details>
<summary>🧪 Pengujian REST API Menggunakan Postman</summary>

#### 1. Pengujian Endpoint Utama

<img width="100%" alt="Pengujian endpoint utama menggunakan Postman" src="https://github.com/user-attachments/assets/88be6852-c983-495e-a836-dff6f3a91da8" />

#### 2. Pengujian Health Check Server

<img width="100%" alt="Pengujian health check server menggunakan Postman" src="https://github.com/user-attachments/assets/1b708745-7d4e-4707-92b1-5d1963590f4b" />

#### 3. Pengujian Health Check Database

<img width="100%" alt="Pengujian koneksi PostgreSQL menggunakan Postman" src="https://github.com/user-attachments/assets/c39d2fd1-983d-4c88-8583-5055676fc4b9" />

</details>


<details>
<summary>📝 Pengujian Registrasi Pengguna</summary>

#### 1. Pengujian Registrasi User

<img width="100%" alt="Pengujian registrasi pengguna berhasil" src="https://github.com/user-attachments/assets/1b86c7fb-d62b-4667-9811-4f3e3fa56ee1" />

#### 2. Verifikasi Data Pengguna di PostgreSQL

<img width="100%" alt="Verifikasi data registrasi pengguna di PostgreSQL" src="https://github.com/user-attachments/assets/98dd3f25-464e-45bb-b1db-f15ba15f9343" />

#### 3. Pengujian Registrasi Email Duplikat

<img width="100%" alt="Pengujian validasi email duplikat" src="https://github.com/user-attachments/assets/245561c7-0050-4258-b934-d62de8ad5007" />

#### 4. Pengujian Format Email Tidak Valid

<img width="100%" alt="Pengujian validasi format email" src="https://github.com/user-attachments/assets/3d748ae3-b650-4ff5-96b9-6f74a939cc6d" />

#### 5. Pengujian Password Kurang dari 8 Karakter

<img width="100%" alt="Pengujian validasi panjang password" src="https://github.com/user-attachments/assets/8e8709ff-7b1a-44d6-9441-97cbdf1f0990" />

#### 6. Pengujian Kolom Nama Kosong

<img width="100%" alt="Pengujian registrasi dengan nama kosong" src="https://github.com/user-attachments/assets/ef932d0e-5e9e-4351-af2f-67f3bf884893" />

#### 7. Pengujian Validasi Nama Pengguna

<img width="100%" alt="Pengujian validasi nama pengguna" src="https://github.com/user-attachments/assets/ff4e1d75-ff19-4279-9696-fc93873c99f7" />

#### 8. Pengujian Pencegahan Manipulasi Role Admin

<img width="100%" alt="Pengujian pencegahan manipulasi role Admin" src="https://github.com/user-attachments/assets/54ea1eba-8a44-49e0-b2d4-2b79eb2eeba1" />

</details>


<details>
<summary>🔑 Pengujian Login Pengguna</summary>

#### 1. Pengujian Login User

<img width="100%" alt="Pengujian login User berhasil" src="https://github.com/user-attachments/assets/55184531-8cab-4c87-9761-094b726ae060" />

#### 2. Verifikasi Refresh Token di PostgreSQL

<img width="100%" alt="Verifikasi hash refresh token di PostgreSQL" src="https://github.com/user-attachments/assets/f81b61df-6127-4e36-a402-44a0d789c8f3" />

#### 3. Pengujian Login dengan Password Salah

<img width="100%" alt="Pengujian login dengan password salah" src="https://github.com/user-attachments/assets/863b0cb0-389b-407c-8608-abcd902c6aad" />

#### 4. Pengujian Login dengan Email Tidak Terdaftar

<img width="100%" alt="Pengujian login dengan email tidak terdaftar" src="https://github.com/user-attachments/assets/eaeebf7a-1502-4869-99d4-4b1c09fe7436" />

#### 5. Pengujian Login dengan Password Kosong

<img width="100%" alt="Pengujian login dengan password kosong" src="https://github.com/user-attachments/assets/a339aafb-6665-492c-a9f0-939c0b43a313" />

</details>


<details>
<summary>🛡️ Pengujian Middleware Autentikasi</summary>

#### 1. Pengujian GET /me dengan Bearer Token

<img width="100%" alt="Pengujian profil User menggunakan Bearer Token" src="https://github.com/user-attachments/assets/177a6400-8854-43b0-b7fc-1139f604b753" />

#### 2. Pengujian GET /me Tanpa Token

<img width="100%" alt="Pengujian akses profil tanpa token" src="https://github.com/user-attachments/assets/7c392d21-ab53-4e86-b5e7-ceaa3501158e" />

#### 3. Pengujian Access Token Tidak Valid

<img width="100%" alt="Pengujian access token tidak valid" src="https://github.com/user-attachments/assets/784338f8-50c0-4726-80b3-aa95e7dcab4a" />

</details>


<details>
<summary>👤 Pembuatan dan Pengujian Akun Admin</summary>

#### 2. Verifikasi Akun Admin di PostgreSQL

<img width="100%" alt="Verifikasi akun Admin di PostgreSQL" src="https://github.com/user-attachments/assets/6b51aafa-f9d8-458d-8af5-8cd584d551ab" />

#### 3. Pengujian Login Admin

<img width="100%" alt="Pengujian login Admin berhasil" src="https://github.com/user-attachments/assets/b7b66a0f-e78d-46d1-b535-0843bd125584" />

#### 4. Pengujian GET /me Admin

<img width="100%" alt="Pengujian profil Admin menggunakan Bearer Token" src="https://github.com/user-attachments/assets/c3cabec4-ce67-45bc-afe1-cc8e28e0da34" />

</details>


<details>
<summary>🚫 Pengujian Akun Tidak Aktif</summary>

#### 1. Verifikasi Status Akun di PostgreSQL

<img width="100%" alt="Verifikasi status akun tidak aktif di PostgreSQL" src="https://github.com/user-attachments/assets/2f45a074-3bfc-4ed1-923a-cd3cab721dd5" />

#### 2. Pengujian Login Akun Tidak Aktif

<img width="100%" alt="Pengujian login akun tidak aktif" src="https://github.com/user-attachments/assets/495d2895-4427-412b-bc5f-f9b5d107512c" />

</details>


## Menjalankan Pengujian

```bash
npm test
npm run test:postman:auth
npm run test:postman:modules
npm audit
```

Koleksi Postman:

- [Authentication Collection](tests/auth.postman_collection.json)
- [Backend Modules Collection](tests/modules.postman_collection.json)

## Dokumen Project

- [SRS KuriReview](docs/KuriReview_SRS_0091.docx)

## Kesimpulan

Backend KuriReview telah berhasil diimplementasikan dan diuji. Seluruh automated testing dan Postman assertions berhasil tanpa kegagalan.

Integrasi Android, pengujian antarmuka, serta ekspor dan pembacaan PDF masih perlu diverifikasi.
