const router = require("express").Router();

const Watchlist = require(
    "../controllers/watchlist.controller"
);

const { authenticate } = require(
    "../middleware/auth.middleware"
);

const {
    adminOnly,
    authenticatedRoles
} = require("../middleware/role.middleware");

const service = require("../services/watchlist.service");
const { handle } = require("../utils/api");

const createAdmin = handle(
    async (req) => {
        const context = {
            user: req.user,
            query: { scope: "admin" },
            body: {
                ...(req.body || {}),
                user_id: req.params.userId
            }
        };

        return service.create(context);
    },
    201,
    "Watchlist pengguna berhasil ditambahkan"
);

const createPersonal = handle(
    async (req) => {
        return service.create({
            user: req.user,
            query: {},
            body: req.body
        });
    },
    201,
    "Anime berhasil ditambahkan ke watchlist"
);

router.get(
    "/watchlist",
    authenticate,
    authenticatedRoles,
    Watchlist.listMine
);

router.get(
    "/watchlist/me",
    authenticate,
    authenticatedRoles,
    Watchlist.listMine
);

router.get(
    "/admin/watchlists",
    authenticate,
    adminOnly,
    Watchlist.listAdmin
);

router.post(
    "/admin/users/:userId/watchlist/items",
    authenticate,
    adminOnly,
    createAdmin
);

router.post(
    "/watchlist/items",
    authenticate,
    authenticatedRoles,
    createPersonal
);

router.get(
    "/watchlist/items/:id",
    authenticate,
    authenticatedRoles,
    Watchlist.detail
);

router.put(
    "/watchlist/items/:id",
    authenticate,
    authenticatedRoles,
    Watchlist.update
);

router.delete(
    "/watchlist/items/:id",
    authenticate,
    authenticatedRoles,
    Watchlist.remove
);

module.exports = router;