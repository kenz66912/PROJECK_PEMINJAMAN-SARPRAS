package com.example.sarpras

import com.google.gson.annotations.SerializedName

/**
 * Model Respons untuk endpoint getUsers
 */
data class UserResponseModel(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: List<UserModel>?
)
