const router = require("express").Router();

const User = require(
    "../controllers/admin-user.controller"
);

const { authenticate } = require(
    "../middleware/auth.middleware"
);

const { adminOnly } = require(
    "../middleware/role.middleware"
);

router.get(
    "/admin/users",
    authenticate,
    adminOnly,
    User.list
);

router.get(
    "/admin/users/:id",
    authenticate,
    adminOnly,
    User.detail
);

router.post(
    "/admin/users",
    authenticate,
    adminOnly,
    User.create
);

router.put(
    "/admin/users/:id",
    authenticate,
    adminOnly,
    User.update
);

router.delete(
    "/admin/users/:id",
    authenticate,
    adminOnly,
    User.remove
);

module.exports = router;