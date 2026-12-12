
const { pool } = require("../config/database");

// Mencari pengguna berdasarkan email
const findByEmail = async (email) => {
    const result = await pool.query(
        `SELECT * FROM users WHERE email = $1`,
        [email.trim().toLowerCase()]
    );

    return result.rows[0] || null;
};

// Mencari pengguna berdasarkan ID
const findById = async (userId) => {
    const result = await pool.query(
        `SELECT * FROM users WHERE user_id = $1`,
        [userId]
    );

    return result.rows[0] || null;
};

// Membuat akun pengguna baru
const createUser = async (name, email, passwordHash) => {
    const result = await pool.query(
        `INSERT INTO users (
            name,
            email,
            password_hash,
            role
        )
        VALUES ($1, $2, $3, 'USER')
        RETURNING
            user_id,
            name,
            email,
            role,
            is_active,
            created_at,
            updated_at`,
        [name.trim(), email.trim().toLowerCase(), passwordHash]
    );

    return result.rows[0];
};

// Menyimpan hash refresh token
const updateRefreshToken = async (userId, refreshTokenHash) => {
    const result = await pool.query(
        `UPDATE users
         SET refresh_token_hash = $1,
             updated_at = CURRENT_TIMESTAMP
         WHERE user_id = $2
           AND is_active = TRUE`,
        [refreshTokenHash, userId]
    );

    return result.rowCount > 0;
};

// Memperbarui refresh token secara atomik
const rotateRefreshToken = async (
    userId,
    oldTokenHash,
    newTokenHash
) => {
    const result = await pool.query(
        `UPDATE users
         SET refresh_token_hash = $1,
             updated_at = CURRENT_TIMESTAMP
         WHERE user_id = $2
           AND refresh_token_hash = $3
           AND is_active = TRUE`,
        [newTokenHash, userId, oldTokenHash]
    );

    return result.rowCount > 0;
};

// Menghapus refresh token saat logout
const clearRefreshToken = async (userId, tokenHash) => {
    const result = await pool.query(
        `UPDATE users
         SET refresh_token_hash = NULL,
             updated_at = CURRENT_TIMESTAMP
         WHERE user_id = $1
           AND refresh_token_hash = $2`,
        [userId, tokenHash]
    );

    return result.rowCount > 0;
};

module.exports = {
    findByEmail,
    findById,
    createUser,
    updateRefreshToken,
    rotateRefreshToken,
    clearRefreshToken
};
