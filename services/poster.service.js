const fs = require("fs/promises");
const path = require("path");
const crypto = require("crypto");

const Poster = require("../models/poster.model");
const api = require("../utils/api");

const directory = path.resolve(
    __dirname,
    "../uploads/posters"
);

const detectExtension = (buffer) => {
    const png = Buffer.from([
        0x89, 0x50, 0x4E, 0x47,
        0x0D, 0x0A, 0x1A, 0x0A
    ]);

    if (
        buffer.length >= 24 &&
        buffer.subarray(0, 8).equals(png) &&
        buffer.toString("ascii", 12, 16) === "IHDR"
    ) {
        return ".png";
    }

    if (
        buffer.length >= 4 &&
        buffer[0] === 0xFF &&
        buffer[1] === 0xD8 &&
        buffer[2] === 0xFF &&
        buffer[buffer.length - 2] === 0xFF &&
        buffer[buffer.length - 1] === 0xD9
    ) {
        return ".jpg";
    }

    if (
        buffer.length >= 20 &&
        buffer.toString("ascii", 0, 4) === "RIFF" &&
        buffer.toString("ascii", 8, 12) === "WEBP" &&
        buffer.readUInt32LE(4) + 8 === buffer.length &&
        ["VP8 ", "VP8L", "VP8X"].includes(
            buffer.toString("ascii", 12, 16)
        )
    ) {
        return ".webp";
    }

    api.fail(400, "Isi file gambar tidak valid");
};

const deleteLocalPoster = async (posterPath) => {
    if (typeof posterPath !== "string") return;

    const match = posterPath.match(
        /^\/uploads\/posters\/([a-zA-Z0-9_-]+\.(jpg|jpeg|png|webp))$/
    );

    if (!match) return;

    try {
        await fs.unlink(
            path.join(directory, match[1])
        );
    } catch (error) {
        if (error.code !== "ENOENT") {
            console.error(
                "Poster cleanup failed:",
                error.code
            );
        }
    }
};

const upload = async (req) => {
    const animeId = api.id(req.params.id);

    if (!req.file?.buffer) {
        api.fail(400, "File poster wajib diunggah");
    }

    const extension = detectExtension(
        req.file.buffer
    );

    const mimeTypes = {
        ".jpg": "image/jpeg",
        ".png": "image/png",
        ".webp": "image/webp"
    };

    if (req.file.mimetype !== mimeTypes[extension]) {
        api.fail(400, "Jenis file poster tidak sesuai");
    }

    const filename =
        crypto.randomUUID() + extension;

    const absolutePath =
        path.join(directory, filename);

    const posterPath =
        "/uploads/posters/" + filename;

    await fs.mkdir(directory, {
        recursive: true
    });

    await fs.writeFile(
        absolutePath,
        req.file.buffer,
        { flag: "wx" }
    );

    let result;

    try {
        result = api.found(
            await Poster.replace(
                animeId,
                posterPath
            ),
            "Anime tidak ditemukan"
        );
    } catch (error) {
        await deleteLocalPoster(posterPath);
        throw error;
    }

    await deleteLocalPoster(result.oldPoster);

    return result.anime;
};

const remove = async (req) => {
    const animeId = api.id(req.params.id);

    const result = api.found(
        await Poster.replace(animeId, null),
        "Anime tidak ditemukan"
    );

    await deleteLocalPoster(result.oldPoster);

    return result.anime;
};

module.exports = {
    upload,
    remove,
    deleteLocalPoster
};