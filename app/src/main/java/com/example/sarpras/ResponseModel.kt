// File: ResponseModel.kt
package com.example.sarpras

import com.google.gson.annotations.SerializedName

/**
 * PERBAIKAN: Model Respons yang Fleksibel
 * Bisa menangani data barang dan data ruangan dalam satu model.
 * Menggunakan @SerializedName untuk mencocokkan nama field dari JSON API.
 */
data class ResponseModel(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    // API bisa mengirim 'data' (untuk barang) atau 'result' (untuk ruangan)
    @SerializedName("data", alternate = ["result"]) val data: List<DataModel>?
)

// Model generik untuk satu item dalam list 'data' atau 'result'
data class DataModel(
    // Field untuk Barang & Ruangan
    @SerializedName("id_barang") val id_barang: String?,
    @SerializedName("nama_barang") val nama_barang: String?,
    @SerializedName("stok") val stok: String?,
    @SerializedName("kondisi") val kondisi: String?,

    // Field khusus untuk Ruangan
    @SerializedName("id_ruangan") val id_ruangan: String?,
    @SerializedName("nama_ruangan") val nama_ruangan: String?,
    @SerializedName("lokasi") val lokasi: String?,
    @SerializedName("kapasitas") val kapasitas: String?,
    @SerializedName("deskripsi") val deskripsi: String?,
    @SerializedName("fasilitas") val fasilitas: String?,
    @SerializedName("status") val status: String?, // enum: 'tersedia', 'dipakai', 'perbaikan'

    // Field umum
    @SerializedName("foto") val foto: String?
)

/**
 * Model Respons untuk endpoint Create, Update, Delete
 */
data class CreateBarangResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("foto") val foto: String?,
    @SerializedName("debug") val debug: Map<String, Any>?
)

/**
 * Model Respons untuk data peminjaman
 */
data class PeminjamanResponseModel(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: List<PeminjamanDataModel>?
)

data class PeminjamanDataModel(
    @SerializedName("id_pinjam") val id_pinjam: Int,
    @SerializedName("id_user") val id_user: Int,
    @SerializedName("id_barang") val id_barang: Int?,
    @SerializedName("id_ruangan") val id_ruangan: Int?,
    @SerializedName("tanggal_pinjam") val tanggal_pinjam: String,
    @SerializedName("tanggal_kembali") val tanggal_kembali: String?,
    @SerializedName("status") val status: String,
    @SerializedName("kondisi_setelah") val kondisi_setelah: String?,
    @SerializedName("catatan_pengembalian") val catatan_pengembalian: String?,
    @SerializedName("jumlah") val jumlah: Int,
    @SerializedName("catatan") val catatan: String?,
    @SerializedName("nama_peminjam") val nama_peminjam: String?,
    // Additional display fields
    @SerializedName("nama_barang") val nama_barang: String?,
    @SerializedName("nama_ruangan") val nama_ruangan: String?,
    @SerializedName("foto_barang") val foto_barang: String?,
    @SerializedName("foto_ruangan") val foto_ruangan: String?
)

