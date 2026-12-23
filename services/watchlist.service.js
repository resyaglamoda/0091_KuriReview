const Watchlist = require("../models/watchlist.model");
const Anime = require("../models/anime.model");
const { pool } = require("../config/database");
const api = require("../utils/api");

const statuses = [
    "PLAN_TO_WATCH",
    "WATCHING",
    "COMPLETED"
];

const validateStatus = (value) => {
    if (!statuses.includes(value)) {
        api.fail(400, "Status watchlist tidak valid");
    }

    return value;
};

const getOwner = (req) => {
    const scope = req.query.scope;

    if (
        scope !== undefined &&
        scope !== "personal" &&
        scope !== "admin"
    ) {
        api.fail(400, "Scope tidak valid");
    }

    if (scope === "admin") {
        if (req.user.role !== "ADMIN") {
            api.fail(403, "Akses khusus ADMIN");
        }

        return null;
    }

    return api.id(req.user.user_id);
};

const getFilter = (query) => {
    if (
        query.status === undefined ||
        query.status === ""
    ) {
        return null;
    }

    return validateStatus(query.status);
};

const listMine = (req) => {
    return Watchlist.findAll(
        api.id(req.user.user_id),
        api.search(req.query.search),
        getFilter(req.query)
    );
};

const listAdmin = (req) => {
    const ownerId = req.query.userId === undefined
        ? null
        : api.id(req.query.userId);

    return Watchlist.findAll(
        ownerId,
        api.search(req.query.search),
        getFilter(req.query)
    );
};

const detail = async (req) => {
    return api.found(
        await Watchlist.findById(
            api.id(req.params.id),
            getOwner(req)
        ),
        "Watchlist tidak ditemukan"
    );
};

const create = async (req) => {
    const body = req.body || {};

    const owner = getOwner(req);

    let userId = owner;

    if (owner === null) {
        userId = api.id(body.user_id);

        const result = await pool.query(
            `SELECT user_id
             FROM users
             WHERE user_id = $1
               AND is_active = TRUE`,
            [userId]
        );

        api.found(
            result.rows[0],
            "Pengguna aktif tidak ditemukan"
        );

    } else if (
        body.user_id !== undefined &&
        String(body.user_id) !== String(owner)
    ) {
        api.fail(403, "Tidak dapat menambahkan watchlist pengguna lain");
    }

    const animeId = api.id(body.anime_id);

    const status = validateStatus(
        body.watch_status === undefined
            ? "PLAN_TO_WATCH"
            : body.watch_status
    );

    api.found(
        await Anime.findById(animeId),
        "Anime tidak ditemukan"
    );

    try {
        return await Watchlist.create(
            userId,
            animeId,
            status
        );
    } catch (error) {
        if (error.code === "23505") {
            api.fail(409, "Anime sudah ada dalam watchlist");
        }

        throw error;
    }
};

const update = async (req) => {
    const body = req.body || {};

    if (
        body.user_id !== undefined ||
        body.anime_id !== undefined
    ) {
        api.fail(400, "Hanya status watchlist yang dapat diubah");
    }

    const status = validateStatus(
        body.watch_status
    );

    return api.found(
        await Watchlist.update(
            api.id(req.params.id),
            getOwner(req),
            status
        ),
        "Watchlist tidak ditemukan"
    );
};

const remove = async (req) => {
    return api.found(
        await Watchlist.remove(
            api.id(req.params.id),
            getOwner(req)
        ),
        "Watchlist tidak ditemukan"
    );
};

module.exports = {
    listMine,
    listAdmin,
    detail,
    create,
    update,
    remove
};