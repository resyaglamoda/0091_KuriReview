
const { verifyAccessToken } = require("../utils/jwt");
const User = require("../models/user.model");

// Middleware autentikasi pengguna
const authenticate = async (req, res, next) => {
    const authorization = req.headers.authorization;

    // Memeriksa Authorization Header
    if (!authorization) {
        return res.status(401).json({
            success: false,
            message: "Access token tidak ditemukan"
        });
    }

    // Memeriksa format Bearer Token
    const parts = authorization.trim().split(/\s+/);

    if (
        parts.length !== 2 ||
        parts[0].toLowerCase() !== "bearer" ||
        !parts[1]
    ) {
        return res.status(401).json({
            success: false,
            message: "Format authorization tidak valid"
        });
    }

    const token = parts[1];

    let decoded;

    // Memverifikasi access token
    try {
        decoded = verifyAccessToken(token);

        if (
            !decoded.user_id ||
            !/^[1-9]\d*$/.test(String(decoded.user_id))
        ) {
            throw new Error("Invalid user ID");
        }

    } catch (error) {
        return res.status(401).json({
            success: false,
            message: "Access token tidak valid atau kedaluwarsa"
        });
    }

    try {
        // Memeriksa pengguna di database
        const user = await User.findById(decoded.user_id);

        if (!user) {
            return res.status(401).json({
                success: false,
                message: "Pengguna tidak ditemukan"
            });
        }

        if (!user.is_active) {
            return res.status(403).json({
                success: false,
                message: "Akun tidak aktif"
            });
        }

        // Menyimpan identitas pengguna yang terautentikasi
        req.user = {
            user_id: user.user_id,
            name: user.name,
            email: user.email,
            role: user.role,
            is_active: user.is_active
        };

        // Melanjutkan request
        return next();

    } catch (error) {
        console.error(
            "Authentication middleware error:",
            error.message
        );

        return res.status(500).json({
            success: false,
            message: "Terjadi kesalahan pada server"
        });
    }
};

module.exports = {
    authenticate
};
