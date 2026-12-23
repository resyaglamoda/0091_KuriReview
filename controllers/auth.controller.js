
const AuthService = require("../services/auth.service");

// Menangani error autentikasi
const handleError = (res, error) => {
    const statusCode = error.statusCode || 500;

    if (statusCode >= 500) {
        console.error("Authentication error:", error.message);
    }

    return res.status(statusCode).json({
        success: false,
        message: statusCode >= 500
            ? "Terjadi kesalahan pada server"
            : error.message
    });
};

// Registrasi pengguna
const register = async (req, res) => {
    try {
        const user = await AuthService.register(req.body);

        return res.status(201).json({
            success: true,
            message: "Registrasi berhasil",
            data: user
        });

    } catch (error) {
        return handleError(res, error);
    }
};

// Login pengguna dan admin
const login = async (req, res) => {
    try {
        const result = await AuthService.login(req.body);

        return res.status(200).json({
            success: true,
            message: "Login berhasil",
            data: result
        });

    } catch (error) {
        return handleError(res, error);
    }
};

// Memperbarui token
const refresh = async (req, res) => {
    try {
        const { refresh_token } = req.body || {};

        const result = await AuthService.refresh(
            refresh_token
        );

        return res.status(200).json({
            success: true,
            message: "Token berhasil diperbarui",
            data: result
        });

    } catch (error) {
        return handleError(res, error);
    }
};

// Logout pengguna
const logout = async (req, res) => {
    try {
        const { refresh_token } = req.body || {};

        const result = await AuthService.logout(
            refresh_token
        );

        return res.status(200).json({
            success: true,
            message: result.message
        });

    } catch (error) {
        return handleError(res, error);
    }
};

const profile = (req, res) => res.status(200).json({
    success: true,
    message: "Data pengguna berhasil diperoleh",
    data: req.user
});

module.exports = {
    profile,
    register,
    login,
    refresh,
    logout
};
