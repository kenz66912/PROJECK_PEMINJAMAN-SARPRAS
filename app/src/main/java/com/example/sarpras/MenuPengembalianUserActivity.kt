package com.example.sarpras

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sarpras.API.ApiRetrofit
import com.example.sarpras.API.ApiService
import com.google.android.material.button.MaterialButton

class MenuPengembalianUserActivity : AppCompatActivity() {

    private lateinit var rvPeminjaman: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var emptyState: LinearLayout
    private lateinit var btnRefresh: MaterialButton
    private lateinit var peminjamanAdapter: PeminjamanAdapter
    private lateinit var api: ApiService

    private var allPeminjamanList = mutableListOf<PeminjamanModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Test dengan layout sederhana dulu
        setContentView(R.layout.activity_menu_pengembalian_user)

        Toast.makeText(this, "Activity berhasil dibuat! Memulai setup...", Toast.LENGTH_SHORT).show()

        try {
            initializeViews()
            Toast.makeText(this, "Views berhasil diinisialisasi", Toast.LENGTH_SHORT).show()

            setupRecyclerView()
            Toast.makeText(this, "RecyclerView berhasil disetup", Toast.LENGTH_SHORT).show()

            setupSearch()
            Toast.makeText(this, "Search berhasil disetup", Toast.LENGTH_SHORT).show()

            // Load data after a delay
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                try {
                    loadPeminjamanData()
                } catch (e: Exception) {
                    runOnUiThread {
                        Toast.makeText(this, "Error saat load data: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }, 1000)

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error setup: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun initializeViews() {
        rvPeminjaman = findViewById(R.id.rvPeminjaman)
            ?: throw IllegalStateException("RecyclerView rvPeminjaman not found")
        etSearch = findViewById(R.id.etSearch)
            ?: throw IllegalStateException("EditText etSearch not found")
        emptyState = findViewById(R.id.emptyState)
            ?: throw IllegalStateException("LinearLayout emptyState not found")
        btnRefresh = findViewById(R.id.btnRefresh)
            ?: throw IllegalStateException("MaterialButton btnRefresh not found")
        api = ApiRetrofit().endpoint

        // Setup refresh button
        btnRefresh.setOnClickListener {
            Toast.makeText(this, "Memuat ulang data...", Toast.LENGTH_SHORT).show()
            loadPeminjamanData()
        }
    }

    private fun setupRecyclerView() {
        rvPeminjaman.layoutManager = LinearLayoutManager(this)
        peminjamanAdapter = PeminjamanAdapter(mutableListOf()) { peminjaman ->
            showReturnBottomSheet(peminjaman)
        }
        rvPeminjaman.adapter = peminjamanAdapter
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                filterPeminjaman(s.toString())
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun loadPeminjamanData() {
        try {
            // Try to load from API first
            val userId = getUserId()
            if (userId > 0) {
                loadFromAPI(userId)
            } else {
                loadMockData()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            loadMockData() // Fallback to mock data
        }
    }

    private fun loadFromAPI(userId: Int) {
        try {
            api.getPeminjaman(userId).enqueue(object : retrofit2.Callback<PeminjamanResponseModel> {
                override fun onResponse(
                    call: retrofit2.Call<PeminjamanResponseModel>,
                    response: retrofit2.Response<PeminjamanResponseModel>
                ) {
                    if (response.isSuccessful) {
                        val peminjamanResponse = response.body()
                        if (peminjamanResponse?.success == true) {
                            val peminjamanList = peminjamanResponse.data?.map { data ->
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

                            allPeminjamanList.clear()
                            allPeminjamanList.addAll(peminjamanList)
                            peminjamanAdapter.updateData(peminjamanList)
                            updateEmptyState(peminjamanList.isEmpty())

                            Toast.makeText(this@MenuPengembalianUserActivity,
                                "Data dari server berhasil dimuat (${peminjamanList.size} item)", Toast.LENGTH_SHORT).show()
                        } else {
                            // API success but response indicates failure - fallback to mock
                            loadMockData()
                        }
                    } else {
                        // API call failed - fallback to mock
                        loadMockData()
                    }
                }

                override fun onFailure(call: retrofit2.Call<PeminjamanResponseModel>, t: Throwable) {
                    // API call failed - fallback to mock data
                    loadMockData()
                }
            })
        } catch (e: Exception) {
            // If API setup fails, use mock data
            loadMockData()
        }
    }

    private fun loadMockData() {
        // Mock data berdasarkan data dari database Anda
        val mockData = listOf(
            // Data untuk user id_user: 4 (Nina)
            PeminjamanModel(
                id_pinjam = 1,
                id_user = 4,
                id_barang = 1,
                id_ruangan = null,
                tanggal_pinjam = "2026-01-20 00:44:31",
                tanggal_kembali = null,
                status = "dipinjam",
                kondisi_setelah = null,
                catatan_pengembalian = null,
                jumlah = 1,
                catatan = "-",
                nama_peminjam = null,
                nama_barang = "Proyektor LCD",
                nama_ruangan = null,
                foto_barang = null,
                foto_ruangan = null
            ),
            PeminjamanModel(
                id_pinjam = 3,
                id_user = 4,
                id_barang = 1,
                id_ruangan = null,
                tanggal_pinjam = "2026-01-20 22:55:27",
                tanggal_kembali = null,
                status = "dipinjam",
                kondisi_setelah = null,
                catatan_pengembalian = null,
                jumlah = 1,
                catatan = "untuk matkul",
                nama_peminjam = "nina",
                nama_barang = "Proyektor LCD",
                nama_ruangan = null,
                foto_barang = null,
                foto_ruangan = null
            ),
            PeminjamanModel(
                id_pinjam = 4,
                id_user = 4,
                id_barang = null,
                id_ruangan = 1,
                tanggal_pinjam = "2026-01-20 23:01:25",
                tanggal_kembali = null,
                status = "dipinjam",
                kondisi_setelah = null,
                catatan_pengembalian = null,
                jumlah = 1,
                catatan = "untuk kerjakan tugas",
                nama_peminjam = "nina",
                nama_barang = null,
                nama_ruangan = "Ruang Rapat A",
                foto_barang = null,
                foto_ruangan = null
            ),
            PeminjamanModel(
                id_pinjam = 5,
                id_user = 4,
                id_barang = null,
                id_ruangan = 1,
                tanggal_pinjam = "2026-01-21 00:03:41",
                tanggal_kembali = null,
                status = "dipinjam",
                kondisi_setelah = null,
                catatan_pengembalian = null,
                jumlah = 1,
                catatan = "untuk praktek",
                nama_peminjam = "safira",
                nama_barang = null,
                nama_ruangan = "Ruang Rapat A",
                foto_barang = null,
                foto_ruangan = null
            ),
            // Data untuk user id_user: 3
            PeminjamanModel(
                id_pinjam = 2,
                id_user = 3,
                id_barang = 1,
                id_ruangan = null,
                tanggal_pinjam = "2026-01-20 11:56:42",
                tanggal_kembali = null,
                status = "dipinjam",
                kondisi_setelah = null,
                catatan_pengembalian = null,
                jumlah = 1,
                catatan = "untuk keperluan kelas",
                nama_peminjam = null,
                nama_barang = "Proyektor LCD",
                nama_ruangan = null,
                foto_barang = null,
                foto_ruangan = null
            )
        )

        // Filter berdasarkan user yang sedang login
        val userId = getUserId()
        val filteredData = if (userId > 0) {
            mockData.filter { it.id_user == userId }
        } else {
            mockData // Show all if no user ID
        }

        allPeminjamanList.clear()
        allPeminjamanList.addAll(filteredData)
        peminjamanAdapter.updateData(filteredData)
        updateEmptyState(filteredData.isEmpty())

        val userName = if (userId == 4) "Nina" else if (userId == 3) "User 3" else "Unknown"
        Toast.makeText(this,
            "Menggunakan data demo untuk $userName (${filteredData.size} item). Upload getPeminjaman.php untuk data real.",
            Toast.LENGTH_LONG).show()
    }

    private fun filterPeminjaman(keyword: String) {
        val filtered = if (keyword.isEmpty()) {
            allPeminjamanList
        } else {
            allPeminjamanList.filter {
                it.nama_barang?.contains(keyword, ignoreCase = true) == true ||
                it.nama_ruangan?.contains(keyword, ignoreCase = true) == true ||
                it.nama_peminjam?.contains(keyword, ignoreCase = true) == true ||
                it.catatan?.contains(keyword, ignoreCase = true) == true
            }
        }

        peminjamanAdapter.updateData(filtered)
        updateEmptyState(filtered.isEmpty())
    }

    private fun showReturnBottomSheet(peminjaman: PeminjamanModel) {
        val bottomSheet = KembalikanBottomSheetFragment.newInstance(peminjaman)
        bottomSheet.show(supportFragmentManager, "KembalikanBottomSheet")
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        if (isEmpty) {
            rvPeminjaman.visibility = View.GONE
            emptyState.visibility = View.VISIBLE
        } else {
            rvPeminjaman.visibility = View.VISIBLE
            emptyState.visibility = View.GONE
        }
    }

    fun refreshData() {
        loadPeminjamanData()
    }

    private fun getUserId(): Int {
        // Get user ID from SharedPreferences
        val sharedPref = getSharedPreferences("user_session", Context.MODE_PRIVATE)
        return sharedPref.getInt("id_user", 0)
    }
}