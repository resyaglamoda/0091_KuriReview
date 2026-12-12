
## 🗄️ Dokumentasi Pembuatan Database PostgreSQL

Database `kurireview_db` dibuat menggunakan PostgreSQL melalui pgAdmin 4. Database terdiri dari enam tabel yang dilengkapi dengan Primary Key, Foreign Key, UNIQUE, dan CHECK constraint sesuai rancangan database KuriReview.

### 1. Pembuatan Tabel `users`

Tabel untuk menyimpan data akun pengguna dan admin, termasuk informasi autentikasi dan status akun.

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

Pemeriksaan constraint dilakukan untuk memastikan keberadaan Primary Key, Foreign Key, UNIQUE, dan CHECK pada tabel database.

<p align="center">
  <img width="32%" alt="Hasil pemeriksaan constraint bagian 1" src="https://github.com/user-attachments/assets/938b7e83-b39b-4f15-9e51-5a488424c6c9" />
  <img width="32%" alt="Hasil pemeriksaan constraint bagian 2" src="https://github.com/user-attachments/assets/c352ca98-342d-49d3-ba76-a23c9a5336c8" />
  <img width="32%" alt="Hasil pemeriksaan constraint bagian 3" src="https://github.com/user-attachments/assets/56656666-2b80-4da0-976a-62a01ce93599" />
</p>

**Hasil:** Enam tabel database berhasil dibuat dengan total 40 kolom. Pemeriksaan keberadaan constraint juga berhasil dilakukan.

---

## 🧪 Pengujian REST API Menggunakan Postman

Pengujian dilakukan untuk memastikan backend Node.js dan Express.js berjalan dengan baik serta berhasil terhubung dengan database PostgreSQL.

**Base URL:** `http://localhost:5000`

### 1. Pengujian Endpoint Utama

- **Method:** GET
- **Endpoint:** `/`
- **Status:** 200 OK
- **Hasil:** Berhasil

Endpoint ini digunakan untuk memastikan REST API KuriReview dapat diakses.

<img width="100%" alt="Pengujian endpoint utama menggunakan Postman" src="https://github.com/user-attachments/assets/88be6852-c983-495e-a836-dff6f3a91da8" />

### 2. Pengujian Health Check Server

- **Method:** GET
- **Endpoint:** `/api/health`
- **Status:** 200 OK
- **Hasil:** Berhasil

Endpoint ini digunakan untuk memastikan server backend KuriReview berjalan dengan baik.

<img width="100%" alt="Pengujian health check server menggunakan Postman" src="https://github.com/user-attachments/assets/1b708745-7d4e-4707-92b1-5d1963590f4b" />

### 3. Pengujian Health Check Database

- **Method:** GET
- **Endpoint:** `/api/health/database`
- **Status:** 200 OK
- **Hasil:** Berhasil

Endpoint ini digunakan untuk memastikan backend berhasil terhubung dengan database PostgreSQL.

<img width="100%" alt="Pengujian koneksi PostgreSQL menggunakan Postman" src="https://github.com/user-attachments/assets/c39d2fd1-983d-4c88-8583-5055676fc4b9" />

### Ringkasan Hasil Pengujian

| No. | Method | Endpoint | HTTP Status | Hasil |
| :---: | :---: | :--- | :---: | :---: |
| 1 | GET | `/` | 200 OK | ✅ Berhasil |
| 2 | GET | `/api/health` | 200 OK | ✅ Berhasil |
| 3 | GET | `/api/health/database` | 200 OK | ✅ Berhasil |

Berdasarkan hasil pengujian, seluruh endpoint yang diuji dapat diakses dan koneksi antara backend dengan database PostgreSQL berhasil dilakukan.
