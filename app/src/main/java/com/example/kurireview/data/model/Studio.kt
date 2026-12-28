package com.example.kurireview.data.model

import com.google.gson.annotations.SerializedName

data class Studio(
    @SerializedName("studio_id")
    val studioId: String,

    @SerializedName("name")
    val name: String
)