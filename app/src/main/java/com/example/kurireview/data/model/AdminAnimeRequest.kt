package com.example.kurireview.data.model

import com.google.gson.annotations.SerializedName

data class AdminAnimeRequest(
    @SerializedName("genre_id")
    val genreId: String,

    @SerializedName("studio_id")
    val studioId: String?,

    @SerializedName("title")
    val title: String,

    @SerializedName("synopsis")
    val synopsis: String?,

    @SerializedName("season_year")
    val seasonYear: Int?,

    @SerializedName("airing_status")
    val airingStatus: String
)