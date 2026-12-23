const { pool } = require("../config/database");

const baseQuery = `
    SELECT r.*,
           u.name AS user_name,
           a.title AS anime_title,
           a.poster_path
    FROM reviews r
    JOIN users u ON u.user_id = r.user_id
    JOIN anime a ON a.anime_id = r.anime_id
`;

const findById = async (id) => {
    const result = await pool.query(
        `${baseQuery}
         WHERE r.review_id = $1`,
        [id]
    );

    return result.rows[0] || null;
};

const findPublic = async (animeId, search) => {
    const result = await pool.query(
        `${baseQuery}
         WHERE r.anime_id = $1
           AND r.status = 'ACTIVE'
           AND (
               $2 = ''
               OR STRPOS(LOWER(COALESCE(r.review_text, '')), LOWER($2)) > 0
               OR STRPOS(LOWER(u.name), LOWER($2)) > 0
           )
         ORDER BY r.created_at DESC, r.review_id DESC`,
        [animeId, search]
    );

    return result.rows;
};

const findMine = async (userId, search) => {
    const result = await pool.query(
        `${baseQuery}
         WHERE r.user_id = $1
           AND (
               $2 = ''
               OR STRPOS(LOWER(a.title), LOWER($2)) > 0
               OR STRPOS(LOWER(COALESCE(r.review_text, '')), LOWER($2)) > 0
           )
         ORDER BY r.updated_at DESC, r.review_id DESC`,
        [userId, search]
    );

    return result.rows;
};

const findAll = async (search) => {
    const result = await pool.query(
        `${baseQuery}
         WHERE $1 = ''
            OR STRPOS(LOWER(a.title), LOWER($1)) > 0
            OR STRPOS(LOWER(u.name), LOWER($1)) > 0
            OR STRPOS(LOWER(COALESCE(r.review_text, '')), LOWER($1)) > 0
         ORDER BY r.updated_at DESC, r.review_id DESC`,
        [search]
    );

    return result.rows;
};

const create = async (userId, animeId, rating, reviewText) => {
    const result = await pool.query(
        `INSERT INTO reviews (
            user_id,
            anime_id,
            rating,
            review_text,
            status
         )
         VALUES ($1, $2, $3, $4, 'ACTIVE')
         RETURNING *`,
        [userId, animeId, rating, reviewText]
    );

    return result.rows[0];
};

const update = async (
    id,
    ownerId,
    rating,
    reviewText,
    status
) => {
    const result = await pool.query(
        `UPDATE reviews
         SET rating = $3,
             review_text = $4,
             status = COALESCE($5, status),
             updated_at = CURRENT_TIMESTAMP
         WHERE review_id = $1
           AND ($2::bigint IS NULL OR user_id = $2)
         RETURNING *`,
        [id, ownerId, rating, reviewText, status]
    );

    return result.rows[0] || null;
};

const remove = async (id, ownerId) => {
    const result = await pool.query(
        `DELETE FROM reviews
         WHERE review_id = $1
           AND ($2::bigint IS NULL OR user_id = $2)
         RETURNING *`,
        [id, ownerId]
    );

    return result.rows[0] || null;
};

module.exports = {
    findById,
    findPublic,
    findMine,
    findAll,
    create,
    update,
    remove
};