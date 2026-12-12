
const jwt = require("jsonwebtoken");
const crypto = require("crypto");
require("dotenv").config();

// Konfigurasi JWT
const ACCESS_SECRET = process.env.JWT_ACCESS_SECRET;
const REFRESH_SECRET = process.env.JWT_REFRESH_SECRET;

const ACCESS_EXPIRES_IN =
    process.env.JWT_ACCESS_EXPIRES_IN || "15m";

const REFRESH_EXPIRES_IN =
    process.env.JWT_REFRESH_EXPIRES_IN || "7d";

// Validasi konfigurasi secret
if (!ACCESS_SECRET || !REFRESH_SECRET) {
    throw new Error("JWT secrets belum dikonfigurasi");
}

if (ACCESS_SECRET === REFRESH_SECRET) {
    throw new Error("JWT access dan refresh secret harus berbeda");
}

// Membuat access token
const generateAccessToken = (user) => {
    return jwt.sign(
        {
            user_id: user.user_id,
            role: user.role,
            type: "access"
        },
        ACCESS_SECRET,
        {
            algorithm: "HS256",
            expiresIn: ACCESS_EXPIRES_IN,
            jwtid: crypto.randomUUID()
        }
    );
};

// Membuat refresh token
const generateRefreshToken = (user) => {
    return jwt.sign(
        {
            user_id: user.user_id,
            type: "refresh"
        },
        REFRESH_SECRET,
        {
            algorithm: "HS256",
            expiresIn: REFRESH_EXPIRES_IN,
            jwtid: crypto.randomUUID()
        }
    );
};

// Memverifikasi access token
const verifyAccessToken = (token) => {
    const decoded = jwt.verify(token, ACCESS_SECRET, {
        algorithms: ["HS256"]
    });

    if (decoded.type !== "access") {
        throw new Error("Invalid access token");
    }

    return decoded;
};

// Memverifikasi refresh token
const verifyRefreshToken = (token) => {
    const decoded = jwt.verify(token, REFRESH_SECRET, {
        algorithms: ["HS256"]
    });

    if (decoded.type !== "refresh") {
        throw new Error("Invalid refresh token");
    }

    return decoded;
};

// Hash refresh token sebelum disimpan ke database
const hashRefreshToken = (token) => {
    return crypto
        .createHash("sha256")
        .update(token)
        .digest("hex");
};

module.exports = {
    generateAccessToken,
    generateRefreshToken,
    verifyAccessToken,
    verifyRefreshToken,
    hashRefreshToken
};
