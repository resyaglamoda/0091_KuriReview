const Anime = require("../services/anime.service");
const { handle } = require("../utils/api");

module.exports = {
    list: handle(
        req => Anime.list(req.query),
        200,
        "Katalog anime berhasil diperoleh"
    ),

    detail: handle(
        req => Anime.detail(req.params.id),
        200,
        "Detail anime berhasil diperoleh"
    ),

    create: handle(
        req => Anime.create(req.body),
        201,
        "Anime berhasil ditambahkan"
    ),

    update: handle(
        req => Anime.update(req.params.id, req.body),
        200,
        "Anime berhasil diperbarui"
    ),

    remove: handle(
        req => Anime.remove(req.params.id),
        200,
        "Anime berhasil dihapus"
    )
};