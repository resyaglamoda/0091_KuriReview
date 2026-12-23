const router = require("express").Router();
const Anime = require("../controllers/anime.controller");
const { authenticate } = require("../middleware/auth.middleware");
const {
    adminOnly,
    authenticatedRoles
} = require("../middleware/role.middleware");

router.get("/anime",
    authenticate, authenticatedRoles, Anime.list);

router.get("/anime/:id",
    authenticate, authenticatedRoles, Anime.detail);

router.post("/admin/anime",
    authenticate, adminOnly, Anime.create);

router.put("/admin/anime/:id",
    authenticate, adminOnly, Anime.update);

router.delete("/admin/anime/:id",
    authenticate, adminOnly, Anime.remove);

module.exports = router;