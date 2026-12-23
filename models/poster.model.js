const { pool } = require("../config/database");

const replace = async (animeId, posterPath) => {
    const client = await pool.connect();

    try {
        await client.query("BEGIN");

        const current = await client.query(
            `SELECT anime_id, poster_path
             FROM anime
             WHERE anime_id = $1
             FOR UPDATE`,
            [animeId]
        );

        if (!current.rowCount) {
            await client.query("ROLLBACK");
            return null;
        }

        const result = await client.query(
            `UPDATE anime
             SET poster_path = $2,
                 updated_at = CURRENT_TIMESTAMP
             WHERE anime_id = $1
             RETURNING anime_id, title, poster_path`,
            [animeId, posterPath]
        );

        await client.query("COMMIT");

        return {
            anime: result.rows[0],
            oldPoster: current.rows[0].poster_path
        };

    } catch (error) {
        await client.query("ROLLBACK");
        throw error;
    } finally {
        client.release();
    }
};

module.exports = { replace };