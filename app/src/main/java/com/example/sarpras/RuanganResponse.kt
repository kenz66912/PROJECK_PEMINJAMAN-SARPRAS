package com.example.sarpras

import com.google.gson.annotations.SerializedName

/**
 * Data class ini merepresentasikan seluruh struktur respons JSON
 * yang diterima dari API getRuangan.php.
 */
data class RuanganResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("message")
    val message: String,

    /**
     * Kuncinya adalah di sini: 'data' sekarang berisi List dari ModelRuangan,
     * yang akan diurai secara otomatis oleh Gson/Retrofit.
     */
    @SerializedName("data")
    val data: List<ModelRuangan>
)
