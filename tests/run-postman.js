const { execFile } = require("node:child_process");
const { promisify } = require("node:util");
const { randomUUID } = require("node:crypto");
const { once } = require("node:events");
const app = require("../app");
const { pool } = require("../config/database");

async function run() {
    const email = "postman-" + randomUUID() + "@example.invalid";
    const server = app.listen(0, "127.0.0.1");
    try {
        await once(server, "listening");
        const { stdout } = await promisify(execFile)("postman", [
            "collection", "run", "tests/auth.postman_collection.json",
            "--env-var", "baseUrl=http://127.0.0.1:" + server.address().port,
            "--env-var", "auditEmail=" + email
        ], { windowsHide: true, timeout: 60000 });
        console.log(stdout);
        const result = await pool.query(
            "SELECT refresh_token_hash IS NULL AS revoked FROM users WHERE email=$1", [email]
        );
        if (!result.rows[0]?.revoked) throw new Error("Revocation failed");
        console.log("PostgreSQL refresh_token_hash NULL verified");
    } finally {
        server.close();
        await pool.query("DELETE FROM users WHERE email=$1", [email]);
    }
}

run().catch(error => {
    console.error("Postman test failed", error.code || error.name);
    process.exitCode = 1;
}).finally(() => pool.end());
