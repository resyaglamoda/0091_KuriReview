const User = require("../services/admin-user.service");
const { handle } = require("../utils/api");

module.exports = {
    list: handle(
        User.list,
        200,
        "Daftar pengguna berhasil diperoleh"
    ),

    detail: handle(
        User.detail,
        200,
        "Detail pengguna berhasil diperoleh"
    ),

    create: handle(
        User.create,
        201,
        "Akun berhasil dibuat"
    ),

    update: handle(
        User.update,
        200,
        "Akun berhasil diperbarui"
    ),

    remove: handle(
        User.remove,
        200,
        "Akun berhasil dihapus"
    )
};