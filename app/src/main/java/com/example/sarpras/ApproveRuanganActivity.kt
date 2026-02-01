package com.example.sarpras

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sarpras.API.ApiRetrofit
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ApproveRuanganActivity : AppCompatActivity() {

    private val api by lazy { ApiRetrofit().endpoint }

    private lateinit var rvPending: RecyclerView
    private lateinit var adapter: ApproveRuanganAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_approve_ruangan)

        rvPending = findViewById(R.id.rvPendingRuangan)
        rvPending.layoutManager = LinearLayoutManager(this)

        adapter = ApproveRuanganAdapter(emptyList(),
            onApprove = { item -> proses(item, "approve") },
            onReject = { item -> proses(item, "reject") }
        )
        rvPending.adapter = adapter

        loadPending()
    }

    private fun loadPending() {
        api.getPendingRuangan().enqueue(object : Callback<PeminjamanResponseModel> {
            override fun onResponse(
                call: Call<PeminjamanResponseModel>,
                response: Response<PeminjamanResponseModel>
            ) {
                if (!response.isSuccessful) {
                    Toast.makeText(this@ApproveRuanganActivity, "Gagal load data (${response.code()})", Toast.LENGTH_SHORT).show()
                    return
                }

                val list = response.body()?.data?.map { data ->
                    PeminjamanModel(
                        id_pinjam = data.id_pinjam,
                        id_user = data.id_user,
                        id_barang = data.id_barang,
                        id_ruangan = data.id_ruangan,
                        tanggal_pinjam = data.tanggal_pinjam,
                        tanggal_kembali = data.tanggal_kembali,
                        status = data.status,
                        kondisi_setelah = data.kondisi_setelah,
                        catatan_pengembalian = data.catatan_pengembalian,
                        jumlah = data.jumlah,
                        catatan = data.catatan,
                        nama_peminjam = data.nama_peminjam,
                        nama_barang = data.nama_barang,
                        nama_ruangan = data.nama_ruangan,
                        foto_barang = data.foto_barang,
                        foto_ruangan = data.foto_ruangan
                    )
                } ?: emptyList()

                adapter.updateData(list)
            }

            override fun onFailure(call: Call<PeminjamanResponseModel>, t: Throwable) {
                Toast.makeText(this@ApproveRuanganActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun proses(item: PeminjamanModel, action: String) {
        val body = mapOf(
            "id_pinjam" to item.id_pinjam.toString(),
            "action" to action
        )

        api.prosesApproveRuangan(body).enqueue(object : Callback<SimpleResponse> {
            override fun onResponse(call: Call<SimpleResponse>, response: Response<SimpleResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    Toast.makeText(this@ApproveRuanganActivity, response.body()?.message ?: "Berhasil", Toast.LENGTH_SHORT).show()
                    loadPending()
                } else {
                    Toast.makeText(this@ApproveRuanganActivity, response.body()?.message ?: "Gagal memproses", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<SimpleResponse>, t: Throwable) {
                Toast.makeText(this@ApproveRuanganActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}

