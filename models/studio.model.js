const { pool } = require("../config/database");

const findAll = async () => {
    const result = await pool.query(
        "SELECT studio_id, name FROM studios ORDER BY name ASC"
    );

    return result.rows;
};

const findById = async (id) => {
    const result = await pool.query(
        "SELECT studio_id, name FROM studios WHERE studio_id = $1",
        [id]
    );

    return result.rows[0] || null;
};

module.exports = { findAll, findById };