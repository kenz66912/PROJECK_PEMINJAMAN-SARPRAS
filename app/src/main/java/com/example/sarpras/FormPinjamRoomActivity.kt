package com.example.sarpras

import PinjamRoom
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.sarpras.API.ApiRetrofit
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class FormPinjamRoomActivity : AppCompatActivity() {

    private lateinit var etNamaRuangan: EditText
    private lateinit var etNamaPeminjam: EditText
    private lateinit var etCatatan: EditText
    private lateinit var btnPinjam: Button
    private lateinit var btnBatal: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_form_pinjam_room)

        etNamaRuangan = findViewById(R.id.etNamaRuangan)
        etNamaPeminjam = findViewById(R.id.etNamaPeminjam)
        etCatatan = findViewById(R.id.etCatatan)
        btnPinjam = findViewById(R.id.btnPinjam)
        btnBatal = findViewById(R.id.btnBatal)

        val idRuangan = intent.getIntExtra("id_ruangan", -1)
        val namaRuangan = intent.getStringExtra("nama_ruangan")

        etNamaRuangan.setText(namaRuangan ?: "")
        etNamaRuangan.isEnabled = false

        btnBatal.setOnClickListener { finish() }

        btnPinjam.setOnClickListener {
            kirimPeminjaman(idRuangan)
        }
    }

    private fun kirimPeminjaman(idRuangan: Int) {

        val sharedPreferences = getSharedPreferences("user_session", Context.MODE_PRIVATE)
        val idUser = sharedPreferences.getInt("id_user", -1)

        val nama = etNamaPeminjam.text.toString().trim()
        val catatan = etCatatan.text.toString().trim()

        if (nama.isEmpty()) {
            Toast.makeText(this, "Nama peminjam wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        if (idUser == -1 || idRuangan == -1) {
            Toast.makeText(this, "Data user / ruangan tidak valid", Toast.LENGTH_SHORT).show()
            return
        }

        val request = PinjamRoom(
            id_ruangan = idRuangan,
            id_user = idUser,
            nama_peminjam = nama,
            catatan = catatan
        )

        ApiRetrofit().endpoint.pinjamRuangan(request)
            .enqueue(object : Callback<SimpleResponse> {

                override fun onResponse(
                    call: Call<SimpleResponse>,
                    response: Response<SimpleResponse>
                ) {
                    // 🔥 LOG API RESPONSE
                    Log.d("API_RESPONSE", "Code: ${response.code()}")
                    Log.d("API_RESPONSE", "Body: ${response.body()}")
                    Log.d("API_RESPONSE", "Error: ${response.errorBody()?.string()}")

                    if (response.isSuccessful && response.body()?.success == true) {
                        Toast.makeText(
                            this@FormPinjamRoomActivity,
                            "Ruangan berhasil dipinjam",
                            Toast.LENGTH_SHORT
                        ).show()
                        finish()
                    } else {
                        Toast.makeText(
                            this@FormPinjamRoomActivity,
                            response.body()?.message ?: "Gagal melakukan peminjaman",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<SimpleResponse>, t: Throwable) {
                    Log.e("API_RESPONSE", "Failure: ${t.message}")
                    Toast.makeText(
                        this@FormPinjamRoomActivity,
                        "Error: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }
}
