const Studio = require("../services/studio.service");
const { handle } = require("../utils/api");

module.exports = {
    list: handle(
        () => Studio.list(),
        200,
        "Daftar studio berhasil diperoleh"
    )
};