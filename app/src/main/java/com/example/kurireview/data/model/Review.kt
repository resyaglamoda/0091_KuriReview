package com.example.kurireview.data.model

import com.google.gson.annotations.SerializedName

data class Review(
    @SerializedName("review_id")
    val reviewId: String,

    @SerializedName("user_id")
    val userId: String,

    @SerializedName("anime_id")
    val animeId: String,

    @SerializedName("rating")
    val rating: Int,

    @SerializedName("review_text")
    val reviewText: String? = null,

    @SerializedName("status")
    val status: String = "ACTIVE",

    @SerializedName("user_name")
    val userName: String? = null,

    @SerializedName("anime_title")
    val animeTitle: String? = null,

    @SerializedName("poster_path")
    val posterPath: String? = null,

    @SerializedName("created_at")
    val createdAt: String? = null,

    @SerializedName("updated_at")
    val updatedAt: String? = null
)

data class CreateReviewRequest(
    @SerializedName("rating")
    val rating: Int,

    @SerializedName("review_text")
    val reviewText: String? = null
)

data class UpdateReviewRequest(
    @SerializedName("rating")
    val rating: Int,

    @SerializedName("review_text")
    val reviewText: String? = null
)