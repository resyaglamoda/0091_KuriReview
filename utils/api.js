const fail = (statusCode, message) => {
    const error = new Error(message);
    error.statusCode = statusCode;
    throw error;
};

const id = (value) => {
    const result = String(value ?? "");

    if (!/^[1-9]\d*$/.test(result) ||
        result.length > 19 ||
        BigInt(result) > 9223372036854775807n) {
        fail(400, "ID tidak valid");
    }

    return result;
};

const text = (value, field, max, required = true) => {
    if (value === undefined || value === null || value === "") {
        if (required) fail(400, `${field} wajib diisi`);
        return null;
    }

    if (typeof value !== "string") {
        fail(400, `${field} tidak valid`);
    }

    const result = value.trim();

    if (!result) {
        if (required) fail(400, `${field} wajib diisi`);
        return null;
    }

    if (result.includes("\0") || result.length > max) {
        fail(400, `${field} tidak valid atau terlalu panjang`);
    }

    return result;
};

const search = (value) => text(value, "Pencarian", 200, false) || "";

const found = (value, message = "Data tidak ditemukan") => {
    if (!value) fail(404, message);
    return value;
};

const handle = (fn, status = 200, message = "Berhasil") => {
    return async (req, res) => {
        try {
            const data = await fn(req);

            return res.status(status).json({
                success: true,
                message,
                data
            });
        } catch (error) {
            let code = error.statusCode || 500;
            let msg = error.message;

            if (error.code === "23505") {
                code = 409;
                msg = "Data sudah tersedia";
            }

            if (["23503", "23001"].includes(error.code)) {
                code = 409;
                msg = "Data referensi tidak tersedia atau masih digunakan";
            }

            if (["23514", "22001", "22003", "22P02"].includes(error.code)) {
                code = 400;
                msg = "Data tidak valid";
            }

            if (code >= 500) {
                console.error("API error:", error.code || "internal");
                msg = "Terjadi kesalahan pada server";
            }

            return res.status(code).json({
                success: false,
                message: msg
            });
        }
    };
};

module.exports = { fail, id, text, search, found, handle };