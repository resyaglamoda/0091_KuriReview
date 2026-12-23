const test = require("node:test");
const assert = require("node:assert/strict");
const { randomUUID } = require("node:crypto");
const { once } = require("node:events");
const { performance } = require("node:perf_hooks");
const bcrypt = require("bcryptjs");

const app = require("../app");
const { pool } = require("../config/database");
const { deleteLocalPoster } = require("../services/poster.service");

test("Additional and performance testing", async (t) => {

    const tag = randomUUID();
    const password = randomUUID();

    const adminEmail = `extra-admin-${tag}@example.invalid`;
    const userEmail = `extra-user-${tag}@example.invalid`;
    const otherEmail = `extra-other-${tag}@example.invalid`;

    const emails = [adminEmail, userEmail, otherEmail];

    const server = app.listen(0, "127.0.0.1");

    let genreId;
    let animeId;
    let userId;
    let adminToken;
    let userToken;
    let otherToken;

    const posters = new Set();

    t.after(async () => {
        try {
            if (genreId) {
                const removed = await pool.query(
                    "DELETE FROM anime WHERE genre_id=$1 RETURNING poster_path",
                    [genreId]
                );

                for (const row of removed.rows) {
                    if (row.poster_path) {
                        posters.add(row.poster_path);
                    }
                }

                await pool.query(
                    "DELETE FROM genres WHERE genre_id=$1",
                    [genreId]
                );
            }

            await pool.query(
                "DELETE FROM users WHERE email=ANY($1::text[])",
                [emails]
            );

            for (const poster of posters) {
                await deleteLocalPoster(poster);
            }

            console.log("PASS: Temporary data cleaned");

        } finally {
            server.close();
            await pool.end();
        }
    });

    await once(server, "listening");

    const base = "http://127.0.0.1:" +
        server.address().port;

    async function request(method, path, expected, token, body) {

        const headers = {};

        if (token) {
            headers.Authorization = "Bearer " + token;
        }

        let payload;

        if (body instanceof FormData) {
            payload = body;
        } else if (body !== undefined) {
            headers["Content-Type"] = "application/json";
            payload = JSON.stringify(body);
        }

        const response = await fetch(base + path, {
            method,
            headers,
            body: payload
        });

        const json = await response.json();

        assert.equal(
            response.status,
            expected,
            `${method} ${path}: ${json.message || ""}`
        );

        assert.equal(json.success, response.ok);

        console.log(
            `PASS ${response.status} ${method} ${path}`
        );

        return json.data;
    }

    const post = (path, status, token, body) =>
        request("POST", path, status, token, body);

    const put = (path, status, token, body) =>
        request("PUT", path, status, token, body);

    const get = (path, status, token) =>
        request("GET", path, status, token);

    const del = (path, status, token) =>
        request("DELETE", path, status, token);

    // =====================================
    // SETUP TEMPORARY TEST DATA
    // =====================================

    const passwordHash = await bcrypt.hash(password, 12);

    for (const [name, email, role] of [
        ["Extra Admin", adminEmail, "ADMIN"],
        ["Extra User", userEmail, "USER"],
        ["Other User", otherEmail, "USER"]
    ]) {

        const result = await pool.query(
            `INSERT INTO users
             (name,email,password_hash,role)
             VALUES ($1,$2,$3,$4)
             RETURNING user_id`,
            [name, email, passwordHash, role]
        );

        if (email === userEmail) {
            userId = result.rows[0].user_id;
        }
    }

    async function login(email, pass = password) {
        return post(
            "/api/auth/login",
            200,
            null,
            { email, password: pass }
        );
    }

    adminToken = (await login(adminEmail)).access_token;
    userToken = (await login(userEmail)).access_token;
    otherToken = (await login(otherEmail)).access_token;

    const genre = await post(
        "/api/admin/genres",
        201,
        adminToken,
        {
            name: "Performance " + tag,
            description: "Temporary test data"
        }
    );

    genreId = genre.genre_id;

    const anime = await post(
        "/api/admin/anime",
        201,
        adminToken,
        {
            title: "Extra Anime " + tag,
            genre_id: genreId,
            synopsis: "Temporary anime",
            season_year: 2026,
            airing_status: "COMPLETED"
        }
    );

    animeId = anime.anime_id;

    // =====================================
    // 1. POSTER FORMATS AND VALIDATION
    // =====================================

    await t.test("JPEG WebP and poster validation", async () => {

        const path = "/api/admin/anime/" +
            animeId + "/poster";

        const jpeg = Buffer.from(
            "/9j/4AAQSkZJRgABAQAAAQABAAD/2wBDAP//////////////////////////////////////////////////////////////////////////////////////2wBDAf//////////////////////////////////////////////////////////////////////////////////////wAARCAABAAEDASIAAhEBAxEB/8QAFQABAQAAAAAAAAAAAAAAAAAAAAX/xAAUEAEAAAAAAAAAAAAAAAAAAAAA/9oADAMBAAIQAxAAAAF//8QAFBABAAAAAAAAAAAAAAAAAAAAAP/aAAgBAQABBQJ//8QAFBEBAAAAAAAAAAAAAAAAAAAAAP/aAAgBAwEBPwF//8QAFBEBAAAAAAAAAAAAAAAAAAAAAP/aAAgBAgEBPwF//8QAFBABAAAAAAAAAAAAAAAAAAAAAP/aAAgBAQAGPwJ//8QAFBABAAAAAAAAAAAAAAAAAAAAAP/aAAgBAQABPyF//9oADAMBAAIAAwAAABD/xAAUEQEAAAAAAAAAAAAAAAAAAAAA/9oACAEDAQE/EB//xAAUEQEAAAAAAAAAAAAAAAAAAAAA/9oACAECAQE/EB//xAAUEAEAAAAAAAAAAAAAAAAAAAAA/9oACAEBAAE/EB//2Q==",
            "base64"
        );

        const webp = Buffer.from(
            "UklGRiIAAABXRUJQVlA4IBYAAAAwAQCdASoBAAEADsD+JaQAA3AAAAAA",
            "base64"
        );

        const png = Buffer.from(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jP1sAAAAASUVORK5CYII=",
            "base64"
        );

        function form(buffer, type, filename) {
            const data = new FormData();

            data.append(
                "poster",
                new Blob([buffer], { type }),
                filename
            );

            return data;
        }

        for (const [buffer, type, filename] of [
            [jpeg, "image/jpeg", "test.jpg"],
            [webp, "image/webp", "test.webp"],
            [png, "image/png", "test.png"]
        ]) {

            const uploaded = await post(
                path,
                200,
                adminToken,
                form(buffer, type, filename)
            );

            posters.add(uploaded.poster_path);

            const image = await fetch(
                base + uploaded.poster_path
            );

            assert.equal(image.status, 200);
            assert.equal(
                image.headers.get("content-type"),
                type
            );

            const bytes = Buffer.from(
                await image.arrayBuffer()
            );

            assert.deepEqual(bytes, buffer);

            console.log("PASS FORMAT: " + filename);
        }

        await post(
            path,
            400,
            adminToken,
            form(png, "image/png", "fake.exe")
        );

        await post(
            path,
            400,
            adminToken,
            form(png, "image/jpeg", "fake.jpg")
        );

        await post(
            path,
            400,
            adminToken,
            form(
                Buffer.alloc(5 * 1024 * 1024 + 1),
                "image/png",
                "oversize.png"
            )
        );

        console.log("PASS: Poster size limit 5 MB");

        await del(path, 200, adminToken);
    });

    // =====================================
    // 2. PERSONAL REVIEW DELETE
    // =====================================

    await t.test("Personal and admin review deletion", async () => {

        const path = "/api/anime/" +
            animeId + "/reviews";

        const review = await post(
            path,
            201,
            userToken,
            {
                rating: 8,
                review_text: "Temporary review"
            }
        );

        const reviewPath = "/api/reviews/" +
            review.review_id;

        await del(reviewPath, 403, otherToken);

        await del(
            reviewPath + "?scope=admin",
            403,
            userToken
        );

        await del(reviewPath, 200, userToken);

        const reviews = await get(
            path,
            200,
            userToken
        );

        assert.ok(
            !reviews.some(
                r => r.review_id === review.review_id
            )
        );

        const second = await post(
            path,
            201,
            userToken,
            {
                rating: 9,
                review_text: "Admin deletion test"
            }
        );

        await del(
            "/api/reviews/" +
            second.review_id + "?scope=admin",
            200,
            adminToken
        );

        const result = await pool.query(
            "SELECT review_id FROM reviews WHERE review_id=$1",
            [second.review_id]
        );

        assert.equal(result.rowCount, 0);
    });

    // =====================================
    // 3. PERSONAL WATCHLIST DELETE
    // =====================================

    await t.test("Personal watchlist deletion", async () => {

        const item = await post(
            "/api/watchlist/items",
            201,
            userToken,
            { anime_id: animeId }
        );

        const path = "/api/watchlist/items/" +
            item.watchlist_item_id;

        await del(path, 404, otherToken);

        await del(
            path + "?scope=admin",
            403,
            userToken
        );

        await del(path, 200, userToken);

        const list = await get(
            "/api/watchlist",
            200,
            userToken
        );

        assert.ok(
            !list.some(
                w => w.watchlist_item_id ===
                    item.watchlist_item_id
            )
        );
    });

    // =====================================
    // 4. ADMIN PASSWORD UPDATE
    // =====================================

    await t.test("Admin password update and token revocation", async () => {

        const oldSession = await login(userEmail);
        const newPassword = randomUUID();

        await put(
            "/api/admin/users/" + userId,
            403,
            userToken,
            { password: newPassword }
        );

        await put(
            "/api/admin/users/" + userId,
            200,
            adminToken,
            { password: newPassword }
        );

        await post(
            "/api/auth/login",
            401,
            null,
            {
                email: userEmail,
                password
            }
        );

        await post(
            "/api/auth/refresh",
            401,
            null,
            {
                refresh_token: oldSession.refresh_token
            }
        );

        const result = await pool.query(
            `SELECT password_hash,refresh_token_hash
             FROM users WHERE user_id=$1`,
            [userId]
        );

        assert.ok(
            await bcrypt.compare(
                newPassword,
                result.rows[0].password_hash
            )
        );

        assert.equal(
            result.rows[0].refresh_token_hash,
            null
        );

        userToken = (
            await login(userEmail, newPassword)
        ).access_token;
    });

    // =====================================
    // 5. PERFORMANCE TEST WITH 100 ANIME
    // =====================================

    await t.test("Catalog performance with 100 anime", async () => {

        await pool.query(
            `INSERT INTO anime
             (genre_id,title,synopsis,season_year,airing_status)
             SELECT
                 $1::bigint,
                 $2::text || ' ' || n::text,
                 'Temporary performance data',
                 2026,
                 'COMPLETED'
             FROM generate_series(1,100) AS n`,
            [genreId, "Benchmark " + tag]
        );

        const cases = [
            {
                name: "Full catalog",
                path: "/api/anime"
            },
            {
                name: "Search anime",
                path: "/api/anime?search=" +
                    encodeURIComponent("Benchmark " + tag)
            },
            {
                name: "Filter genre",
                path: "/api/anime?genreId=" + genreId
            },
            {
                name: "Search and filter",
                path: "/api/anime?search=" +
                    encodeURIComponent("Benchmark " + tag) +
                    "&genreId=" + genreId
            }
        ];

        console.log("");
        console.log("====================================");
        console.log("KURIREVIEW PERFORMANCE TEST");
        console.log("Temporary benchmark records: 100");
        console.log("Concurrent clients: 1");
        console.log("Target response time: <= 3000 ms");
        console.log("====================================");

        for (const item of cases) {

            const times = [];

            for (let i = 0; i < 5; i++) {

                const start = performance.now();

                const data = await get(
                    item.path,
                    200,
                    userToken
                );

                const elapsed =
                    performance.now() - start;

                times.push(elapsed);

                const benchmark = data.filter(
                    anime => anime.title.startsWith(
                        "Benchmark " + tag + " "
                    )
                );

                assert.equal(benchmark.length, 100);

                assert.ok(
                    elapsed <= 3000,
                    `${item.name} exceeded 3000 ms`
                );
            }

            const average = times.reduce(
                (sum, value) => sum + value,
                0
            ) / times.length;

            const maximum = Math.max(...times);

            console.log(
                `PASS PERFORMANCE: ${item.name}` +
                ` | AVG ${average.toFixed(2)} ms` +
                ` | MAX ${maximum.toFixed(2)} ms`
            );
        }

        console.log("====================================");
        console.log("ALL PERFORMANCE TARGETS PASSED");
        console.log("====================================");
    });
});