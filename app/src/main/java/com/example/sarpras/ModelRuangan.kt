// File: ModelRuangan.kt
package com.example.sarpras

import com.google.gson.annotations.SerializedName

/**
 * Model data (POJO) untuk Ruangan.
 * Sesuai dengan struktur tabel database ruangan.
 */
data class ModelRuangan(
    val idRuangan: Int,
    val namaRuangan: String?,
    val lokasi: String?,
    val kapasitas: Int?,
    val deskripsi: String?,
    val fasilitas: String?,
    val status: String?, // enum: 'tersedia', 'dipakai', 'perbaikan'
    val foto: String?
)

/**
 * Request class untuk API ruangan (create/update)
 * Sesuai dengan struktur tabel database ruangan.
 */
data class RuanganRequest(
    @SerializedName("id_ruangan")
    val idRuangan: Int? = null, // null untuk create, ada untuk update

    @SerializedName("nama_ruangan")
    val namaRuangan: String,

    @SerializedName("lokasi")
    val lokasi: String?,

    @SerializedName("kapasitas")
    val kapasitas: Int?,

    @SerializedName("deskripsi")
    val deskripsi: String?,

    @SerializedName("fasilitas")
    val fasilitas: String?,

    @SerializedName("status")
    val status: String, // enum: 'tersedia', 'dipakai', 'perbaikan'

    @SerializedName("foto")
    val foto: String? = null
)
