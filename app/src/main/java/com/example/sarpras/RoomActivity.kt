// File: RoomActivity.kt
package com.example.sarpras

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import java.io.ByteArrayOutputStream
import com.example.sarpras.API.ApiRetrofit
import com.example.sarpras.API.ApiService
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File

class RoomActivity : AppCompatActivity() {

    private val api: ApiService by lazy { ApiRetrofit().endpoint }
    private lateinit var rvRuangan: RecyclerView
    private lateinit var roomAdapter: RoomAdapter
    private lateinit var emptyState: LinearLayout
    private var photoUri: Uri? = null

    // Launchers
    private var currentImgPreview: ImageView? = null // Untuk menyimpan referensi imgPreview dari bottom sheet
    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && photoUri != null) {
            Toast.makeText(this, "Foto berhasil diambil", Toast.LENGTH_SHORT).show()
            // Update preview image jika ada
            currentImgPreview?.let { preview ->
                Glide.with(this)
                    .load(photoUri)
                    .placeholder(R.drawable.ic_room)
                    .error(R.drawable.ic_room)
                    .into(preview)
            }
        } else {
            Toast.makeText(this, "Gagal mengambil foto", Toast.LENGTH_SHORT).show()
        }
    }

    private val cameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) openCamera() else Toast.makeText(this, "Izin kamera ditolak", Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_room)
        setupRecyclerView()
        setupViews()
    }

    override fun onResume() {
        super.onResume()
        loadRuangan() // Muat data setiap kembali ke activity
    }

    private fun setupViews() {
        emptyState = findViewById(R.id.emptyState)
        findViewById<TextInputEditText>(R.id.etSearchRuangan).addTextChangedListener { roomAdapter.filter(it.toString()) }
        findViewById<FloatingActionButton>(R.id.fab_create_ruangan).setOnClickListener { showCreateOrUpdateBottomSheet(null) }
    }

    private fun setupRecyclerView() {
        rvRuangan = findViewById(R.id.rvRuangan)
        roomAdapter = RoomAdapter(
            emptyList(),
            onUpdateClickListener = { showCreateOrUpdateBottomSheet(it) },
            onDeleteClickListener = { showDeleteConfirmation(it) }
        )
        rvRuangan.layoutManager = LinearLayoutManager(this)
        rvRuangan.adapter = roomAdapter
    }

    private fun loadRuangan() {
        api.getRuangan().enqueue(object : Callback<ResponseModel> {
            override fun onResponse(call: Call<ResponseModel>, response: Response<ResponseModel>) {
                if (response.isSuccessful) {
                    // Mapping dari DataModel ke ModelRuangan sesuai struktur database
                    val listRuangan = response.body()?.data?.mapNotNull { data ->
                        ModelRuangan(
                            idRuangan = data.id_ruangan?.toIntOrNull() ?: 0,
                            namaRuangan = data.nama_ruangan ?: "",
                            lokasi = data.lokasi,
                            kapasitas = data.kapasitas?.toIntOrNull(),
                            deskripsi = data.deskripsi,
                            fasilitas = data.fasilitas,
                            status = data.status ?: "tersedia", // Default: tersedia
                            foto = data.foto
                        )
                    } ?: emptyList()

                    roomAdapter.updateData(listRuangan)
                    updateEmptyState(listRuangan.isEmpty())
                } else {
                    Toast.makeText(this@RoomActivity, "Gagal memuat data", Toast.LENGTH_SHORT).show()
                    Log.e("API_LOAD", "Error: ${response.code()} - ${response.message()}")
                }
            }

            override fun onFailure(call: Call<ResponseModel>, t: Throwable) {
                Toast.makeText(this@RoomActivity, "Koneksi Gagal: ${t.message}", Toast.LENGTH_SHORT).show()
                Log.e("API_LOAD", "Failure: ${t.message}", t)
                updateEmptyState(true)
            }
        })
    }

    private fun showDeleteConfirmation(ruangan: ModelRuangan) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Ruangan")
            .setMessage("Anda yakin ingin menghapus '${ruangan.namaRuangan}'?")
            .setPositiveButton("Hapus") { _, _ -> deleteRuangan(ruangan.idRuangan) }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteRuangan(id: Int) {
        if (id == 0) {
            Toast.makeText(this, "ID Ruangan tidak valid.", Toast.LENGTH_SHORT).show()
            return
        }
        // PERBAIKAN KUNCI: Mengirim Map dengan key "id_ruangan"
        val requestBody = mapOf("id_ruangan" to id.toString())
        api.deleteRuangan(requestBody).enqueue(object : Callback<CreateBarangResponse> {
            override fun onResponse(call: Call<CreateBarangResponse>, response: Response<CreateBarangResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    Toast.makeText(this@RoomActivity, "Ruangan berhasil dihapus", Toast.LENGTH_SHORT).show()
                    loadRuangan() // Refresh data
                } else {
                    val errorMsg = response.errorBody()?.string() ?: response.body()?.message ?: "Gagal menghapus"
                    Toast.makeText(this@RoomActivity, errorMsg, Toast.LENGTH_LONG).show()
                    Log.e("API_DELETE", "Error: $errorMsg")
                }
            }
            override fun onFailure(call: Call<CreateBarangResponse>, t: Throwable) {
                Toast.makeText(this@RoomActivity, "Koneksi Gagal: ${t.message}", Toast.LENGTH_SHORT).show()
                Log.e("API_DELETE", "Failure: ${t.message}", t)
            }
        })
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        rvRuangan.visibility = if (isEmpty) View.GONE else View.VISIBLE
        emptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
    }

    // ... fungsi kamera dan lain-lain tetap sama ...
    private fun requestCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) openCamera()
        else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
    }

    private fun openCamera() {
        try {
            val photoDir = File(filesDir, "photos").apply { mkdirs() }
            val photoFile = File.createTempFile("IMG_", ".jpg", photoDir)
            photoUri = FileProvider.getUriForFile(this, "$packageName.provider", photoFile)
            cameraLauncher.launch(photoUri!!) // photoUri guaranteed to be non-null here
        } catch (e: Exception) {
            Log.e("Camera", "Error: ${e.message}", e)
        }
    }

    // ================= BOTTOM SHEET: CREATE/UPDATE RUANGAN =================
    @SuppressLint("MissingInflatedId")
    private fun showCreateOrUpdateBottomSheet(ruangan: ModelRuangan?) {
        val isCreate = ruangan == null
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.bottomsheet_create_ruangan, null)

        // Initialize views
        val tvSheetTitle = view.findViewById<TextView>(R.id.tvSheetTitle)
        val etNamaRuangan = view.findViewById<TextInputEditText>(R.id.etNamaRuangan)
        val etKapasitas = view.findViewById<TextInputEditText>(R.id.etKapasitas)
        val etLokasi = view.findViewById<TextInputEditText>(R.id.etLokasi)
        val etFasilitas = view.findViewById<TextInputEditText>(R.id.etFasilitas)
        val etStatus = view.findViewById<MaterialAutoCompleteTextView>(R.id.etStatusRuangan)
        val imgPreview = view.findViewById<ImageView>(R.id.imgPreview)
        val btnFoto = view.findViewById<MaterialButton>(R.id.btnFoto)
        val btnSimpan = view.findViewById<MaterialButton>(R.id.btnSimpan)
        val btnBatal = view.findViewById<MaterialButton>(R.id.btnBatal)

        // Simpan referensi imgPreview untuk update setelah foto diambil
        currentImgPreview = imgPreview
        photoUri = null // Reset photoUri untuk form baru

        // Setup UI
        tvSheetTitle?.text = if (isCreate) "Tambah Ruangan Baru" else "Update Ruangan"
        btnSimpan.text = if (isCreate) "Tambah Ruangan" else "Simpan Perubahan"

        // Setup dropdown for status sesuai enum database: 'tersedia', 'dipakai', 'perbaikan'
        val statusList = arrayOf("tersedia", "dipakai", "perbaikan")
        etStatus.setAdapter(ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, statusList))

        // Cari field deskripsi jika ada
        val etDeskripsi = view.findViewById<TextInputEditText>(R.id.etDeskripsi)

        // Fill form if updating
        if (!isCreate) {
            etNamaRuangan.setText(ruangan?.namaRuangan ?: "")
            etKapasitas.setText(ruangan?.kapasitas?.toString() ?: "")
            etLokasi.setText(ruangan?.lokasi ?: "")
            etDeskripsi?.setText(ruangan?.deskripsi ?: "")
            etFasilitas.setText(ruangan?.fasilitas ?: "")
            etStatus.setText(ruangan?.status ?: "tersedia", false)

            // Load existing image preview
            Glide.with(this)
                .load("http://192.168.1.5/sarpras_api/uploads/${ruangan?.foto}")
                .placeholder(R.drawable.ic_room)
                .error(R.drawable.ic_room)
                .into(imgPreview)
        } else {
            // Set default image for create
            imgPreview.setImageResource(R.drawable.ic_room)
        }

        // Setup button listeners
        btnFoto.setOnClickListener { requestCameraPermission() }
        btnBatal.setOnClickListener { dialog.dismiss() }

        btnSimpan.setOnClickListener {
            val nama = etNamaRuangan.text.toString().trim()
            val kapasitas = etKapasitas.text.toString().trim()
            val lokasi = etLokasi.text.toString().trim()
            val deskripsi = etDeskripsi?.text.toString().trim()
            val fasilitas = etFasilitas.text.toString().trim()
            val status = etStatus.text.toString().trim()

            if (nama.isEmpty() || kapasitas.isEmpty() || lokasi.isEmpty() || status.isEmpty()) {
                Toast.makeText(this, "Lengkapi data wajib (Nama, Kapasitas, Lokasi, Status)!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (isCreate) {
                createRuangan(nama, kapasitas, lokasi, deskripsi, fasilitas, status, photoUri)
            } else {
                updateRuangan(ruangan?.idRuangan?.toString() ?: "", nama, kapasitas, lokasi, deskripsi, fasilitas, status, photoUri)
            }
            dialog.dismiss()
        }

        dialog.setContentView(view)
        dialog.show()
    }

    // ================= API: CREATE RUANGAN =================
    private fun createRuangan(nama: String, kapasitas: String, lokasi: String, deskripsi: String, fasilitas: String, status: String, fotoUri: Uri?) {
        val fotoData = if (fotoUri != null) encodeUriToBase64(fotoUri) else null

        val ruanganRequest = RuanganRequest(
            namaRuangan = nama,
            lokasi = lokasi,
            kapasitas = kapasitas.toIntOrNull(),
            deskripsi = deskripsi.ifEmpty { null },
            fasilitas = fasilitas.ifEmpty { null },
            status = status,
            foto = fotoData
        )

        api.createRuanganJson(ruanganRequest).enqueue(object : Callback<CreateBarangResponse> {
            override fun onResponse(call: Call<CreateBarangResponse>, response: Response<CreateBarangResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    Toast.makeText(this@RoomActivity, "Ruangan berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                    loadRuangan()
                } else {
                    val errorMsg = response.errorBody()?.string() ?: response.body()?.message ?: "Gagal menambahkan ruangan"
                    Toast.makeText(this@RoomActivity, errorMsg, Toast.LENGTH_LONG).show()
                    Log.e("API_CREATE", "Error: $errorMsg")
                }
            }

            override fun onFailure(call: Call<CreateBarangResponse>, t: Throwable) {
                Toast.makeText(this@RoomActivity, "Koneksi Gagal: ${t.message}", Toast.LENGTH_SHORT).show()
                Log.e("API_CREATE", "Failure: ${t.message}", t)
            }
        })
    }

    // ================= API: UPDATE RUANGAN =================
    private fun updateRuangan(idRuangan: String, nama: String, kapasitas: String, lokasi: String, deskripsi: String, fasilitas: String, status: String, fotoUri: Uri?) {
        val fotoData = if (fotoUri != null) encodeUriToBase64(fotoUri) else null

        val ruanganRequest = RuanganRequest(
            idRuangan = idRuangan.toIntOrNull(),
            namaRuangan = nama,
            lokasi = lokasi,
            kapasitas = kapasitas.toIntOrNull(),
            deskripsi = deskripsi.ifEmpty { null },
            fasilitas = fasilitas.ifEmpty { null },
            status = status,
            foto = fotoData
        )

        api.updateRuangan(ruanganRequest).enqueue(object : Callback<CreateBarangResponse> {
            override fun onResponse(call: Call<CreateBarangResponse>, response: Response<CreateBarangResponse>) {
                if (response.isSuccessful && response.body()?.success == true) {
                    Toast.makeText(this@RoomActivity, "Ruangan berhasil diperbarui", Toast.LENGTH_SHORT).show()
                    loadRuangan()
                } else {
                    val errorMsg = response.errorBody()?.string() ?: response.body()?.message ?: "Gagal memperbarui ruangan"
                    Toast.makeText(this@RoomActivity, errorMsg, Toast.LENGTH_LONG).show()
                    Log.e("API_UPDATE", "Error: $errorMsg")
                }
            }

            override fun onFailure(call: Call<CreateBarangResponse>, t: Throwable) {
                Toast.makeText(this@RoomActivity, "Koneksi Gagal: ${t.message}", Toast.LENGTH_SHORT).show()
                Log.e("API_UPDATE", "Failure: ${t.message}", t)
            }
        })
    }

    // ================= HELPER: ENCODE IMAGE =================
    private fun encodeUriToBase64(uri: Uri): String? {
        return try {
            contentResolver.openInputStream(uri)?.use { inputStream ->
                val options = BitmapFactory.Options().apply { inSampleSize = 2 }
                val bitmap = BitmapFactory.decodeStream(inputStream, null, options)
                val byteArrayOutputStream = ByteArrayOutputStream()
                bitmap?.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream)
                Base64.encodeToString(byteArrayOutputStream.toByteArray(), Base64.DEFAULT)
            }
        } catch (e: Exception) {
            Log.e("Upload", "Error encoding image to Base64", e)
            Toast.makeText(this, "Gagal memproses gambar: ${e.message}", Toast.LENGTH_SHORT).show()
            null
        }
    }
}
