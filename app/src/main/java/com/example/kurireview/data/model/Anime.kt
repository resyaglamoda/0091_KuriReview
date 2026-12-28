package com.example.kurireview.data.model

import com.google.gson.annotations.SerializedName

data class Anime(
    @SerializedName("anime_id")
    val animeId: String,

    val title: String,

    val synopsis: String? = null,

    @SerializedName("genre_id")
    val genreId: String? = null,

    @SerializedName("genre_name")
    val genreName: String? = null,

    @SerializedName("studio_id")
    val studioId: String? = null,

    @SerializedName("studio_name")
    val studioName: String? = null,

    @SerializedName("season_year")
    val seasonYear: Int? = null,

    @SerializedName("airing_status")
    val airingStatus: String? = null,

    @SerializedName("poster_path")
    val posterPath: String? = null,

    @SerializedName("average_rating")
    val averageRating: Double? = null,

    @SerializedName("review_count")
    val reviewCount: Int = 0
)