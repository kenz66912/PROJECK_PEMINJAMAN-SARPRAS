// File: UserHomeActivity.kt

package com.example.sarpras

import UserData
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sarpras.API.ApiRetrofit
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.google.android.material.bottomnavigation.BottomNavigationView

class UserHomeActivity : AppCompatActivity() {

    private val api by lazy { ApiRetrofit().endpoint }

    private lateinit var barangAdapter: BarangUserAdapter
    private lateinit var ruanganAdapter: RuanganUserAdapter

    private var currentUserId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_home)

        // Panggil fungsi untuk mengambil dan menampilkan data pengguna
        setupUserDataFromIntent()

        // Panggil fungsi untuk mengatur listener menu kategori
        setupMenuListeners()

        // Panggil fungsi untuk menginisialisasi RecyclerView
        setupRecyclerViews()

        // Ambil & tampilkan data populer (berdasarkan user)
        loadPopulerData()

        // Panggil fungsi untuk mengatur Bottom Navigation
        setupBottomNavigation()
    }

    private fun setupUserDataFromIntent() {
        // Ambil data user (Parcelable) yang dikirim dari LoginActivity
        val userData = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("USER_DATA", UserData::class.java)
        } else {
            // Untuk Android versi lebih lama
            @Suppress("DEPRECATION")
            intent.getParcelableExtra<UserData>("USER_DATA")
        }

        if (userData != null) {
            // Inisialisasi view dari layout CardView
            val tvUserName = findViewById<TextView>(R.id.tv_user_name)
            val tvUserEmail = findViewById<TextView>(R.id.tv_user_email)

            // ================== TAMBAHKAN KODE INI ==================
            val tvUserGender = findViewById<TextView>(R.id.tv_user_gender)
            // =======================================================

            // Set data pengguna ke TextView yang sesuai
            tvUserName.text = userData.nama_lengkap
            tvUserEmail.text = userData.username // Asumsi username adalah email

            // ================== TAMBAHKAN KODE INI ==================
            tvUserGender.text = userData.jenis_kelamin
            // =======================================================

            // Simpan id user untuk request populer
            currentUserId = userData.id_user?.toIntOrNull() ?: -1

            // --- CONTOH MEMUAT FOTO PROFIL DENGAN GLIDE (OPSIONAL) ---
            /*
            val ivUserPhoto = findViewById<ImageView>(R.id.iv_user_photo)
            Glide.with(this)
                .load(userData.foto) // URL gambar dari API
                .placeholder(R.drawable.ic_account) // Gambar default saat memuat
                .error(R.drawable.ic_account)       // Gambar jika gagal dimuat
                .circleCrop()                       // Membuat gambar menjadi bulat
                .into(ivUserPhoto)
            */

        } else {
            // Handle jika tidak ada data user, mungkin kembali ke halaman login
            Toast.makeText(this, "Gagal mendapatkan data pengguna.", Toast.LENGTH_LONG).show()
        }
    }

    private fun setupMenuListeners() {
        val menuBarang = findViewById<LinearLayout>(R.id.menuBarang)
        val menuRuangan = findViewById<LinearLayout>(R.id.menuRuangan)
        val menuTransaksi = findViewById<LinearLayout>(R.id.menuTransaksi)

        menuBarang.setOnClickListener {
            startActivity(Intent(this, MenuBarangUserActivity::class.java))
        }
        menuRuangan.setOnClickListener {
            startActivity(Intent(this, MenuRoomUserActivity::class.java))
        }
        menuTransaksi.setOnClickListener {
            startActivity(Intent(this, MenuPengembalianUserActivity::class.java))
        }
    }

    private fun setupRecyclerViews() {
        val rvBarangPopuler = findViewById<RecyclerView>(R.id.rvBarangPopuler)
        val rvRuanganPopuler = findViewById<RecyclerView>(R.id.rvRuanganPopuler)

        rvBarangPopuler.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvRuanganPopuler.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        barangAdapter = BarangUserAdapter(mutableListOf())
        rvBarangPopuler.adapter = barangAdapter

        ruanganAdapter = RuanganUserAdapter(arrayListOf()) { ruangan ->
            val intent = Intent(this, FormPinjamRoomActivity::class.java)
            intent.putExtra("id_ruangan", ruangan.idRuangan)
            intent.putExtra("nama_ruangan", ruangan.namaRuangan)
            startActivity(intent)
        }
        rvRuanganPopuler.adapter = ruanganAdapter
    }

    private fun loadPopulerData(limit: Int = 5) {
        if (currentUserId <= 0) {
            // fallback: coba ambil dari session kalau userData tidak ada
            val sp = getSharedPreferences("user_session", MODE_PRIVATE)
            currentUserId = sp.getInt("id_user", -1)
        }

        if (currentUserId <= 0) {
            Toast.makeText(this, "User belum login (id_user tidak ditemukan).", Toast.LENGTH_SHORT).show()
            return
        }

        // ====== BARANG POPULER ======
        api.getBarangPopulerUser(currentUserId, limit).enqueue(object : Callback<ResponseModel> {
            override fun onResponse(call: Call<ResponseModel>, response: Response<ResponseModel>) {
                if (!response.isSuccessful) {
                    Toast.makeText(this@UserHomeActivity, "Gagal load barang populer (${response.code()})", Toast.LENGTH_SHORT).show()
                    return
                }

                val list = response.body()?.data?.map { data ->
                    ModelBarang(
                        id_barang = data.id_barang ?: "",
                        nama_barang = data.nama_barang ?: "",
                        stok = data.stok ?: "0",
                        kondisi = data.kondisi ?: "",
                        foto = data.foto
                    )
                } ?: emptyList()

                if (list.isEmpty()) {
                    Toast.makeText(this@UserHomeActivity, "Belum ada barang populer untuk akun ini", Toast.LENGTH_SHORT).show()
                }

                barangAdapter.updateData(list)
            }

            override fun onFailure(call: Call<ResponseModel>, t: Throwable) {
                Toast.makeText(this@UserHomeActivity, "Error load barang populer: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })

        // ====== RUANGAN POPULER ======
        api.getRuanganPopulerUser(currentUserId, limit).enqueue(object : Callback<ResponseModel> {
            override fun onResponse(call: Call<ResponseModel>, response: Response<ResponseModel>) {
                if (!response.isSuccessful) {
                    Toast.makeText(this@UserHomeActivity, "Gagal load ruangan populer (${response.code()})", Toast.LENGTH_SHORT).show()
                    return
                }

                val listDataModel = response.body()?.data
                val listRuangan = listDataModel?.map { dataModel ->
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
                } ?: emptyList()

                if (listRuangan.isEmpty()) {
                    Toast.makeText(this@UserHomeActivity, "Belum ada ruangan populer untuk akun ini", Toast.LENGTH_SHORT).show()
                }

                ruanganAdapter.updateData(listRuangan)
            }

            override fun onFailure(call: Call<ResponseModel>, t: Throwable) {
                Toast.makeText(this@UserHomeActivity, "Error load ruangan populer: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)
        bottomNav.selectedItemId = R.id.nav_home1

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home1 -> true
                R.id.nav_profile1 -> {
                    Toast.makeText(this, "Menu Profil diklik", Toast.LENGTH_SHORT).show()
                    true
                }
                else -> false
            }
        }
    }
}
