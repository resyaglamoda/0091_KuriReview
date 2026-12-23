const { pool } = require("../config/database");

const baseQuery = `
    SELECT a.*,
           g.name AS genre_name,
           s.name AS studio_name,
           (
               SELECT ROUND(AVG(r.rating), 2)::float8
               FROM reviews r
               WHERE r.anime_id = a.anime_id
                 AND r.status = 'ACTIVE'
           ) AS average_rating,
           (
               SELECT COUNT(*)::integer
               FROM reviews r
               WHERE r.anime_id = a.anime_id
                 AND r.status = 'ACTIVE'
           ) AS review_count
    FROM anime a
    JOIN genres g ON g.genre_id = a.genre_id
    LEFT JOIN studios s ON s.studio_id = a.studio_id
`;

const findAll = async (search = "", genreId = null) => {
    const result = await pool.query(
        `${baseQuery}
         WHERE (STRPOS(LOWER(a.title), LOWER($1)) > 0 OR $1 = '')
           AND ($2::bigint IS NULL OR a.genre_id = $2)
         ORDER BY a.title ASC, a.anime_id ASC`,
        [search, genreId]
    );

    return result.rows;
};

const findById = async (id) => {
    const result = await pool.query(
        `${baseQuery} WHERE a.anime_id = $1`,
        [id]
    );

    return result.rows[0] || null;
};

const create = async (data) => {
    const result = await pool.query(
        `INSERT INTO anime (
            genre_id, studio_id, title, synopsis,
            season_year, airing_status
         )
         VALUES ($1, $2, $3, $4, $5, $6)
         RETURNING anime_id`,
        [
            data.genre_id,
            data.studio_id,
            data.title,
            data.synopsis,
            data.season_year,
            data.airing_status
        ]
    );

    return findById(result.rows[0].anime_id);
};

const update = async (id, data) => {
    const result = await pool.query(
        `UPDATE anime
         SET genre_id = $2,
             studio_id = $3,
             title = $4,
             synopsis = $5,
             season_year = $6,
             airing_status = $7,
             updated_at = CURRENT_TIMESTAMP
         WHERE anime_id = $1
         RETURNING anime_id`,
        [
            id,
            data.genre_id,
            data.studio_id,
            data.title,
            data.synopsis,
            data.season_year,
            data.airing_status
        ]
    );

    if (!result.rowCount) return null;

    return findById(id);
};

const remove = async (id) => {
    const result = await pool.query(
        `DELETE FROM anime
         WHERE anime_id = $1
         RETURNING *`,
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