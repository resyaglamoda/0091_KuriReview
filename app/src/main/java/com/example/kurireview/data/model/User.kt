package com.example.kurireview.data.model

import com.google.gson.annotations.SerializedName

data class User(
    @SerializedName("user_id")
    val userId: String,

    val name: String,
    val email: String,
    val role: String,

    @SerializedName("is_active")
    val isActive: Boolean,

    @SerializedName("created_at")
    val createdAt: String? = null,

    @SerializedName("updated_at")
    val updatedAt: String? = null
) {
    val isAdmin: Boolean
        get() = role == "ADMIN"
}