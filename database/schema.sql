
-- Database KuriReview
-- PostgreSQL
-- Database name: kurireview_db

-- ========================================
-- 1. TABEL USERS
-- ========================================

CREATE TABLE users (
    user_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(5) NOT NULL DEFAULT 'USER'
        CHECK (role IN ('ADMIN', 'USER')),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    refresh_token_hash VARCHAR(64),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ========================================
-- 2. TABEL GENRES
-- ========================================

CREATE TABLE genres (
    genre_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(80) UNIQUE NOT NULL,
    description TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ========================================
-- 3. TABEL STUDIOS
-- ========================================

CREATE TABLE studios (
    studio_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(120) UNIQUE NOT NULL
);

-- ========================================
-- 4. TABEL ANIME
-- ========================================

CREATE TABLE anime (
    anime_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    genre_id BIGINT NOT NULL,
    studio_id BIGINT,
    title VARCHAR(200) NOT NULL,
    synopsis TEXT,
    season_year SMALLINT,
    airing_status VARCHAR(30) NOT NULL,
    poster_path VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_anime_genre
        FOREIGN KEY (genre_id)
        REFERENCES genres(genre_id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_anime_studio
        FOREIGN KEY (studio_id)
        REFERENCES studios(studio_id)
        ON DELETE SET NULL
);

-- ========================================
-- 5. TABEL REVIEWS
-- ========================================

CREATE TABLE reviews (
    review_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL,
    anime_id BIGINT NOT NULL,
    rating SMALLINT NOT NULL CHECK (rating BETWEEN 1 AND 10),
    review_text TEXT,
    status VARCHAR(6) NOT NULL DEFAULT 'ACTIVE'
        CHECK (status IN ('ACTIVE', 'HIDDEN')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_review_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE,

    CONSTRAINT fk_review_anime
        FOREIGN KEY (anime_id)
        REFERENCES anime(anime_id)
        ON DELETE CASCADE,

    CONSTRAINT unique_user_anime_review
        UNIQUE (user_id, anime_id)
);

-- ========================================
-- 6. TABEL WATCHLIST_ITEMS
-- ========================================

CREATE TABLE watchlist_items (
    watchlist_item_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL,
    anime_id BIGINT NOT NULL,
    watch_status VARCHAR(13) NOT NULL DEFAULT 'PLAN_TO_WATCH'
        CHECK (watch_status IN (
            'PLAN_TO_WATCH',
            'WATCHING',
            'COMPLETED'
        )),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_watchlist_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE,

    CONSTRAINT fk_watchlist_anime
        FOREIGN KEY (anime_id)
        REFERENCES anime(anime_id)
        ON DELETE CASCADE,

    CONSTRAINT unique_user_anime_watchlist
        UNIQUE (user_id, anime_id)
);
