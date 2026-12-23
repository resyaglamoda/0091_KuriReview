const multer = require("multer");
const path = require("path");

const formats = {
    "image/jpeg": [".jpg", ".jpeg"],
    "image/png": [".png"],
    "image/webp": [".webp"]
};

const upload = multer({
    storage: multer.memoryStorage(),

    limits: {
        fileSize: 5 * 1024 * 1024,
        files: 1,
        fields: 5
    },

    fileFilter: (req, file, cb) => {
        const ext = path.extname(
            file.originalname
        ).toLowerCase();

        if (!formats[file.mimetype]?.includes(ext)) {
            return cb(
                new Error("Format poster tidak valid")
            );
        }

        cb(null, true);
    }
});

const uploadPoster = (req, res, next) => {
    upload.single("poster")(req, res, error => {
        if (!error) return next();

        return res.status(400).json({
            success: false,
            message: error.code === "LIMIT_FILE_SIZE"
                ? "Ukuran poster maksimal 5 MB"
                : "Poster harus JPEG, PNG, atau WebP"
        });
    });
};

module.exports = { uploadPoster };