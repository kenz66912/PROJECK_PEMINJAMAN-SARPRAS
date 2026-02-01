package com.example.sarpras.API

import KembalikanRequest
import PinjamRoom
import ResponseLogin
import com.example.sarpras.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.*

interface ApiService {

    // ================= BARANG =================

    @GET("getBarang.php")
    fun getBarang(): Call<ResponseModel>

    @Multipart
    @POST("addBarang.php")
    fun createBarang(
        @Part("nama_barang") nama: RequestBody,
        @Part("stok") stok: RequestBody,
        @Part("kondisi") kondisi: RequestBody,
        @Part foto: MultipartBody.Part?
    ): Call<ResponseModel>

    @POST("addBarang.php")
    fun createBarangJson(@Body request: BarangRequest): Call<CreateBarangResponse>

    @POST("updateBarang.php")
    fun updateBarang(@Body request: BarangRequest): Call<CreateBarangResponse>

    @POST("deleteBarang.php")
    fun deleteBarang(@Body request: Map<String, String>): Call<CreateBarangResponse>


    // ================= RUANGAN =================

    @GET("getRuangan.php")
    fun getRuangan(): Call<ResponseModel>

    @POST("addRuangan.php")
    fun createRuanganJson(@Body request: RuanganRequest): Call<CreateBarangResponse>

    @POST("updateRuangan.php")
    fun updateRuangan(@Body request: RuanganRequest): Call<CreateBarangResponse>

    @POST("deleteRuangan.php")
    fun deleteRuangan(@Body request: Map<String, String>): Call<CreateBarangResponse>


    // ================= USERS =================

    @GET("getUser.php")
    fun getUsers(): Call<UserResponseModel>

    @POST("addUser.php")
    fun createUser(@Body request: UserRequest): Call<CreateBarangResponse>

    @POST("updateUser.php")
    fun updateUser(@Body request: UserRequest): Call<CreateBarangResponse>

    @POST("deleteUser.php")
    fun deleteUser(@Body request: Map<String, String>): Call<CreateBarangResponse>


    // ================= LOGIN =================

    @POST("login.php")
    fun login(@Body requestBody: Map<String, String>): Call<ResponseLogin>


    // ================= PEMINJAMAN =================

    @POST("pinjam.php")
    fun pinjamBarang(@Body request: PinjamRequest): Call<SimpleResponse>

    @POST("pinjam.php")
    fun pinjamRuangan(@Body request: PinjamRoom): Call<SimpleResponse>

    @POST("kembalikan.php")
    fun kembalikanBarang(@Body request: KembalikanRequest): Call<SimpleResponse>

    @GET("getPeminjaman.php")
    fun getPeminjaman(@Query("id_user") idUser: Int): Call<PeminjamanResponseModel>

    // ================= APPROVAL RUANGAN (ADMIN) =================
    @GET("getPendingRuangan.php")
    fun getPendingRuangan(): Call<PeminjamanResponseModel>

    @POST("approveRuangan.php")
    fun prosesApproveRuangan(@Body body: Map<String, String>): Call<SimpleResponse>

    // ================= POPULER (BERDASARKAN USER) =================
    @GET("getBarangPopulerUser.php")
    fun getBarangPopulerUser(
        @Query("id_user") idUser: Int,
        @Query("limit") limit: Int = 5
    ): Call<ResponseModel>

    @GET("getRuanganPopulerUser.php")
    fun getRuanganPopulerUser(
        @Query("id_user") idUser: Int,
        @Query("limit") limit: Int = 5
    ): Call<ResponseModel>
}
