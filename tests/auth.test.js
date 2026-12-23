const test = require("node:test");
const assert = require("node:assert/strict");
const { randomUUID, createHash } = require("node:crypto");
const { once } = require("node:events");
const jwt = require("jsonwebtoken");
const bcrypt = require("bcryptjs");
const app = require("../app");
const { pool } = require("../config/database");

test("HTTP authentication with PostgreSQL", async (t) => {
    const server = app.listen(0, "127.0.0.1");
    const email = "audit-" + randomUUID() + "@example.invalid";
    const admin = "admin-" + email;
    const password = randomUUID();
    const credentials = { email, password };
    const account = { ...credentials, name: "Éva O’Neil-Sari" };
    t.after(async () => {
        server.close();
        try {
            await pool.query("DELETE FROM users WHERE email IN ($1,$2)", [email, admin]);
        } finally {
            await pool.end();
        }
    });
    await once(server, "listening");
    const base = "http://127.0.0.1:" + server.address().port;
    async function request(path, expected, body, token) {
        const headers = { "Content-Type": "application/json" };
        if (token) headers.Authorization = "Bearer " + token;
        const res = await fetch(base + path, {
            headers, method: body ? "POST" : "GET", body: body ? JSON.stringify(body) : undefined
        });
        const json = await res.json();
        if (expected) assert.equal(res.status, expected, path);
        assert.equal(json.success, res.ok);
        assert.ok(!/password|refresh_token_hash/i.test(JSON.stringify(json.data || {})));
        return expected ? json.data : { status: res.status, data: json.data };
    }
    const post = (action, body, status = 200) => request("/api/auth/" + action, status, body);
    const profile = (token, status = 200) => request("/api/users/me", status, null, token);
    const refresh = (refresh_token, status) => post("refresh", { refresh_token }, status);
    const logout = (refresh_token, status) => post("logout", { refresh_token }, status);
    const row = async () => (await pool.query(
        "SELECT password_hash,refresh_token_hash FROM users WHERE email=$1", [email]
    )).rows[0];
    const hash = token => createHash("sha256").update(token).digest("hex");

    for (const path of ["/", "/api/health", "/api/health/database"]) await request(path, 200);
    await post("register", {}, 400);
    for (const invalid of [
        { name: "User123" }, { name: "a".repeat(101) }, { email: "invalid" },
        { email: "a@b..com" }, { email: "a".repeat(150) + "@example.com" },
        { password: "1234567" }, { password: "😀".repeat(4) }, { password: "é".repeat(37) }
    ]) await post("register", { ...account, ...invalid }, 400);
    const user = await post("register", {
        ...account, email: email.toUpperCase(), role: "ADMIN", is_active: false
    }, 201);
    assert.equal(user.email, email);
    assert.equal(typeof user.user_id, "string");
    assert.equal(user.role, "USER");
    assert.equal(user.is_active, true);
    assert.ok(await bcrypt.compare(password, (await row()).password_hash));
    await post("register", account, 409);
    await post("login", { email, password: randomUUID() }, 401);
    await post("login", { email: "a\0b", password }, 401);
    await pool.query("INSERT INTO users(name,email,password_hash,role) VALUES ($1,$2,$3,'ADMIN')",
        ["Audit Admin", admin, await bcrypt.hash(password, 12)]);
    const staff = await post("login", { email: admin, password });
    assert.equal((await profile(staff.access_token)).role, "ADMIN");
    await pool.query("UPDATE users SET role='USER', updated_at=now() WHERE email=$1", [admin]);
    assert.equal((await profile(staff.access_token)).role, "USER");
    const old = await post("login", credentials);
    const session = await post("login", credentials);
    await refresh(old.refresh_token, 401);
    const { access_token: access, refresh_token: token } = session;
    for (const [value, ttl] of [[access, 900], [token, 604800]]) {
        const claims = jwt.decode(value);
        assert.equal(claims.exp - claims.iat, ttl);
        assert.ok(claims.jti);
    }
    assert.ok((await row()).refresh_token_hash === hash(token));
    const me = await profile(access);
    assert.equal(me.user_id, user.user_id);
    assert.deepEqual(me, await request("/api/auth/me", 200, null, access));
    await profile(null, 401);
    await profile("invalid", 401);
    await profile(token, 401);
    const expired = jwt.sign({ user_id: user.user_id, type: "access" },
        process.env.JWT_ACCESS_SECRET, { expiresIn: -1 });
    await profile(expired, 401);
    await refresh("invalid", 401);
    await refresh(access, 401);
    await logout("invalid", 401);
    const results = await Promise.all([refresh(token, null), refresh(token, null)]);
    assert.deepEqual(results.map(r => r.status).sort(), [200, 401]);
    const rotated = results.find(r => r.status === 200).data;
    assert.ok(rotated.refresh_token !== token && rotated.access_token !== access);
    await profile(rotated.access_token);
    await refresh(token, 401);
    await logout(token, 401);
    assert.ok((await row()).refresh_token_hash === hash(rotated.refresh_token));
    await logout(rotated.refresh_token);
    assert.ok((await row()).refresh_token_hash === null);
    await refresh(rotated.refresh_token, 401);
    await logout(rotated.refresh_token, 401);
    await profile(rotated.access_token);
    const active = await post("login", credentials);
    await pool.query("UPDATE users SET is_active=false, updated_at=now() WHERE email=$1", [email]);
    assert.ok((await row()).refresh_token_hash === null);
    await profile(active.access_token, 403);
    await refresh(active.refresh_token, 401);
    await post("login", credentials, 403);
});
