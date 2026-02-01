package com.example.sarpras

data class ModelBarang(
    val id_barang: String,
    val nama_barang: String,
    val stok: String,
    val kondisi: String,
    val foto: String? = null
)

data class BarangRequest(
    val id_barang: String? = null, // null untuk create, ada untuk update
    val nama_barang: String,
    val stok: Int,
    val kondisi: String,
    val foto: String? = "default_barang.jpg"
)
