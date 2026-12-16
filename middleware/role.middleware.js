
// Middleware otorisasi berdasarkan role pengguna
const authorize = (...allowedRoles) => {
    return (req, res, next) => {

        // Memastikan pengguna sudah terautentikasi
        if (!req.user) {
            return res.status(401).json({
                success: false,
                message: "Pengguna belum terautentikasi"
            });
        }

        // Memastikan akun pengguna masih aktif
        if (!req.user.is_active) {
            return res.status(403).json({
                success: false,
                message: "Akun tidak aktif"
            });
        }

        // Memeriksa hak akses berdasarkan role
        if (!allowedRoles.includes(req.user.role)) {
            return res.status(403).json({
                success: false,
                message: "Anda tidak memiliki hak akses"
            });
        }

        // Melanjutkan request jika memiliki hak akses
        return next();
    };
};

// Hak akses khusus Admin
const adminOnly = authorize("ADMIN");

// Hak akses khusus User
const userOnly = authorize("USER");

// Hak akses Admin dan User
const authenticatedRoles = authorize("ADMIN", "USER");

module.exports = {
    authorize,
    adminOnly,
    userOnly,
    authenticatedRoles
};
