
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

    // Validasi kolom wajib
    if (
        typeof name !== "string" ||
        typeof email !== "string" ||
        typeof password !== "string" ||
        !name.trim() ||
        !email.trim() ||
        !password.trim()
    ) {
        throw createError(
            "Nama, email, dan password wajib diisi",
            400
        );
    }

    // Normalisasi nama dan email
    const normalizedName = name
        .normalize("NFC")
        .trim()
        .replace(/ +/g, " ");

    const normalizedEmail = email
        .trim()
        .toLowerCase();

    // Validasi panjang nama
    if (normalizedName.length > 100) {
        throw createError(
            "Nama maksimal 100 karakter",
            400
        );
    }

    // Validasi format nama pengguna
    const nameRegex =
        /^\p{L}[\p{L}\p{M}]*(?:[ .’'-]\p{L}[\p{L}\p{M}]*)*\.?$/u;

    if (!nameRegex.test(normalizedName)) {
        throw createError(
            "Nama hanya boleh berisi huruf, spasi, dan tanda baca nama yang valid",
            400
        );
    }

    // Validasi format email
    const emailRegex = /^[^\s@.\p{Cc}]+(?:\.[^\s@.\p{Cc}]+)*@(?:[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\.)+[a-z]{2,63}$/u;

    if (
        !emailRegex.test(normalizedEmail) ||
        normalizedEmail.length > 150
    ) {
        throw createError(
            "Format email tidak valid",
            400
        );
    }

    // Validasi panjang password
    if (
        Array.from(password).length < 8 ||
        Buffer.byteLength(password, "utf8") > 72
    ) {
        throw createError(
            "Password minimal 8 karakter dan maksimal 72 byte",
            400
        );
    }

    // Memeriksa apakah email sudah terdaftar
    const existingUser = await User.findByEmail(
        normalizedEmail
    );

    if (existingUser) {
        throw createError(
            "Email sudah terdaftar",
            409
        );
    }

    // Hash password menggunakan Bcrypt
    const passwordHash = await bcrypt.hash(password, 12);

    try {
        // Membuat akun dengan role USER
        const newUser = await User.createUser(
            normalizedName,
            normalizedEmail,
            passwordHash
        );

        return sanitizeUser(newUser);

    } catch (error) {

        // Mencegah duplikasi email pada database
        if (error.code === "23505") {
            throw createError(
                "Email sudah terdaftar",
                409
            );
        }

        throw error;
    }
};

// Login pengguna dan admin
const login = async (data) => {
    const { email, password } = data || {};

    // Validasi kolom wajib
    if (
        typeof email !== "string" ||
        typeof password !== "string" ||
        !email.trim() ||
        !password.trim()
    ) {
        throw createError(
            "Email dan password wajib diisi",
            400
        );
    }

    // Memeriksa batas panjang password Bcrypt
    if (email.includes("\0") || Buffer.byteLength(password, "utf8") > 72) {
        throw createError(
            "Email atau password salah",
            401
        );
    }

    // Normalisasi email
    const normalizedEmail = email.trim().toLowerCase();

    // Mencari akun pengguna
    const user = await User.findByEmail(normalizedEmail);

    if (!user) {
        throw createError(
            "Email atau password salah",
            401
        );
    }

    // Memeriksa kecocokan password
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

    // Memeriksa status akun
    if (!user.is_active) {
        throw createError(
            "Akun tidak aktif",
            403
        );
    }

    // Membuat access token dan refresh token
    const accessToken = generateAccessToken(user);
    const refreshToken = generateRefreshToken(user);

    // Menyimpan hash refresh token ke database
    const saved = await User.updateRefreshToken(
        user.user_id,
        hashRefreshToken(refreshToken)
    );

    if (!saved) {
        throw createError(
            "Akun tidak aktif",
            403
        );
    }

    return {
        user: sanitizeUser(user),
        access_token: accessToken,
        refresh_token: refreshToken
    };
};

// Memperbarui access token
const refresh = async (refreshToken) => {

    // Validasi refresh token
    if (
        typeof refreshToken !== "string" ||
        !refreshToken.trim()
    ) {
        throw createError(
            "Refresh token wajib diisi",
            400
        );
    }

    let decoded;

    // Verifikasi refresh token
    try {
        decoded = verifyRefreshToken(refreshToken);

        if (
            !decoded.user_id ||
            !/^[1-9]\d*$/.test(String(decoded.user_id))
        ) {
            throw new Error("Invalid user ID");
        }

    } catch (error) {
        throw createError(
            "Refresh token tidak valid atau kedaluwarsa",
            401
        );
    }

    // Memeriksa akun pengguna
    const user = await User.findById(decoded.user_id);

    if (!user || !user.is_active) {
        throw createError(
            "Akun tidak ditemukan atau tidak aktif",
            401
        );
    }

    // Memeriksa kecocokan refresh token
    const oldTokenHash = hashRefreshToken(refreshToken);

    if (user.refresh_token_hash !== oldTokenHash) {
        throw createError(
            "Refresh token tidak valid",
            401
        );
    }

    // Membuat token baru
    const newAccessToken = generateAccessToken(user);
    const newRefreshToken = generateRefreshToken(user);

    // Mengganti refresh token lama secara atomik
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

    // Validasi refresh token
    if (
        typeof refreshToken !== "string" ||
        !refreshToken.trim()
    ) {
        throw createError(
            "Refresh token wajib diisi",
            400
        );
    }

    let decoded;

    // Verifikasi refresh token
    try {
        decoded = verifyRefreshToken(refreshToken);

        if (
            !decoded.user_id ||
            !/^[1-9]\d*$/.test(String(decoded.user_id))
        ) {
            throw new Error("Invalid user ID");
        }

    } catch (error) {
        throw createError(
            "Refresh token tidak valid atau kedaluwarsa",
            401
        );
    }

    // Menghapus hash refresh token dari database
    const revoked = await User.clearRefreshToken(
        decoded.user_id,
        hashRefreshToken(refreshToken)
    );
    if (!revoked) {
        throw createError("Refresh token tidak valid", 401);
    }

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
