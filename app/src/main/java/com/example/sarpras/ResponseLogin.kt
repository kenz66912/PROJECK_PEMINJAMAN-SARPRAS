// File: ResponseLogin.kt

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

// Tidak perlu diubah
data class ResponseLogin(
    val success: Boolean,
    val message: String,
    val data: UserData?
)

@Parcelize
data class UserData(
    // --- PERUBAHAN: Jadikan semua nullable ---
    val id_user: String?,
    val username: String?,
    val role: String?,
    val nama_lengkap: String?,
    val no_telp: String?,
    val jenis_kelamin: String?,
    val status: String?,
    val foto: String?
) : Parcelable

