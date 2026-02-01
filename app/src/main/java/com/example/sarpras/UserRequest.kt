package com.example.sarpras

import com.google.gson.annotations.SerializedName

/**
 * Request class untuk API users (create/update)
 * Sesuai dengan struktur tabel database users.
 */
data class UserRequest(
    @SerializedName("id")
    val id: Int? = null, // null untuk create, ada untuk update

    @SerializedName("username")
    val username: String,

    @SerializedName("password")
    val password: String? = null, // optional untuk update

    @SerializedName("nama_lengkap")
    val namaLengkap: String,

    @SerializedName("no_telp")
    val noTelp: String? = null,

    @SerializedName("jenis_kelamin")
    val jenisKelamin: String? = null, // "male" / "female"

    @SerializedName("role")
    val role: String = "user", // "admin" / "user"

    @SerializedName("status")
    val status: String = "tidak_aktif", // "aktif" / "tidak_aktif"

    @SerializedName("foto")
    val foto: String? = "default.png"
)
