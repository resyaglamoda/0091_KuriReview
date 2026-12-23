const Genre = require("../models/genre.model");
const api = require("../utils/api");

const list = (query) => Genre.findAll(api.search(query.search));

const detail = async (value) => {
    return api.found(
        await Genre.findById(api.id(value)),
        "Genre tidak ditemukan"
    );
};

const validate = (body = {}) => ({
    name: api.text(body.name, "Nama genre", 80),
    description: api.text(body.description, "Deskripsi", 10000, false)
});

const create = async (body) => {
    const data = validate(body);
    return Genre.create(data.name, data.description);
};

const update = async (value, body) => {
    const genreId = api.id(value);
    const data = validate(body);

    return api.found(
        await Genre.update(genreId, data.name, data.description),
        "Genre tidak ditemukan"
    );
};

const remove = async (value) => {
    try {
        return api.found(
            await Genre.remove(api.id(value)),
            "Genre tidak ditemukan"
        );
    } catch (error) {
        if (["23503", "23001"].includes(error.code)) {
            api.fail(409, "Genre masih digunakan oleh anime");
        }

        throw error;
    }
};

module.exports = { list, detail, create, update, remove };