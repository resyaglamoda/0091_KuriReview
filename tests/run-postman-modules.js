const { execFile } = require("node:child_process");
const { promisify } = require("node:util");
const { randomUUID } = require("node:crypto");
const { once } = require("node:events");
const fs = require("node:fs");
const bcrypt = require("bcryptjs");

const app = require("../app");
const { pool } = require("../config/database");

async function run() {

    const tag = randomUUID();
    const password = randomUUID();

    const adminEmail = `pm-admin-${tag}@example.invalid`;
    const userEmail = `pm-user-${tag}@example.invalid`;
    const managedEmail = `pm-managed-${tag}@example.invalid`;

    const genreName = "Postman-Genre-" + tag;
    const animeTitle = "Postman-Anime-" + tag;

    const emails = [
        adminEmail,
        userEmail,
        managedEmail
    ];

    const server = app.listen(0, "127.0.0.1");

    fs.mkdirSync("docs", { recursive: true });

    try {

        await once(server, "listening");

        const passwordHash = await bcrypt.hash(password, 12);

        await pool.query(
            `INSERT INTO users
             (name,email,password_hash,role,is_active)
             VALUES ($1,$2,$3,'ADMIN',true)`,
            ["Postman Admin", adminEmail, passwordHash]
        );

        console.log("====================================");
        console.log("KURIREVIEW POSTMAN MODULE TEST");
        console.log("Temporary admin created");
        console.log("Total requests: 51");
        console.log("====================================");

        const variables = {
            baseUrl: "http://127.0.0.1:" +
                server.address().port,
            adminEmail,
            userEmail,
            managedEmail,
            testPassword: password,
            genreName,
            animeTitle
        };

        const args = [
            "collection",
            "run",
            "tests/modules.postman_collection.json"
        ];

        for (const [key, value] of Object.entries(variables)) {
            args.push("--env-var", `${key}=${value}`);
        }

        try {

            const { stdout } = await promisify(execFile)(
                "postman",
                args,
                {
                    windowsHide: true,
                    timeout: 120000,
                    maxBuffer: 10 * 1024 * 1024
                }
            );

            console.log(stdout);

            fs.writeFileSync(
                "docs/POSTMAN_MODULES_RESULT.txt",
                stdout,
                "utf8"
            );

        } catch (error) {

            const output = [
                error.stdout || "",
                error.stderr || ""
            ].join("\n").split(password).join("[REDACTED]");

            console.log(output);

            fs.writeFileSync(
                "docs/POSTMAN_MODULES_RESULT.txt",
                output,
                "utf8"
            );

            throw new Error("Postman collection failed");
        }

        const remaining = await pool.query(
            "SELECT anime_id FROM anime WHERE title=$1",
            [animeTitle]
        );

        if (remaining.rowCount !== 0) {
            throw new Error("Anime deletion verification failed");
        }

        console.log("PASS: Anime deletion verified in PostgreSQL");

    } finally {

        try {

            await pool.query(
                "DELETE FROM anime WHERE title=$1",
                [animeTitle]
            );

            await pool.query(
                "DELETE FROM genres WHERE name=ANY($1::text[])",
                [[genreName, genreName + " Updated"]]
            );

            await pool.query(
                "DELETE FROM users WHERE email=ANY($1::text[])",
                [emails]
            );

            console.log("PASS: Temporary test data cleaned");

        } finally {

            await new Promise(resolve => server.close(resolve));
            await pool.end();
        }
    }

    console.log("====================================");
    console.log("POSTMAN MODULE TEST COMPLETED");
    console.log("Report: docs/POSTMAN_MODULES_RESULT.txt");
    console.log("====================================");
}

run().catch(error => {
    console.error("FAILED:", error.message);
    process.exitCode = 1;
});