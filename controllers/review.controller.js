const Review = require("../services/review.service");
const { handle } = require("../utils/api");

module.exports = {
    listPublic: handle(
        Review.listPublic,
        200,
        "Daftar review berhasil diperoleh"
    ),

    listMine: handle(
        Review.listMine,
        200,
        "Review pribadi berhasil diperoleh"
    ),

    listAdmin: handle(
        Review.listAdmin,
        200,
        "Seluruh review berhasil diperoleh"
    ),

    detail: handle(
        Review.detail,
        200,
        "Detail review berhasil diperoleh"
    ),

    create: handle(
        Review.create,
        201,
        "Review berhasil ditambahkan"
    ),

    update: handle(
        Review.update,
        200,
        "Review berhasil diperbarui"
    ),

    remove: handle(
        Review.remove,
        200,
        "Review berhasil dihapus"
    )
};