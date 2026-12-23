const router = require("express").Router();

const Poster = require(
    "../controllers/poster.controller"
);

const { authenticate } = require(
    "../middleware/auth.middleware"
);

const { adminOnly } = require(
    "../middleware/role.middleware"
);

const { uploadPoster } = require(
    "../middleware/upload.middleware"
);

router.post(
    "/admin/anime/:id/poster",
    authenticate,
    adminOnly,
    uploadPoster,
    Poster.upload
);

router.delete(
    "/admin/anime/:id/poster",
    authenticate,
    adminOnly,
    Poster.remove
);

module.exports = router;