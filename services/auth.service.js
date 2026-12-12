
const bcrypt = require("bcryptjs");
const User = require("../models/user.model");

const {
    generateAccessToken,
    generateRefreshToken,
    verifyRefreshToken,
    hashRefreshToken
} = require("../utils/jwt");

// Membuat error dengan HTTP status
const createError = (message, statusCode) => {
    const error = new Error(message);
    error.statusCode = statusCode;
    return error;
};

// Memilih data pengguna yang aman dikirim
const sanitizeUser = (user) => ({
    user_id: user.user_id,
    name: user.name,
    email: user.email,
    role: user.role,
    is_active: user.is_active,
    created_at: user.created_at,
    updated_at: user.updated_at
});

// Registrasi pengguna
const register = async (data) => {
    const { name, email, password } = data || {};

    if (
        typeof name !== "string" ||
        typeof email !== "string" ||
        typeof password !== "string" ||
        !name.trim() ||
        !email.trim() ||
        !password
    ) {
        throw createError(
            "Nama, email, dan password wajib diisi",
            400
        );
    }

    const normalizedName = name.trim();
    const normalizedEmail = email.trim().toLowerCase();

    if (normalizedName.length > 100) {
        throw createError(
            "Nama maksimal 100 karakter",
            400
        );
    }

    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

    if (
        !emailRegex.test(normalizedEmail) ||
        normalizedEmail.length > 150
    ) {
        throw createError("Format email tidak valid", 400);
    }

    if (
        password.length < 8 ||
        Buffer.byteLength(password, "utf8") > 72
    ) {
        throw createError(
            "Password minimal 8 karakter dan maksimal 72 byte",
            400
        );
    }

    const existingUser = await User.findByEmail(
        normalizedEmail
    );

    if (existingUser) {
        throw createError("Email sudah terdaftar", 409);
    }

    const passwordHash = await bcrypt.hash(password, 12);

    try {
        const newUser = await User.createUser(
            normalizedName,
            normalizedEmail,
            passwordHash
        );

        return sanitizeUser(newUser);

    } catch (error) {
        if (error.code === "23505") {
            throw createError("Email sudah terdaftar", 409);
        }

        throw error;
    }
};

// Login pengguna dan admin
const login = async (data) => {
    const { email, password } = data || {};

    if (
        typeof email !== "string" ||
        typeof password !== "string" ||
        !email.trim() ||
        !password
    ) {
        throw createError(
            "Email dan password wajib diisi",
            400
        );
    }

    if (Buffer.byteLength(password, "utf8") > 72) {
        throw createError(
            "Email atau password salah",
            401
        );
    }

    const user = await User.findByEmail(email);

    if (!user) {
        throw createError(
            "Email atau password salah",
            401
        );
    }

    const validPassword = await bcrypt.compare(
        password,
        user.password_hash
    );

    if (!validPassword) {
        throw createError(
            "Email atau password salah",
            401
        );
    }

    if (!user.is_active) {
        throw createError("Akun tidak aktif", 403);
    }

    const accessToken = generateAccessToken(user);
    const refreshToken = generateRefreshToken(user);

    const saved = await User.updateRefreshToken(
        user.user_id,
        hashRefreshToken(refreshToken)
    );

    if (!saved) {
        throw createError("Akun tidak aktif", 403);
    }

    return {
        user: sanitizeUser(user),
        access_token: accessToken,
        refresh_token: refreshToken
    };
};

// Memperbarui access token
const refresh = async (refreshToken) => {
    if (
        typeof refreshToken !== "string" ||
        !refreshToken
    ) {
        throw createError(
            "Refresh token wajib diisi",
            400
        );
    }

    let decoded;

    try {
        decoded = verifyRefreshToken(refreshToken);
    } catch (error) {
        throw createError(
            "Refresh token tidak valid atau kedaluwarsa",
            401
        );
    }

    const user = await User.findById(decoded.user_id);

    if (!user || !user.is_active) {
        throw createError(
            "Akun tidak ditemukan atau tidak aktif",
            401
        );
    }

    const oldTokenHash = hashRefreshToken(refreshToken);

    if (user.refresh_token_hash !== oldTokenHash) {
        throw createError(
            "Refresh token tidak valid",
            401
        );
    }

    const newAccessToken = generateAccessToken(user);
    const newRefreshToken = generateRefreshToken(user);

    const updated = await User.rotateRefreshToken(
        user.user_id,
        oldTokenHash,
        hashRefreshToken(newRefreshToken)
    );

    if (!updated) {
        throw createError(
            "Refresh token tidak valid",
            401
        );
    }

    return {
        access_token: newAccessToken,
        refresh_token: newRefreshToken
    };
};

// Logout pengguna
const logout = async (refreshToken) => {
    if (
        typeof refreshToken !== "string" ||
        !refreshToken
    ) {
        throw createError(
            "Refresh token wajib diisi",
            400
        );
    }

    let decoded;

    try {
        decoded = verifyRefreshToken(refreshToken);
    } catch (error) {
        throw createError(
            "Refresh token tidak valid atau kedaluwarsa",
            401
        );
    }

    await User.clearRefreshToken(
        decoded.user_id,
        hashRefreshToken(refreshToken)
    );

    return {
        message: "Logout berhasil"
    };
};

module.exports = {
    register,
    login,
    refresh,
    logout
};
