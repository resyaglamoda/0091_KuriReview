const fs = require("node:fs");

const items = [];

function add(name, method, path, status, token, body, extra = []) {
    const header = [];

    if (token) {
        header.push({
            key: "Authorization",
            value: "Bearer {{" + token + "}}"
        });
    }

    const request = {
        method,
        url: "{{baseUrl}}" + path,
        header
    };

    if (body !== undefined) {
        header.push({
            key: "Content-Type",
            value: "application/json"
        });

        request.body = {
            mode: "raw",
            raw: JSON.stringify(body)
        };
    }

    items.push({
        name,
        request,
        event: [{
            listen: "test",
            script: {
                type: "text/javascript",
                exec: [
                    `pm.test("HTTP ${status}", () => pm.response.to.have.status(${status}));`,
                    `pm.test("Response success", () => pm.expect(pm.response.json().success).to.eql(${status < 400}));`,
                    ...extra
                ]
            }
        }]
    });
}

function save(key, field) {
    return `pm.variables.set("${key}", pm.response.json().data.${field});`;
}

// AUTHENTICATION

add("01 Health", "GET", "/api/health", 200);

add("02 Database health", "GET", "/api/health/database", 200);

add("03 Login Admin", "POST", "/api/auth/login", 200, null, {
    email: "{{adminEmail}}",
    password: "{{testPassword}}"
}, [save("adminToken", "access_token")]);

add("04 Register User", "POST", "/api/auth/register", 201, null, {
    name: "Postman User",
    email: "{{userEmail}}",
    password: "{{testPassword}}"
}, [save("userId", "user_id")]);

add("05 Login User", "POST", "/api/auth/login", 200, null, {
    email: "{{userEmail}}",
    password: "{{testPassword}}"
}, [save("userToken", "access_token")]);

// GENRE

add("06 User cannot create genre", "POST", "/api/admin/genres", 403, "userToken", {
    name: "{{genreName}}"
});

add("07 Create genre", "POST", "/api/admin/genres", 201, "adminToken", {
    name: "{{genreName}}",
    description: "Postman temporary genre"
}, [save("genreId", "genre_id")]);

add("08 Duplicate genre", "POST", "/api/admin/genres", 409, "adminToken", {
    name: "{{genreName}}"
});

add("09 Read genres", "GET", "/api/genres?search={{genreName}}", 200, "userToken");

add("10 Update genre", "PUT", "/api/admin/genres/{{genreId}}", 200, "adminToken", {
    name: "{{genreName}} Updated",
    description: "Updated genre"
});

// STUDIO

add("11 Read studios", "GET", "/api/studios", 200, "adminToken", undefined, [
    'pm.test("Studio available", () => pm.expect(pm.response.json().data.length).to.be.above(0));',
    'pm.variables.set("studioId", pm.response.json().data[0].studio_id);'
]);

add("12 User forbidden studios", "GET", "/api/studios", 403, "userToken");

// ANIME

const anime = {
    title: "{{animeTitle}}",
    genre_id: "{{genreId}}",
    studio_id: "{{studioId}}",
    synopsis: "Temporary Postman anime",
    season_year: 2026,
    airing_status: "COMPLETED"
};

add("13 Create anime", "POST", "/api/admin/anime", 201, "adminToken", anime, [
    save("animeId", "anime_id")
]);

add("14 Read catalog", "GET", "/api/anime", 200, "userToken");

add("15 Search anime", "GET", "/api/anime?search={{animeTitle}}", 200, "userToken", undefined, [
    'pm.test("Anime found", () => pm.expect(pm.response.json().data.some(a => String(a.anime_id) === String(pm.variables.get("animeId")))).to.eql(true));'
]);

add("16 Filter anime", "GET", "/api/anime?genreId={{genreId}}", 200, "userToken");

add("17 Anime detail", "GET", "/api/anime/{{animeId}}", 200, "userToken");

add("18 Update anime", "PUT", "/api/admin/anime/{{animeId}}", 200, "adminToken", {
    ...anime,
    synopsis: "Updated Postman anime"
});

add("19 Restrict genre deletion", "DELETE", "/api/admin/genres/{{genreId}}", 409, "adminToken");

// REVIEW

add("20 Invalid rating", "POST", "/api/anime/{{animeId}}/reviews", 400, "userToken", {
    rating: 11
});

add("21 Create review", "POST", "/api/anime/{{animeId}}/reviews", 201, "userToken", {
    rating: 8,
    review_text: "Postman review"
}, [save("reviewId", "review_id")]);

add("22 Duplicate review", "POST", "/api/anime/{{animeId}}/reviews", 409, "userToken", {
    rating: 8
});

add("23 Public reviews", "GET", "/api/anime/{{animeId}}/reviews", 200, "userToken");

add("24 Personal reviews", "GET", "/api/reviews/me", 200, "userToken");

add("25 Update review", "PUT", "/api/reviews/{{reviewId}}", 200, "userToken", {
    rating: 9,
    review_text: "Updated review"
});

add("26 Admin reviews", "GET", "/api/admin/reviews", 200, "adminToken");

add("27 Hide review", "PUT", "/api/reviews/{{reviewId}}?scope=admin", 200, "adminToken", {
    status: "HIDDEN"
});

add("28 Hidden review excluded", "GET", "/api/anime/{{animeId}}/reviews", 200, "userToken", undefined, [
    'pm.test("Hidden review excluded", () => pm.expect(pm.response.json().data.length).to.eql(0));'
]);

add("29 Restore review", "PUT", "/api/reviews/{{reviewId}}?scope=admin", 200, "adminToken", {
    status: "ACTIVE"
});

// WATCHLIST

add("30 Create watchlist", "POST", "/api/watchlist/items", 201, "userToken", {
    anime_id: "{{animeId}}"
}, [save("watchlistId", "watchlist_item_id")]);

add("31 Duplicate watchlist", "POST", "/api/watchlist/items", 409, "userToken", {
    anime_id: "{{animeId}}"
});

add("32 Personal watchlist", "GET", "/api/watchlist", 200, "userToken");

add("33 Update watchlist", "PUT", "/api/watchlist/items/{{watchlistId}}", 200, "userToken", {
    watch_status: "WATCHING"
});

add("34 Admin watchlists", "GET", "/api/admin/watchlists?userId={{userId}}", 200, "adminToken");

add("35 Delete personal watchlist", "DELETE", "/api/watchlist/items/{{watchlistId}}", 200, "userToken");

add("36 Admin create watchlist", "POST", "/api/admin/users/{{userId}}/watchlist/items", 201, "adminToken", {
    anime_id: "{{animeId}}",
    watch_status: "PLAN_TO_WATCH"
}, [save("watchlistId", "watchlist_item_id")]);

add("37 Admin update watchlist", "PUT", "/api/watchlist/items/{{watchlistId}}?scope=admin", 200, "adminToken", {
    watch_status: "COMPLETED"
});

add("38 Admin delete watchlist", "DELETE", "/api/watchlist/items/{{watchlistId}}?scope=admin", 200, "adminToken");

// USER MANAGEMENT

add("39 User forbidden admin users", "GET", "/api/admin/users", 403, "userToken");

add("40 Read users", "GET", "/api/admin/users", 200, "adminToken");

add("41 User detail", "GET", "/api/admin/users/{{userId}}", 200, "adminToken");

add("42 Admin create user", "POST", "/api/admin/users", 201, "adminToken", {
    name: "Postman Managed User",
    email: "{{managedEmail}}",
    password: "{{testPassword}}",
    role: "USER"
}, [save("managedId", "user_id")]);

add("43 Update user", "PUT", "/api/admin/users/{{managedId}}", 200, "adminToken", {
    name: "Updated Managed User"
});

add("44 Delete managed user", "DELETE", "/api/admin/users/{{managedId}}", 200, "adminToken");

// CLEANUP AND SECURITY

add("45 User forbidden delete anime", "DELETE", "/api/admin/anime/{{animeId}}", 403, "userToken");

add("46 Delete review", "DELETE", "/api/reviews/{{reviewId}}", 200, "userToken");

add("47 Delete anime", "DELETE", "/api/admin/anime/{{animeId}}", 200, "adminToken");

add("48 Deleted anime not found", "GET", "/api/anime/{{animeId}}", 404, "userToken");

add("49 Delete genre", "DELETE", "/api/admin/genres/{{genreId}}", 200, "adminToken");

add("50 Delete test user", "DELETE", "/api/admin/users/{{userId}}", 200, "adminToken");

add("51 Deleted user cannot access", "GET", "/api/users/me", 401, "userToken");

const collection = {
    info: {
        name: "KuriReview Backend Modules",
        schema: "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
    },
    variable: [{
        key: "baseUrl",
        value: "http://127.0.0.1:5000"
    }],
    item: items
};

fs.writeFileSync(
    "tests/modules.postman_collection.json",
    JSON.stringify(collection, null, 2)
);

console.log("POSTMAN COLLECTION CREATED");
console.log("Total requests: " + items.length);