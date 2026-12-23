const Review = require("../models/review.model");
const Anime = require("../models/anime.model");
const api = require("../utils/api");

const validateRating = (value) => {
    if (
        typeof value !== "number" ||
        !Number.isInteger(value) ||
        value < 1 ||
        value > 10
    ) {
        api.fail(400, "Rating harus bilangan bulat 1 sampai 10");
    }

    return value;
};

const validateStatus = (value) => {
    if (!["ACTIVE", "HIDDEN"].includes(value)) {
        api.fail(400, "Status review tidak valid");
    }

    return value;
};

const getAdminScope = (req) => {
    const scope = req.query.scope;

    if (scope !== undefined &&
        scope !== "admin" &&
        scope !== "personal") {
        api.fail(400, "Scope tidak valid");
    }

    if (scope === "admin") {
        if (req.user.role !== "ADMIN") {
            api.fail(403, "Akses khusus ADMIN");
        }

        return true;
    }

    return false;
};

const getAccessibleReview = async (req) => {
    const reviewId = api.id(req.params.id);
    const adminScope = getAdminScope(req);

    const review = api.found(
        await Review.findById(reviewId),
        "Review tidak ditemukan"
    );

    if (
        !adminScope &&
        String(review.user_id) !== String(req.user.user_id)
    ) {
        api.fail(403, "Anda tidak dapat mengelola review pengguna lain");
    }

    return { review, adminScope };
};

const listPublic = async (req) => {
    const animeId = api.id(req.params.id);

    api.found(
        await Anime.findById(animeId),
        "Anime tidak ditemukan"
    );

    return Review.findPublic(
        animeId,
        api.search(req.query.search)
    );
};

const listMine = (req) => {
    return Review.findMine(
        req.user.user_id,
        api.search(req.query.search)
    );
};

const listAdmin = (req) => {
    return Review.findAll(
        api.search(req.query.search)
    );
};

const detail = async (req) => {
    const { review } = await getAccessibleReview(req);
    return review;
};

const create = async (req) => {
    const animeId = api.id(req.params.id);
    const body = req.body || {};

    const rating = validateRating(body.rating);

    const reviewText = api.text(
        body.review_text,
        "Teks review",
        10000,
        false
    );

    api.found(
        await Anime.findById(animeId),
        "Anime tidak ditemukan"
    );

    try {
        return await Review.create(
            req.user.user_id,
            animeId,
            rating,
            reviewText
        );
    } catch (error) {
        if (error.code === "23505") {
            api.fail(409, "Anda sudah memberikan review untuk anime ini");
        }

        throw error;
    }
};

const update = async (req) => {
    const { review, adminScope } =
        await getAccessibleReview(req);

    const body = req.body || {};

    if (!adminScope && body.status !== undefined) {
        api.fail(403, "Status moderasi hanya dapat diubah ADMIN");
    }

    const rating = body.rating === undefined
        ? review.rating
        : validateRating(body.rating);

    const reviewText = body.review_text === undefined
        ? review.review_text
        : api.text(
            body.review_text,
            "Teks review",
            10000,
            false
        );

    const status = adminScope && body.status !== undefined
        ? validateStatus(body.status)
        : null;

    return api.found(
        await Review.update(
            review.review_id,
            adminScope ? null : req.user.user_id,
            rating,
            reviewText,
            status
        ),
        "Review tidak ditemukan"
    );
};

const remove = async (req) => {
    const { review, adminScope } =
        await getAccessibleReview(req);

    return api.found(
        await Review.remove(
            review.review_id,
            adminScope ? null : req.user.user_id
        ),
        "Review tidak ditemukan"
    );
};

module.exports = {
    listPublic,
    listMine,
    listAdmin,
    detail,
    create,
    update,
    remove
};