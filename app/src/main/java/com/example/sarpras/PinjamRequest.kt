package com.example.sarpras

data class PinjamRequest(
    val id_barang: Int,
    val id_user: Int,
    val nama_peminjam: String,
    val jumlah: Int,
    val catatan: String
)
