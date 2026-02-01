package com.example.sarpras

import com.google.gson.annotations.SerializedName

data class UserModel(

    @SerializedName("id")
    val id: Int,

    @SerializedName("username")
    val username: String,

    @SerializedName("nama_lengkap")
    val namaLengkap: String,

    @SerializedName("no_telp")
    val noTelp: String?,

    @SerializedName("jenis_kelamin")
    val jenisKelamin: String?, // "male" / "female"

    @SerializedName("role")
    val role: String, // "admin" / "user"

    @SerializedName("status")
    val status: String, // "aktif" / "tidak_aktif"

    @SerializedName("foto")
    val foto: String? // path foto user
)
