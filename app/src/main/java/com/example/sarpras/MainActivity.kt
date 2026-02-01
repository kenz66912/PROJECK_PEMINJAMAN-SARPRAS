package com.example.sarpras

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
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
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.sarpras.API.ApiRetrofit
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File

class MainActivity : AppCompatActivity() {

    private val api by lazy { ApiRetrofit().endpoint }
    private lateinit var rvBarang: RecyclerView
    private lateinit var barangAdapter: BarangAdapter
    private lateinit var emptyState: LinearLayout
    private var photoUri: Uri? = null
    private lateinit var imgPreview: ImageView

    // ================= LAUNCHER UNTUK KAMERA & PERMISSION =================
    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success && photoUri != null) {
                try {
                    contentResolver.openInputStream(photoUri!!)?.use { input ->
                        val bitmap = BitmapFactory.decodeStream(input)
                        imgPreview.setImageBitmap(bitmap)
                        Log.d("Camera", "Preview loaded successfully")
                    } ?: run {
                        Toast.makeText(this, "Gagal memuat preview gambar", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Log.e("Camera", "Error loading preview", e)
                    Toast.makeText(this, "Gagal memuat preview: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }

    private val cameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) openCamera() else Toast.makeText(this, "Izin kamera ditolak", Toast.LENGTH_SHORT).show()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupRecyclerView()
        setupViews()
        loadBarang()
    }

    private fun setupViews() {
        // Empty state
        emptyState = findViewById(R.id.emptyState)

        // Search
        findViewById<TextInputEditText>(R.id.etSearchBarang).addTextChangedListener { text ->
            barangAdapter.filter(text.toString())
        }

        // FAB
        findViewById<FloatingActionButton>(R.id.fab_create).setOnClickListener {
            showCreateBottomSheet()
        }
    }

    private fun setupRecyclerView() {
        rvBarang = findViewById(R.id.rvBarang)
        rvBarang.layoutManager = GridLayoutManager(this, 2)

        // Inisialisasi adapter dengan listener untuk klik update dan delete
        barangAdapter = BarangAdapter(emptyList(),
            onUpdateClickListener = { barang -> showUpdateBottomSheet(barang) },
            onDeleteClickListener = { barang -> showDeleteConfirmation(barang) }
        )
        rvBarang.adapter = barangAdapter
    }

    // ================= API: GET ALL BARANG =================
    private fun loadBarang() {
        api.getBarang().enqueue(object : Callback<ResponseModel> {
            override fun onResponse(call: Call<ResponseModel>, response: Response<ResponseModel>) {
                if (response.isSuccessful) {
                    // Map DataModel ke ModelBarang
                    val list = response.body()?.data?.map { data ->
                        ModelBarang(
                            id_barang = data.id_barang ?: "",
                            nama_barang = data.nama_barang ?: "",
                            stok = data.stok ?: "0",
                            kondisi = data.kondisi ?: "",
                            foto = data.foto
                        )
                    } ?: emptyList()
                    barangAdapter.updateData(list)
                    // Handle empty state
                    if (list.isEmpty()) {
                        rvBarang.visibility = View.GONE
                        emptyState.visibility = View.VISIBLE
                    } else {
                        rvBarang.visibility = View.VISIBLE
                        emptyState.visibility = View.GONE
                    }
                }
            }

            override fun onFailure(call: Call<ResponseModel>, t: Throwable) {
                Log.e("API", "Load failed: ${t.localizedMessage}", t)
                rvBarang.visibility = View.GONE
                emptyState.visibility = View.VISIBLE
            }
        })
    }

    // ================= BOTTOM SHEET: CREATE =================
    @SuppressLint("MissingInflatedId")
    private fun showCreateBottomSheet() {
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.bottomsheet_create_barang, null)

        val tvSheetTitle = view.findViewById<TextView>(R.id.tvSheetTitle)
        val etNama = view.findViewById<TextInputEditText>(R.id.etNama)
        val etStok = view.findViewById<TextInputEditText>(R.id.etStok)
        val etKondisi = view.findViewById<MaterialAutoCompleteTextView>(R.id.etKondisi)
        val btnFoto = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnFoto)
        val btnSimpan = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSimpan)
        val btnBatal = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnBatal)
        imgPreview = view.findViewById(R.id.imgPreview)

        tvSheetTitle?.text = "Tambah Barang Baru"
        photoUri = null
        imgPreview.setImageResource(R.drawable.bg_image_placeholder)

        val kondisiList = arrayOf("Baik", "Rusak", "Hilang")
        etKondisi.setAdapter(ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, kondisiList))

        btnFoto.setOnClickListener { requestCameraPermission() }
        btnBatal.setOnClickListener { dialog.dismiss() }

        btnSimpan.setOnClickListener {
            val nama = etNama.text.toString().trim()
            val stok = etStok.text.toString().trim()
            val kondisi = etKondisi.text.toString().trim()

            if (nama.isEmpty() || stok.isEmpty() || kondisi.isEmpty()) {
                Toast.makeText(this, "Lengkapi semua data!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            createBarang(nama, stok, kondisi, photoUri)
            dialog.dismiss()
        }

        dialog.setContentView(view)
        dialog.show()
    }

    // ================= BOTTOM SHEET: UPDATE =================
    @SuppressLint("MissingInflatedId")
    private fun showUpdateBottomSheet(barang: ModelBarang) {
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.bottomsheet_create_barang, null)

        // Ambil referensi view
        val tvSheetTitle = view.findViewById<TextView>(R.id.tvSheetTitle)
        val etNama = view.findViewById<TextInputEditText>(R.id.etNama)
        val etStok = view.findViewById<TextInputEditText>(R.id.etStok)
        val etKondisi = view.findViewById<MaterialAutoCompleteTextView>(R.id.etKondisi)
        val btnFoto = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnFoto)
        val btnSimpan = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSimpan)
        val btnBatal = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnBatal)
        imgPreview = view.findViewById(R.id.imgPreview)

        // Ubah UI untuk mode update
        tvSheetTitle?.text = "Update Barang"
        btnSimpan.text = "Simpan Perubahan"
        photoUri = null // Reset URI, foto baru hanya jika kamera dibuka

        // Isi form dengan data yang ada
        etNama.setText(barang.nama_barang)
        etStok.setText(barang.stok.toString())
        etKondisi.setText(barang.kondisi, false)

        // Muat preview gambar yang sudah ada
        Glide.with(this)
            .load("http://192.168.1.5/sarpras_api/uploads/${barang.foto}")
            .placeholder(R.drawable.ic_barang)
            .error(R.drawable.ic_barang)
            .into(imgPreview)

        val kondisiList = arrayOf("Baik", "Rusak", "Hilang")
        etKondisi.setAdapter(ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, kondisiList))

        btnFoto.setOnClickListener { requestCameraPermission() }
        btnBatal.setOnClickListener { dialog.dismiss() }

        btnSimpan.setOnClickListener {
            val nama = etNama.text.toString().trim()
            val stok = etStok.text.toString().trim()
            val kondisi = etKondisi.text.toString().trim()

            if (nama.isEmpty() || stok.isEmpty() || kondisi.isEmpty()) {
                Toast.makeText(this, "Lengkapi semua data!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            // Panggil API update dengan foto baru (jika ada)
            updateBarang(barang.id_barang, nama, stok, kondisi, photoUri)
            dialog.dismiss()
        }

        dialog.setContentView(view)
        dialog.show()
    }

    // ================= DIALOG KONFIRMASI DELETE =================
    private fun showDeleteConfirmation(barang: ModelBarang) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Barang")
            .setMessage("Apakah Anda yakin ingin menghapus '${barang.nama_barang}'?")
            .setPositiveButton("Hapus") { _, _ ->
                deleteBarang(barang.id_barang)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // ================= KAMERA & PERMISSIONS =================
    private fun requestCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            openCamera()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun openCamera() {
        try {
            val photoDir = File(filesDir, "photos").apply { if (!exists()) mkdirs() }
            val photoFile = File.createTempFile("IMG_", ".jpg", photoDir)
            val uri = FileProvider.getUriForFile(this, "$packageName.provider", photoFile)
            photoUri = uri
            cameraLauncher.launch(uri)
        } catch (e: Exception) {
            Log.e("Camera", "Error opening camera", e)
            Toast.makeText(this, "Gagal membuka kamera: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    // ================= API: CREATE =================
    private fun createBarang(nama: String, stok: String, kondisi: String, fotoUri: Uri?) {
        val fotoData = if (fotoUri != null) encodeUriToBase64(fotoUri) else ""

        val barangRequest = BarangRequest(
            nama_barang = nama,
            stok = stok.toIntOrNull() ?: 0,
            kondisi = kondisi,
            foto = fotoData
        )

        api.createBarangJson(barangRequest).enqueue(object : Callback<CreateBarangResponse> {
            override fun onResponse(call: Call<CreateBarangResponse>, response: Response<CreateBarangResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@MainActivity, response.body()?.message, Toast.LENGTH_SHORT).show()
                    loadBarang()
                } else {
                    Log.e("API", "Create failed: ${response.code()} - ${response.errorBody()?.string()}")
                    Toast.makeText(this@MainActivity, "Gagal menambahkan: ${response.message()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<CreateBarangResponse>, t: Throwable) {
                Log.e("API", "Create failed", t)
                Toast.makeText(this@MainActivity, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        })
    }

    // ================= API: UPDATE =================
    private fun updateBarang(idBarang: String, nama: String, stok: String, kondisi: String, fotoUri: Uri?) {
        val fotoData = if (fotoUri != null) encodeUriToBase64(fotoUri) else ""

        val barangRequest = BarangRequest(
            id_barang = idBarang, // ID untuk update
            nama_barang = nama,
            stok = stok.toIntOrNull() ?: 0,
            kondisi = kondisi,
            foto = fotoData
        )

        api.updateBarang(barangRequest).enqueue(object : Callback<CreateBarangResponse> {
            override fun onResponse(call: Call<CreateBarangResponse>, response: Response<CreateBarangResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@MainActivity, "Barang berhasil diperbarui", Toast.LENGTH_SHORT).show()
                    loadBarang()
                } else {
                    Log.e("API", "Update failed: ${response.code()} - ${response.errorBody()?.string()}")
                    Toast.makeText(this@MainActivity, "Gagal memperbarui: ${response.message()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<CreateBarangResponse>, t: Throwable) {
                Log.e("API", "Update failed", t)
                Toast.makeText(this@MainActivity, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        })
    }

    // ================= API: DELETE =================
    private fun deleteBarang(idBarang: String) {
        val deleteRequest = mapOf("id_barang" to idBarang)

        api.deleteBarang(deleteRequest).enqueue(object : Callback<CreateBarangResponse> {
            override fun onResponse(call: Call<CreateBarangResponse>, response: Response<CreateBarangResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@MainActivity, response.body()?.message ?: "Barang berhasil dihapus", Toast.LENGTH_SHORT).show()
                    loadBarang()
                } else {
                    Log.e("API", "Delete failed: ${response.code()} - ${response.errorBody()?.string()}")
                    Toast.makeText(this@MainActivity, "Gagal menghapus: ${response.message()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<CreateBarangResponse>, t: Throwable) {
                Log.e("API", "Delete failed", t)
                Toast.makeText(this@MainActivity, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        })
    }

    // ================= FUNGSI HELPER: ENCODE GAMBAR =================
    private fun encodeUriToBase64(uri: Uri): String? {
        return try {
            contentResolver.openInputStream(uri)?.use { inputStream ->
                val options = BitmapFactory.Options().apply { inSampleSize = 2 } // Mengecilkan ukuran gambar
                val bitmap = BitmapFactory.decodeStream(inputStream, null, options)
                val byteArrayOutputStream = java.io.ByteArrayOutputStream()
                bitmap?.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream)
                android.util.Base64.encodeToString(byteArrayOutputStream.toByteArray(), android.util.Base64.DEFAULT)
            }
        } catch (e: Exception) {
            Log.e("Upload", "Error encoding image to Base64", e)
            Toast.makeText(this, "Gagal memproses gambar: ${e.message}", Toast.LENGTH_SHORT).show()
            null
        }
    }
}
