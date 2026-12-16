
require("dotenv").config();

const bcrypt = require("bcryptjs");
const { pool } = require("../config/database");

// Membuat akun Admin KuriReview
const seedAdmin = async () => {
    try {
        const name = process.env.ADMIN_NAME?.trim();
        const email = process.env.ADMIN_EMAIL?.trim().toLowerCase();
        const password = process.env.ADMIN_PASSWORD;

        // Memeriksa konfigurasi Admin
        if (!name || !email || !password?.trim()) {
            throw new Error(
                "Konfigurasi akun Admin belum lengkap"
            );
        }

        // Validasi nama
        if (
            name.length > 100 ||
            !/^\p{L}[\p{L}\p{M}]*(?:[ .’'-]\p{L}[\p{L}\p{M}]*)*\.?$/u.test(name)
        ) {
            throw new Error("Nama Admin tidak valid");
        }

        // Validasi email
        if (
            !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email) ||
            email.length > 150
        ) {
            throw new Error("Format email Admin tidak valid");
        }

        // Validasi password
        if (
            password.length < 12 ||
            Buffer.byteLength(password, "utf8") > 72 ||
            password === "your_admin_password" ||
            password === "GANTI_DENGAN_PASSWORD_ADMIN"
        ) {
            throw new Error(
                "Gunakan password Admin yang valid, minimal 12 karakter dan maksimal 72 byte"
            );
        }

        // Memeriksa apakah email sudah terdaftar
        const existingUser = await pool.query(
            `SELECT user_id, name, email, role, is_active
             FROM users
             WHERE email = $1`,
            [email]
        );

        if (existingUser.rows.length > 0) {
            const user = existingUser.rows[0];

            if (user.role !== "ADMIN") {
                throw new Error(
                    "Email sudah digunakan oleh akun User"
                );
            }

            console.log("Akun Admin sudah tersedia.");
            console.table(existingUser.rows);
            return;
        }

        // Hash password menggunakan Bcrypt
        const passwordHash = await bcrypt.hash(password, 12);

        // Menyimpan akun Admin ke PostgreSQL
        const result = await pool.query(
            `INSERT INTO users (
                name,
                email,
                password_hash,
                role,
                is_active
            )
            VALUES ($1, $2, $3, 'ADMIN', TRUE)
            RETURNING
                user_id,
                name,
                email,
                role,
                is_active`,
            [name, email, passwordHash]
        );

        console.log("==============================");
        console.log("KuriReview Admin Seeder");
        console.log("==============================");
        console.log("Akun Admin berhasil dibuat!");

        console.table(result.rows);

    } catch (error) {
        console.error(
            "Gagal membuat akun Admin:",
            error.message
        );

        process.exitCode = 1;

    } finally {
        await pool.end();
    }
};

seedAdmin();
