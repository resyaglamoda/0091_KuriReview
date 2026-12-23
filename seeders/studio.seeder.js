require("dotenv").config();
const { pool } = require("../config/database");

const studios = [
    "MAPPA",
    "Ufotable",
    "Bones",
    "Madhouse",
    "Wit Studio",
    "Kyoto Animation",
    "A-1 Pictures",
    "CloverWorks",
    "Production I.G",
    "Toei Animation",
    "Pierrot",
    "Sunrise",
    "Trigger",
    "David Production",
    "White Fox"
];

async function seed() {
    try {
        for (const name of studios) {
            await pool.query(
                `INSERT INTO studios (name)
                 VALUES ($1)
                 ON CONFLICT (name) DO NOTHING`,
                [name]
            );
        }

        console.log("Studio seeder completed");
    } catch (error) {
        console.error("Seeder failed:", error.code || "internal");
        process.exitCode = 1;
    } finally {
        await pool.end();
    }
}

seed();