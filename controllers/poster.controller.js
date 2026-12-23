const Poster = require("../services/poster.service");
const { handle } = require("../utils/api");

module.exports = {
    upload: handle(
        Poster.upload,
        200,
        "Poster berhasil diunggah"
    ),

    remove: handle(
        Poster.remove,
        200,
        "Poster berhasil dihapus"
    )
};