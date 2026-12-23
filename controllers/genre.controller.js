const Genre = require("../services/genre.service");
const { handle } = require("../utils/api");

module.exports = {
    list: handle(
        req => Genre.list(req.query),
        200,
        "Daftar genre berhasil diperoleh"
    ),

    detail: handle(
        req => Genre.detail(req.params.id)
    ),

    create: handle(
        req => Genre.create(req.body),
        201,
        "Genre berhasil ditambahkan"
    ),

    update: handle(
        req => Genre.update(req.params.id, req.body),
        200,
        "Genre berhasil diperbarui"
    ),

    remove: handle(
        req => Genre.remove(req.params.id),
        200,
        "Genre berhasil dihapus"
    )
};