const bcrypt = require("bcryptjs");
const User = require("../models/admin-user.model");
const api = require("../utils/api");

const validateName = (value) => {
    if (typeof value !== "string") {
        api.fail(400, "Nama wajib diisi");
    }

    const name = value.normalize("NFC")
        .trim()
        .replace(/ +/g, " ");

    const regex =
        /^\p{L}[\p{L}\p{M}]*(?:[ .\u2019'-]\p{L}[\p{L}\p{M}]*)*\.?$/u;

    if (!name || name.length > 100 || !regex.test(name)) {
        api.fail(400, "Nama tidak valid");
    }

    return name;
};

const validateEmail = (value) => {
    if (typeof value !== "string") {
        api.fail(400, "Email wajib diisi");
    }

    const email = value.trim().toLowerCase();

    const regex =
        /^[^\s@.\p{Cc}]+(?:\.[^\s@.\p{Cc}]+)*@(?:[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\.)+[a-z]{2,63}$/u;

    if (email.length > 150 || !regex.test(email)) {
        api.fail(400, "Format email tidak valid");
    }

    return email;
};

const validatePassword = (value) => {
    if (
        typeof value !== "string" ||
        !value.trim() ||
        Array.from(value).length < 8 ||
        Buffer.byteLength(value, "utf8") > 72
    ) {
        api.fail(
            400,
            "Password minimal 8 karakter dan maksimal 72 byte"
        );
    }

    return value;
};

const validateRole = (value) => {
    if (!["ADMIN", "USER"].includes(value)) {
        api.fail(400, "Role tidak valid");
    }

    return value;
};

const validateActive = (value) => {
    if (typeof value !== "boolean") {
        api.fail(400, "Status akun harus boolean");
    }

    return value;
};

const list = (req) => {
    return User.findAll(
        api.search(req.query.search)
    );
};

const detail = async (req) => {
    return api.found(
        await User.findById(api.id(req.params.id)),
        "Pengguna tidak ditemukan"
    );
};

const create = async (req) => {
    const body = req.body || {};

    const data = {
        name: validateName(body.name),
        email: validateEmail(body.email),
        role: validateRole(
            body.role === undefined ? "USER" : body.role
        ),
        is_active: validateActive(
            body.is_active === undefined ? true : body.is_active
        ),
        password_hash: await bcrypt.hash(
            validatePassword(body.password),
            12
        )
    };

    try {
        return await User.create(data);
    } catch (error) {
        if (error.code === "23505") {
            api.fail(409, "Email sudah terdaftar");
        }

        throw error;
    }
};

const update = async (req) => {
    const userId = api.id(req.params.id);
    const body = req.body || {};

    api.found(
        await User.findById(userId),
        "Pengguna tidak ditemukan"
    );

    const data = {};

    if (body.name !== undefined) {
        data.name = validateName(body.name);
    }

    if (body.email !== undefined) {
        data.email = validateEmail(body.email);
    }

    if (body.role !== undefined) {
        data.role = validateRole(body.role);
    }

    if (body.is_active !== undefined) {
        data.is_active = validateActive(body.is_active);
    }

    if (body.password !== undefined) {
        data.password_hash = await bcrypt.hash(
            validatePassword(body.password),
            12
        );
    }

    if (!Object.keys(data).length) {
        api.fail(400, "Tidak ada data yang diubah");
    }

    if (String(req.user.user_id) === userId) {
        if (data.role === "USER") {
            api.fail(
                403,
                "Admin tidak dapat menurunkan role akun sendiri"
            );
        }

        if (data.is_active === false) {
            api.fail(
                403,
                "Admin tidak dapat menonaktifkan akun sendiri"
            );
        }
    }

    try {
        return api.found(
            await User.update(userId, data),
            "Pengguna tidak ditemukan"
        );
    } catch (error) {
        if (error.code === "23505") {
            api.fail(409, "Email sudah terdaftar");
        }

        throw error;
    }
};

const remove = async (req) => {
    const userId = api.id(req.params.id);

    if (String(req.user.user_id) === userId) {
        api.fail(
            403,
            "Admin tidak dapat menghapus akun sendiri"
        );
    }

    return api.found(
        await User.remove(userId),
        "Pengguna tidak ditemukan"
    );
};

module.exports = {
    list,
    detail,
    create,
    update,
    remove
};