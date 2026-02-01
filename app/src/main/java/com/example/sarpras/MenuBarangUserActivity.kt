package com.example.sarpras

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sarpras.API.ApiRetrofit
import com.example.sarpras.API.ApiService
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MenuBarangUserActivity : AppCompatActivity() {

    private lateinit var rvBarang: RecyclerView
    private lateinit var barangAdapter: BarangUserAdapter
    private lateinit var api: ApiService
    private lateinit var etSearch: EditText

    private var allBarangList = mutableListOf<ModelBarang>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu_barang_user)

        rvBarang = findViewById(R.id.rvBarang)
        etSearch = findViewById(R.id.etSearch)

        rvBarang.layoutManager = GridLayoutManager(this, 2)

        barangAdapter = BarangUserAdapter(mutableListOf())
        rvBarang.adapter = barangAdapter

        api = ApiRetrofit().endpoint

        loadBarang()
        setupSearch()
    }

    private fun loadBarang() {
        api.getBarang().enqueue(object : Callback<ResponseModel> {
            override fun onResponse(
                call: Call<ResponseModel>,
                response: Response<ResponseModel>
            ) {
                if (response.isSuccessful) {
                    val list = response.body()?.data?.map { data ->
                        ModelBarang(
                            id_barang = data.id_barang ?: "",
                            nama_barang = data.nama_barang ?: "",
                            stok = data.stok ?: "0",
                            kondisi = data.kondisi ?: "",
                            foto = data.foto
                        )
                    } ?: emptyList()

                    allBarangList.clear()
                    allBarangList.addAll(list)

                    barangAdapter.updateData(list)
                }
            }

            override fun onFailure(call: Call<ResponseModel>, t: Throwable) {
                Log.e("API", "Load failed: ${t.localizedMessage}")
            }
        })
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                filterBarang(s.toString())
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun filterBarang(keyword: String) {
        val filtered = allBarangList.filter {
            it.nama_barang.contains(keyword, ignoreCase = true) ||
                    it.kondisi.contains(keyword, ignoreCase = true) ||
                    it.stok.contains(keyword, ignoreCase = true)
        }

        barangAdapter.updateData(filtered)
    }
}
