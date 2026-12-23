const Watchlist = require("../services/watchlist.service");
const { handle } = require("../utils/api");

module.exports = {
    listMine: handle(
        Watchlist.listMine,
        200,
        "Watchlist pribadi berhasil diperoleh"
    ),

    listAdmin: handle(
        Watchlist.listAdmin,
        200,
        "Seluruh watchlist berhasil diperoleh"
    ),

    detail: handle(
        Watchlist.detail,
        200,
        "Detail watchlist berhasil diperoleh"
    ),

    create: handle(
        Watchlist.create,
        201,
        "Anime berhasil ditambahkan ke watchlist"
    ),

    update: handle(
        Watchlist.update,
        200,
        "Status watchlist berhasil diperbarui"
    ),

    remove: handle(
        Watchlist.remove,
        200,
        "Anime berhasil dihapus dari watchlist"
    )
};