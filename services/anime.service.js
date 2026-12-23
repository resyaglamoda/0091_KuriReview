const Anime = require("../models/anime.model");
const Genre = require("../models/genre.model");
const Studio = require("../models/studio.model");
const api = require("../utils/api");

const list = (query) => {
    const genreId = query.genreId === undefined ||
                    query.genreId === ""
        ? null
        : api.id(query.genreId);

    return Anime.findAll(api.search(query.search), genreId);
};

const detail = async (value) => {
    return api.found(
        await Anime.findById(api.id(value)),
        "Anime tidak ditemukan"
    );
};

const validate = async (body = {}) => {
    const genreId = api.id(body.genre_id);

    const studioId = body.studio_id === undefined ||
                     body.studio_id === null ||
                     body.studio_id === ""
        ? null
        : api.id(body.studio_id);

    let year = null;

    if (body.season_year !== undefined &&
        body.season_year !== null &&
        body.season_year !== "") {

        year = Number(body.season_year);

        if (!Number.isInteger(year) || year < 1 || year > 9999) {
            api.fail(400, "Tahun anime tidak valid");
        }
    }

    const data = {
        genre_id: genreId,
        studio_id: studioId,
        title: api.text(body.title, "Judul anime", 200),
        synopsis: api.text(body.synopsis, "Sinopsis", 50000, false),
        season_year: year,
        airing_status: api.text(body.airing_status, "Status tayang", 30)
    };

    api.found(
        await Genre.findById(genreId),
        "Genre tidak ditemukan"
    );

    if (studioId) {
        api.found(
            await Studio.findById(studioId),
            "Studio tidak ditemukan"
        );
    }

    return data;
};

const create = async (body) => {
    return Anime.create(await validate(body));
};

const update = async (value, body) => {
    const animeId = api.id(value);

    return api.found(
        await Anime.update(animeId, await validate(body)),
        "Anime tidak ditemukan"
    );
};

const remove = async (value) => {
    const anime = api.found(
        await Anime.remove(api.id(value)),
        "Anime tidak ditemukan"
    );

    const { deleteLocalPoster } =
        require("./poster.service");

    await deleteLocalPoster(anime.poster_path);

    return anime;
};

module.exports = {
    list,
    detail,
    create,
    update,
    remove
};