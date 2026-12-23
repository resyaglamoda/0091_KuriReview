const { pool } = require("../config/database");

const findAll = async (search = "") => {
    const result = await pool.query(
        `SELECT * FROM genres
         WHERE STRPOS(LOWER(name), LOWER($1)) > 0 OR $1 = ''
         ORDER BY name ASC`,
        [search]
    );

    return result.rows;
};

const findById = async (id) => {
    const result = await pool.query(
        "SELECT * FROM genres WHERE genre_id = $1",
        [id]
    );

    return result.rows[0] || null;
};

const create = async (name, description) => {
    const result = await pool.query(
        `INSERT INTO genres (name, description)
         VALUES ($1, $2)
         RETURNING *`,
        [name, description]
    );

    return result.rows[0];
};

const update = async (id, name, description) => {
    const result = await pool.query(
        `UPDATE genres
         SET name = $2,
             description = $3,
             updated_at = CURRENT_TIMESTAMP
         WHERE genre_id = $1
         RETURNING *`,
        [id, name, description]
    );

    return result.rows[0] || null;
};

const remove = async (id) => {
    const result = await pool.query(
        `DELETE FROM genres
         WHERE genre_id = $1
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