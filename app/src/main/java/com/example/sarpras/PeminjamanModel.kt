package com.example.sarpras

import java.io.Serializable

data class PeminjamanModel(
    val id_pinjam: Int,
    val id_user: Int,
    val id_barang: Int?,
    val id_ruangan: Int?,
    val tanggal_pinjam: String,
    val tanggal_kembali: String?,
    val status: String,
    val kondisi_setelah: String?,
    val catatan_pengembalian: String?,
    val jumlah: Int,
    val catatan: String?,
    val nama_peminjam: String?,

    // Additional fields for display
    val nama_barang: String? = null,
    val nama_ruangan: String? = null,
    val foto_barang: String? = null,
    val foto_ruangan: String? = null
) : Serializable