package com.example.kurireview.data.model

import com.google.gson.annotations.SerializedName

data class Genre(
    @SerializedName("genre_id")
    val genreId: String,

    val name: String,

    val description: String? = null
)