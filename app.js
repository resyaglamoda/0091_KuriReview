
const express = require("express");
const cors = require("cors");
const path = require("path");

const { pool } = require("./config/database");

// Import routes
const authRoutes = require("./routes/auth.routes");
const { authenticate } = require("./middleware/auth.middleware");
const { authenticatedRoles } = require("./middleware/role.middleware");
const { profile } = require("./controllers/auth.controller");

const app = express();

// Middleware
app.use(cors());
app.use(express.json());
app.use(express.urlencoded({ extended: true }));

// Penyimpanan poster anime
// Poster static middleware configured below.

// Endpoint utama
app.get("/", (req, res) => {
    res.status(200).json({
        success: true,
        message: "Selamat datang di REST API KuriReview"
    });
});

// Endpoint pengecekan server
app.get("/api/health", (req, res) => {
    res.status(200).json({
        success: true,
        application: "KuriReview",
        status: "Running"
    });
});

// Endpoint pengecekan database PostgreSQL
app.get("/api/health/database", async (req, res) => {
    try {
        await pool.query("SELECT 1");

        res.status(200).json({
            success: true,
            message: "Database connection is healthy",
            database: "PostgreSQL",
            status: "CONNECTED"
        });

    } catch (error) {
        console.error(
            "Database health check failed:",
            error.message
        );

        res.status(503).json({
            success: false,
            message: "Database connection failed",
            database: "PostgreSQL",
            status: "DISCONNECTED"
        });
    }
});

// Routes autentikasi
app.use("/api/auth", authRoutes);
app.get("/api/users/me", authenticate, authenticatedRoles, profile);

// Genre, Studio dan Anime Routes
app.use("/api", require('./routes/genre.routes'));
app.use("/api", require('./routes/studio.routes'));
app.use("/api", require('./routes/anime.routes'));

// Rating dan Review Routes
app.use("/api", require('./routes/review.routes'));

// Upload Poster Routes
app.use("/api", require('./routes/poster.routes'));

app.use(
    "/uploads/posters",
    require("express").static(
        require("path").join(__dirname, "uploads", "posters"),
        {
            dotfiles: "deny",
            index: false,
            setHeaders: (res) => {
                res.setHeader(
                    "X-Content-Type-Options",
                    "nosniff"
                );

                res.setHeader(
                    "Cross-Origin-Resource-Policy",
                    "cross-origin"
                );
            }
        }
    )
);

// Watchlist Routes
app.use("/api", require('./routes/watchlist.routes'));

// Admin User Management Routes
app.use("/api", require('./routes/admin-user.routes'));

// Endpoint tidak ditemukan
app.use((req, res) => {
    res.status(404).json({
        success: false,
        message: "Endpoint tidak ditemukan"
    });
});

// Error handler
app.use((err, req, res, next) => {
    // Pesan parser dapat memuat potongan kredensial dari request.
    console.error("Request failed", err.type || "internal");

    if (res.headersSent) {
        return next(err);
    }

    if (err.type === "entity.parse.failed") {
        return res.status(400).json({
            success: false,
            message: "Format JSON tidak valid"
        });
    }

    res.status(500).json({
        success: false,
        message: "Terjadi kesalahan pada server"
    });
});

module.exports = app;
