const router = require("express").Router();
const Studio = require("../controllers/studio.controller");
const { authenticate } = require("../middleware/auth.middleware");
const { adminOnly } = require("../middleware/role.middleware");

router.get("/studios", authenticate, adminOnly, Studio.list);

module.exports = router;