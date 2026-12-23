const { pool } = require("../config/database");

const fields = `
    user_id,
    name,
    email,
    role,
    is_active,
    created_at,
    updated_at
`;

const findAll = async (search = "") => {
    const result = await pool.query(
        `SELECT ${fields}
         FROM users
         WHERE $1 = ''
            OR STRPOS(LOWER(name), LOWER($1)) > 0
            OR STRPOS(LOWER(email), LOWER($1)) > 0
         ORDER BY name, user_id`,
        [search]
    );

    return result.rows;
};

const findById = async (id) => {
    const result = await pool.query(
        `SELECT ${fields}
         FROM users
         WHERE user_id = $1`,
        [id]
    );

    return result.rows[0] || null;
};

const create = async (data) => {
    const result = await pool.query(
        `INSERT INTO users (
            name,
            email,
            password_hash,
            role,
            is_active
         )
         VALUES ($1, $2, $3, $4, $5)
         RETURNING ${fields}`,
        [
            data.name,
            data.email,
            data.password_hash,
            data.role,
            data.is_active
        ]
    );

    return result.rows[0];
};

const update = async (id, data) => {
    const result = await pool.query(
        `UPDATE users
         SET name = COALESCE($2, name),
             email = COALESCE($3, email),
             password_hash = COALESCE($4, password_hash),
             role = COALESCE($5, role),
             is_active = COALESCE($6, is_active),
             refresh_token_hash = CASE
                 WHEN $6::boolean = FALSE
                   OR $4::varchar IS NOT NULL
                   OR ($5::varchar IS NOT NULL AND $5 <> role)
                 THEN NULL
                 ELSE refresh_token_hash
             END,
             updated_at = CURRENT_TIMESTAMP
         WHERE user_id = $1
         RETURNING ${fields}`,
        [
            id,
            data.name ?? null,
            data.email ?? null,
            data.password_hash ?? null,
            data.role ?? null,
            data.is_active ?? null
        ]
    );

    return result.rows[0] || null;
};

const remove = async (id) => {
    const result = await pool.query(
        `DELETE FROM users
         WHERE user_id = $1
         RETURNING ${fields}`,
        [id]
    );

    return result.rows[0] || null;
};

module.exports = {
    findAll,
    findById,
    create,
    update,
    remove
};