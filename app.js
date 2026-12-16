
const express = require("express");
const cors = require("cors");
const path = require("path");

const { pool } = require("./config/database");

// Import routes
const authRoutes = require("./routes/auth.routes");

const app = express();

// Middleware
app.use(cors());
app.use(express.json());
app.use(express.urlencoded({ extended: true }));

// Penyimpanan poster anime
app.use("/uploads", express.static(path.join(__dirname, "uploads")));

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

// Endpoint tidak ditemukan
app.use((req, res) => {
    res.status(404).json({
        success: false,
        message: "Endpoint tidak ditemukan"
    });
});

// Error handler
app.use((err, req, res, next) => {
    console.error(err.stack);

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
