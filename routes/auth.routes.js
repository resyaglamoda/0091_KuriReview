
const express = require("express");

const AuthController = require("../controllers/auth.controller");

const {
    authenticate
} = require("../middleware/auth.middleware");

const {
    authenticatedRoles
} = require("../middleware/role.middleware");

const router = express.Router();

// Registrasi akun pengguna baru
router.post("/register", AuthController.register);

// Login pengguna dan admin
router.post("/login", AuthController.login);

// Memperbarui access token dan refresh token
router.post("/refresh", AuthController.refresh);

// Logout dan mencabut refresh token
router.post("/logout", AuthController.logout);

// Mendapatkan informasi pengguna yang sedang login
router.get(
    "/me",
    authenticate,
    authenticatedRoles,
    AuthController.profile
);

module.exports = router;
