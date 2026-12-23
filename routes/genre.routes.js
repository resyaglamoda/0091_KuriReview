const router = require("express").Router();
const Genre = require("../controllers/genre.controller");
const { authenticate } = require("../middleware/auth.middleware");
const {
    adminOnly,
    authenticatedRoles
} = require("../middleware/role.middleware");

router.get("/genres",
    authenticate, authenticatedRoles, Genre.list);

router.get("/genres/:id",
    authenticate, authenticatedRoles, Genre.detail);

router.post("/admin/genres",
    authenticate, adminOnly, Genre.create);

router.put("/admin/genres/:id",
    authenticate, adminOnly, Genre.update);

router.delete("/admin/genres/:id",
    authenticate, adminOnly, Genre.remove);

module.exports = router;