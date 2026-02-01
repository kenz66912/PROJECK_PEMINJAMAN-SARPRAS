package com.example.sarpras

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sarpras.API.ApiRetrofit
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MenuRoomUserActivity : AppCompatActivity() {

    private lateinit var ruanganAdapter: RuanganUserAdapter
    private lateinit var rvRuangan: RecyclerView
    private lateinit var etSearch: EditText

    private val api by lazy { ApiRetrofit().endpoint }

    // Simpan semua data ruangan (untuk search)
    private var allRuangan: List<ModelRuangan> = listOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu_room_user)

        rvRuangan = findViewById(R.id.rvBarang1)
        etSearch = findViewById(R.id.etSearch1)

        // Adapter + klik pinjam
        ruanganAdapter = RuanganUserAdapter(arrayListOf()) { ruangan ->
            val intent = Intent(this, FormPinjamRoomActivity::class.java)
            intent.putExtra("id_ruangan", ruangan.idRuangan)
            intent.putExtra("nama_ruangan", ruangan.namaRuangan)
            startActivity(intent)
        }

        // LIST VERTIKAL
        rvRuangan.layoutManager = LinearLayoutManager(this)
        rvRuangan.adapter = ruanganAdapter

        // Aktifkan fitur search
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterRuangan(s.toString())
            }
        })

        getRuangan()
    }

    private fun getRuangan() {
        api.getRuangan().enqueue(object : Callback<ResponseModel> {

            override fun onResponse(
                call: Call<ResponseModel>,
                response: Response<ResponseModel>
            ) {
                if (response.isSuccessful) {

                    val listDataModel = response.body()?.data

                    if (!listDataModel.isNullOrEmpty()) {

                        val listRuangan = listDataModel.map { dataModel ->
                            ModelRuangan(
                                idRuangan = dataModel.id_ruangan?.toIntOrNull() ?: 0,
                                namaRuangan = dataModel.nama_ruangan,
                                lokasi = dataModel.lokasi,
                                kapasitas = dataModel.kapasitas?.toIntOrNull(),
                                deskripsi = dataModel.deskripsi,
                                fasilitas = dataModel.fasilitas,
                                status = dataModel.status,
                                foto = dataModel.foto
                            )
                        }

                        // Simpan data asli
                        allRuangan = listRuangan

                        // Tampilkan ke RecyclerView
                        ruanganAdapter.updateData(listRuangan)

                    } else {
                        Toast.makeText(
                            this@MenuRoomUserActivity,
                            "Data ruangan kosong",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } else {
                    Log.e("MenuRoomUser", "Error: ${response.code()}")
                    Toast.makeText(
                        this@MenuRoomUserActivity,
                        "Gagal mengambil data",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<ResponseModel>, t: Throwable) {
                Log.e("MenuRoomUser", "Failure: ${t.message}")
                Toast.makeText(
                    this@MenuRoomUserActivity,
                    "Tidak bisa terhubung ke server",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    // Fungsi filter search
    private fun filterRuangan(keyword: String) {
        val filtered = allRuangan.filter {

            val nama = it.namaRuangan ?: ""
            val lokasi = it.lokasi ?: ""
            val fasilitas = it.fasilitas ?: ""

            nama.contains(keyword, true) ||
                    lokasi.contains(keyword, true) ||
                    fasilitas.contains(keyword, true)
        }

        ruanganAdapter.updateData(filtered)
    }
}
