const { pool } = require("../config/database");

const baseQuery = `
    SELECT w.*,
           u.name AS user_name,
           a.title AS anime_title,
           a.poster_path,
           a.season_year,
           a.airing_status,
           g.name AS genre_name,
           s.name AS studio_name
    FROM watchlist_items w
    JOIN users u ON u.user_id = w.user_id
    JOIN anime a ON a.anime_id = w.anime_id
    JOIN genres g ON g.genre_id = a.genre_id
    LEFT JOIN studios s ON s.studio_id = a.studio_id
`;

const findAll = async (
    ownerId,
    search = "",
    status = null
) => {
    const result = await pool.query(
        `${baseQuery}
         WHERE ($1::bigint IS NULL OR w.user_id = $1)
           AND (
               $2 = ''
               OR STRPOS(LOWER(a.title), LOWER($2)) > 0
               OR STRPOS(LOWER(u.name), LOWER($2)) > 0
           )
           AND (
               $3::varchar IS NULL
               OR w.watch_status = $3
           )
         ORDER BY w.updated_at DESC,
                  w.watchlist_item_id DESC`,
        [ownerId, search, status]
    );

    return result.rows;
};

const findById = async (id, ownerId) => {
    const result = await pool.query(
        `${baseQuery}
         WHERE w.watchlist_item_id = $1
           AND (
               $2::bigint IS NULL
               OR w.user_id = $2
           )`,
        [id, ownerId]
    );

    return result.rows[0] || null;
};

const create = async (
    userId,
    animeId,
    status
) => {
    const result = await pool.query(
        `INSERT INTO watchlist_items (
            user_id,
            anime_id,
            watch_status
         )
         VALUES ($1, $2, $3)
         RETURNING *`,
        [userId, animeId, status]
    );

    return result.rows[0];
};

const update = async (
    id,
    ownerId,
    status
) => {
    const result = await pool.query(
        `UPDATE watchlist_items
         SET watch_status = $3,
             updated_at = CURRENT_TIMESTAMP
         WHERE watchlist_item_id = $1
           AND (
               $2::bigint IS NULL
               OR user_id = $2
           )
         RETURNING *`,
        [id, ownerId, status]
    );

    return result.rows[0] || null;
};

const remove = async (id, ownerId) => {
    const result = await pool.query(
        `DELETE FROM watchlist_items
         WHERE watchlist_item_id = $1
           AND (
               $2::bigint IS NULL
               OR user_id = $2
           )
         RETURNING *`,
        [id, ownerId]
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