package com.example.sarpras

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.sarpras.API.ApiRetrofit
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class FormPinjamActivity : AppCompatActivity() {

    private lateinit var etNamaBarang: EditText
    private lateinit var etNamaPeminjam: EditText
    private lateinit var etJumlah: EditText
    private lateinit var etCatatan: EditText
    private lateinit var btnPinjam: Button
    private lateinit var btnBatal: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_form_pinjam)

        etNamaBarang = findViewById(R.id.etNamaBarang)
        etNamaPeminjam = findViewById(R.id.etNamaPeminjam)
        etJumlah = findViewById(R.id.etJumlah)
        etCatatan = findViewById(R.id.etCatatan)
        btnPinjam = findViewById(R.id.btnPinjam)
        btnBatal = findViewById(R.id.btnBatal)

        val namaBarang = intent.getStringExtra("nama_barang")
        val idBarang = intent.getStringExtra("id_barang")

        etNamaBarang.setText(namaBarang ?: "")
        etNamaBarang.isEnabled = false

        btnBatal.setOnClickListener { finish() }

        btnPinjam.setOnClickListener {
            kirimPeminjaman(idBarang)
        }
    }

    private fun kirimPeminjaman(idBarang: String?) {
        val sharedPreferences = getSharedPreferences("user_session", Context.MODE_PRIVATE)
        val idUser = sharedPreferences.getInt("id_user", -1)

        val nama = etNamaPeminjam.text.toString().trim()
        val jumlahStr = etJumlah.text.toString().trim()
        val catatan = etCatatan.text.toString().trim()

        if (nama.isEmpty() || jumlahStr.isEmpty()) {
            Toast.makeText(this, "Nama & jumlah wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        if (idUser == -1) {
            Toast.makeText(this, "User tidak ditemukan, silakan login kembali", Toast.LENGTH_SHORT).show()
            return
        }

        val jumlah = jumlahStr.toIntOrNull()
        if (jumlah == null || jumlah <= 0) {
            Toast.makeText(this, "Jumlah tidak valid", Toast.LENGTH_SHORT).show()
            return
        }

        val request = PinjamRequest(
            id_barang = idBarang?.toInt() ?: 0,
            id_user = idUser,
            nama_peminjam = nama,
            jumlah = jumlah,
            catatan = catatan
        )

        Log.d("FormPinjamActivity", "Request: $request")

        ApiRetrofit().endpoint.pinjamBarang(request)
            .enqueue(object : Callback<SimpleResponse> {

                override fun onResponse(
                    call: Call<SimpleResponse>,
                    response: Response<SimpleResponse>
                ) {
                    if (response.isSuccessful && response.body()?.success == true) {
                        Toast.makeText(this@FormPinjamActivity, "Berhasil meminjam", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        val msg = response.body()?.message ?: "Gagal meminjam"
                        Toast.makeText(this@FormPinjamActivity, msg, Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<SimpleResponse>, t: Throwable) {
                    Toast.makeText(this@FormPinjamActivity, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }
}
