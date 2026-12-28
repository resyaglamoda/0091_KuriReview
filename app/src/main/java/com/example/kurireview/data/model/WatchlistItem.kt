package com.example.kurireview.data.model

import com.google.gson.annotations.SerializedName

data class WatchlistItem(
    @SerializedName("watchlist_item_id")
    val watchlistItemId: String,

    @SerializedName("user_id")
    val userId: String,

    @SerializedName("anime_id")
    val animeId: String,

    @SerializedName("watch_status")
    val watchStatus: String,

    @SerializedName("anime_title")
    val animeTitle: String? = null,

    @SerializedName("poster_path")
    val posterPath: String? = null,

    @SerializedName("genre_name")
    val genreName: String? = null,

    @SerializedName("studio_name")
    val studioName: String? = null,

    @SerializedName("season_year")
    val seasonYear: Int? = null
)

object WatchStatus {
    const val PLAN_TO_WATCH = "PLAN_TO_WATCH"
    const val WATCHING = "WATCHING"
    const val COMPLETED = "COMPLETED"

    val all = listOf(
        PLAN_TO_WATCH,
        WATCHING,
        COMPLETED
    )

    fun label(status: String): String = when (status) {
        PLAN_TO_WATCH -> "Plan to Watch"
        WATCHING -> "Watching"
        COMPLETED -> "Completed"
        else -> status
    }
}

data class AddWatchlistRequest(
    @SerializedName("anime_id")
    val animeId: String,

    @SerializedName("watch_status")
    val watchStatus: String = WatchStatus.PLAN_TO_WATCH
)

data class UpdateWatchlistRequest(
    @SerializedName("watch_status")
    val watchStatus: String
)