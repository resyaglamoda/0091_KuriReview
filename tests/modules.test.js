const test = require("node:test");
const assert = require("node:assert/strict");
const { randomUUID } = require("node:crypto");
const { once } = require("node:events");
const bcrypt = require("bcryptjs");
const app = require("../app");
const { pool } = require("../config/database");

test("KuriReview backend integration", async (t) => {
    const server = app.listen(0, "127.0.0.1");
    const tag = randomUUID();
    const password = randomUUID();

    const email = `test-${tag}@example.invalid`;
    const adminEmail = `admin-${tag}@example.invalid`;
    const otherEmail = `other-${tag}@example.invalid`;

    const genreName = `Test Genre ${tag}`;
    const animeTitle = `Test Anime ${tag}`;

    let adminToken;
    let userToken;
    let otherToken;

    let adminId;
    let userId;
    let otherId;
    let genreId;
    let animeId;
    let reviewId;
    let watchlistId;
    let otherWatchlistId;
    let studioId;
    let posterPath;

    t.after(async () => {
        try {
            if (animeId && adminToken) {
                await fetch(
                    base + "/api/admin/anime/" + animeId,
                    {
                        method: "DELETE",
                        headers: {
                            Authorization: "Bearer " + adminToken
                        }
                    }
                ).catch(() => {});
            }

            await pool.query(
                "DELETE FROM anime WHERE title = $1",
                [animeTitle]
            );

            await pool.query(
                "DELETE FROM genres WHERE name IN ($1,$2)",
                [genreName, genreName + " Updated"]
            );

            await pool.query(
                "DELETE FROM users WHERE email IN ($1,$2,$3)",
                [email, adminEmail, otherEmail]
            );

            if (posterPath) {
                await require("../services/poster.service")
                    .deleteLocalPoster(posterPath);
            }

            console.log("Temporary test data cleaned");

        } finally {
            server.close();
            await pool.end();
        }
    });

    await once(server, "listening");

    const base = "http://127.0.0.1:" +
        server.address().port;

    async function request(
        method,
        path,
        expected,
        token,
        body
    ) {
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

        assert.ok(
            !/"password_hash"|"refresh_token_hash"/i.test(
                JSON.stringify(json.data || {})
            )
        );

        console.log(
            `PASS ${response.status} ${method} ${path}`
        );

        return json.data;
    }

    const get = (path, status, token) =>
        request("GET", path, status, token);

    const post = (path, status, token, body) =>
        request("POST", path, status, token, body);

    const put = (path, status, token, body) =>
        request("PUT", path, status, token, body);

    const del = (path, status, token) =>
        request("DELETE", path, status, token);

    // =====================================
    // 1. AUTHENTICATION SETUP
    // =====================================

    await t.test("Authentication setup", async () => {
        await get("/api/health", 200);
        await get("/api/health/database", 200);

        const user = await post(
            "/api/auth/register",
            201,
            null,
            {
                name: "Test User",
                email,
                password
            }
        );

        userId = user.user_id;

        const other = await post(
            "/api/auth/register",
            201,
            null,
            {
                name: "Other User",
                email: otherEmail,
                password
            }
        );

        otherId = other.user_id;

        const admin = await pool.query(
            `INSERT INTO users
                (name,email,password_hash,role)
             VALUES ($1,$2,$3,'ADMIN')
             RETURNING user_id`,
            [
                "Test Admin",
                adminEmail,
                await bcrypt.hash(password, 12)
            ]
        );

        adminId = admin.rows[0].user_id;

        const login = async (email) =>
            post("/api/auth/login", 200, null, {
                email,
                password
            });

        adminToken = (await login(adminEmail)).access_token;
        userToken = (await login(email)).access_token;
        otherToken = (await login(otherEmail)).access_token;

        await get("/api/users/me", 200, userToken);
        await get("/api/anime", 401);
    });

    // =====================================
    // 2. GENRE
    // =====================================

    await t.test("Genre CRUD and permissions", async () => {
        const body = {
            name: genreName,
            description: "Integration test genre"
        };

        await post(
            "/api/admin/genres",
            403,
            userToken,
            body
        );

        const genre = await post(
            "/api/admin/genres",
            201,
            adminToken,
            body
        );

        genreId = genre.genre_id;

        await post(
            "/api/admin/genres",
            409,
            adminToken,
            body
        );

        const list = await get(
            "/api/genres?search=" + tag,
            200,
            userToken
        );

        assert.ok(list.some(
            g => g.genre_id === genreId
        ));

        await put(
            "/api/admin/genres/" + genreId,
            200,
            adminToken,
            {
                name: genreName + " Updated",
                description: "Updated"
            }
        );
    });

    // =====================================
    // 3. STUDIO
    // =====================================

    await t.test("Studio reference", async () => {
        await get("/api/studios", 403, userToken);

        const studios = await get(
            "/api/studios",
            200,
            adminToken
        );

        assert.ok(studios.length > 0);

        studioId = studios[0].studio_id;
    });

    // =====================================
    // 4. ANIME
    // =====================================

    await t.test("Anime CRUD and catalog", async () => {
        const body = {
            title: animeTitle,
            genre_id: genreId,
            studio_id: studioId,
            synopsis: "Temporary test anime",
            season_year: 2026,
            airing_status: "COMPLETED"
        };

        await post(
            "/api/admin/anime",
            403,
            userToken,
            body
        );

        const anime = await post(
            "/api/admin/anime",
            201,
            adminToken,
            body
        );

        animeId = anime.anime_id;

        assert.equal(anime.average_rating, null);

        const list = await get(
            "/api/anime?search=" + tag +
            "&genreId=" + genreId,
            200,
            userToken
        );

        assert.ok(list.some(
            a => a.anime_id === animeId
        ));

        await get(
            "/api/anime/" + animeId,
            200,
            userToken
        );

        await put(
            "/api/admin/anime/" + animeId,
            200,
            adminToken,
            {
                ...body,
                synopsis: "Updated synopsis"
            }
        );

        await del(
            "/api/admin/genres/" + genreId,
            409,
            adminToken
        );
    });

    // =====================================
    // 5. REVIEW
    // =====================================

    await t.test("Review, rating and moderation", async () => {
        const path = "/api/anime/" +
            animeId + "/reviews";

        await post(path, 400, userToken, {
            rating: 11
        });

        const review = await post(
            path,
            201,
            userToken,
            {
                rating: 8,
                review_text: "Good anime"
            }
        );

        reviewId = review.review_id;

        await post(path, 409, userToken, {
            rating: 9
        });

        await get(path, 200, otherToken);
        await get("/api/reviews/me", 200, userToken);

        await put(
            "/api/reviews/" + reviewId,
            403,
            otherToken,
            { rating: 5 }
        );

        await put(
            "/api/reviews/" + reviewId,
            200,
            userToken,
            { rating: 9 }
        );

        let anime = await get(
            "/api/anime/" + animeId,
            200,
            userToken
        );

        assert.equal(Number(anime.average_rating), 9);

        await get("/api/admin/reviews", 403, userToken);
        await get("/api/admin/reviews", 200, adminToken);

        await put(
            "/api/reviews/" + reviewId + "?scope=admin",
            200,
            adminToken,
            { status: "HIDDEN" }
        );

        const reviews = await get(path, 200, userToken);

        assert.ok(!reviews.some(
            r => r.review_id === reviewId
        ));

        anime = await get(
            "/api/anime/" + animeId,
            200,
            userToken
        );

        assert.equal(anime.average_rating, null);

        await put(
            "/api/reviews/" + reviewId + "?scope=admin",
            200,
            adminToken,
            { status: "ACTIVE" }
        );
    });

    // =====================================
    // 6. WATCHLIST
    // =====================================

    await t.test("Watchlist and ownership", async () => {
        const item = await post(
            "/api/watchlist/items",
            201,
            userToken,
            { anime_id: animeId }
        );

        watchlistId = item.watchlist_item_id;

        assert.equal(
            item.watch_status,
            "PLAN_TO_WATCH"
        );

        await post(
            "/api/watchlist/items",
            409,
            userToken,
            { anime_id: animeId }
        );

        await put(
            "/api/watchlist/items/" + watchlistId,
            200,
            userToken,
            { watch_status: "WATCHING" }
        );

        await put(
            "/api/watchlist/items/" + watchlistId,
            404,
            otherToken,
            { watch_status: "COMPLETED" }
        );

        await put(
            "/api/watchlist/items/" + watchlistId,
            400,
            userToken,
            { watch_status: "INVALID" }
        );

        const list = await get(
            "/api/watchlist?search=" + tag,
            200,
            userToken
        );

        assert.ok(list.some(
            w => w.watchlist_item_id === watchlistId
        ));

        await get(
            "/api/admin/watchlists",
            403,
            userToken
        );

        await get(
            "/api/admin/watchlists?userId=" + userId,
            200,
            adminToken
        );

        const otherItem = await post(
            "/api/admin/users/" +
            otherId + "/watchlist/items",
            201,
            adminToken,
            { anime_id: animeId }
        );

        otherWatchlistId = otherItem.watchlist_item_id;

        await put(
            "/api/watchlist/items/" +
            otherWatchlistId + "?scope=admin",
            200,
            adminToken,
            { watch_status: "COMPLETED" }
        );

        await del(
            "/api/watchlist/items/" +
            otherWatchlistId + "?scope=admin",
            200,
            adminToken
        );
    });

    // =====================================
    // 7. POSTER
    // =====================================

    await t.test("Poster upload and validation", async () => {
        const path = "/api/admin/anime/" +
            animeId + "/poster";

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

        await post(
            path,
            403,
            userToken,
            form(png, "image/png", "test.png")
        );

        await post(
            path,
            400,
            adminToken,
            form(
                Buffer.from("Not an image"),
                "image/png",
                "invalid.png"
            )
        );

        const uploaded = await post(
            path,
            200,
            adminToken,
            form(png, "image/png", "test.png")
        );

        posterPath = uploaded.poster_path;

        assert.ok(
            posterPath.startsWith("/uploads/posters/")
        );

        const image = await fetch(base + posterPath);

        assert.equal(image.status, 200);

        assert.equal(
            image.headers.get("content-type"),
            "image/png"
        );

        assert.equal(
            image.headers.get("x-content-type-options"),
            "nosniff"
        );

        const replacement = await post(
            path,
            200,
            adminToken,
            form(png, "image/png", "replacement.png")
        );

        const oldPath = posterPath;
        posterPath = replacement.poster_path;

        assert.notEqual(oldPath, posterPath);

        assert.equal(
            (await fetch(base + oldPath)).status,
            404
        );
    });

    // =====================================
    // 8. ADMIN USER MANAGEMENT
    // =====================================

    await t.test("Admin account management", async () => {
        await get("/api/admin/users", 403, userToken);

        await get(
            "/api/admin/users?search=" + tag,
            200,
            adminToken
        );

        await get(
            "/api/admin/users/" + userId,
            200,
            adminToken
        );

        await put(
            "/api/admin/users/" + adminId,
            403,
            adminToken,
            { role: "USER" }
        );

        await put(
            "/api/admin/users/" + adminId,
            403,
            adminToken,
            { is_active: false }
        );

        await del(
            "/api/admin/users/" + adminId,
            403,
            adminToken
        );

        await put(
            "/api/admin/users/" + otherId,
            200,
            adminToken,
            { is_active: false }
        );

        await get(
            "/api/users/me",
            403,
            otherToken
        );

        const result = await pool.query(
            `SELECT refresh_token_hash
             FROM users
             WHERE user_id = $1`,
            [otherId]
        );

        assert.equal(
            result.rows[0].refresh_token_hash,
            null
        );

        await put(
            "/api/admin/users/" + otherId,
            200,
            adminToken,
            { is_active: true }
        );

        await del(
            "/api/admin/users/" + otherId,
            200,
            adminToken
        );

        const created = await post(
            "/api/admin/users",
            201,
            adminToken,
            {
                name: "Created User",
                email: otherEmail,
                password,
                role: "USER",
                is_active: true
            }
        );

        await post(
            "/api/admin/users",
            409,
            adminToken,
            {
                name: "Duplicate User",
                email: otherEmail,
                password
            }
        );

        await del(
            "/api/admin/users/" + created.user_id,
            200,
            adminToken
        );
    });

    // =====================================
    // 9. DELETE AND DATABASE CASCADE
    // =====================================

    await t.test("Delete anime and cascade integrity", async () => {
        await del(
            "/api/admin/anime/" + animeId,
            403,
            userToken
        );

        await del(
            "/api/admin/anime/" + animeId,
            200,
            adminToken
        );

        await get(
            "/api/anime/" + animeId,
            404,
            userToken
        );

        const reviews = await pool.query(
            "SELECT review_id FROM reviews WHERE anime_id=$1",
            [animeId]
        );

        const watchlist = await pool.query(
            "SELECT watchlist_item_id FROM watchlist_items WHERE anime_id=$1",
            [animeId]
        );

        assert.equal(reviews.rowCount, 0);
        assert.equal(watchlist.rowCount, 0);

        if (posterPath) {
            assert.equal(
                (await fetch(base + posterPath)).status,
                404
            );
        }

        await del(
            "/api/admin/genres/" + genreId,
            200,
            adminToken
        );
    });
});