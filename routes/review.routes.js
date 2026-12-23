const router = require("express").Router();
const Review = require("../controllers/review.controller");

const {
    authenticate
} = require("../middleware/auth.middleware");

const {
    adminOnly,
    authenticatedRoles
} = require("../middleware/role.middleware");

router.get(
    "/anime/:id/reviews",
    authenticate,
    authenticatedRoles,
    Review.listPublic
);

router.post(
    "/anime/:id/reviews",
    authenticate,
    authenticatedRoles,
    Review.create
);

router.get(
    "/reviews/me",
    authenticate,
    authenticatedRoles,
    Review.listMine
);

router.get(
    "/admin/reviews",
    authenticate,
    adminOnly,
    Review.listAdmin
);

router.get(
    "/reviews/:id",
    authenticate,
    authenticatedRoles,
    Review.detail
);

router.put(
    "/reviews/:id",
    authenticate,
    authenticatedRoles,
    Review.update
);

router.delete(
    "/reviews/:id",
    authenticate,
    authenticatedRoles,
    Review.remove
);

module.exports = router;