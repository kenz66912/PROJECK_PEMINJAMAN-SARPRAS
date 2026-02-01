package com.example.sarpras

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.sarpras.API.ApiRetrofit
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.floatingactionbutton.FloatingActionButton
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.LinearLayout
import com.google.android.material.tabs.TabLayout
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textfield.TextInputEditText
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MenuDataUser : AppCompatActivity() {

    private lateinit var rvUsers: RecyclerView
    private lateinit var userAdapter: UserAdapter
    private lateinit var tabLayout: TabLayout
    private lateinit var emptyState: LinearLayout
    private lateinit var etSearchUser: TextInputEditText
    private val allUsersList = mutableListOf<UserModel>()
    private val api by lazy { ApiRetrofit().endpoint }
    private var currentFilter: String? = null // "admin" or "user" or null for all
    private var currentSearchQuery: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu_data_user)

        rvUsers = findViewById(R.id.rvUsers)
        tabLayout = findViewById(R.id.tabLayout)
        emptyState = findViewById(R.id.emptyState)
        etSearchUser = findViewById(R.id.etSearchUser)
        rvUsers.layoutManager = LinearLayoutManager(this)

        userAdapter = UserAdapter(
            emptyList(),
            onEditClick = { user ->
                showCreateOrUpdateBottomSheet(user)
            },
            onDeleteClick = { user ->
                showDeleteConfirmation(user)
            }
        )

        rvUsers.adapter = userAdapter

        // Setup TabLayout
        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> filterUsers("admin")
                    1 -> filterUsers("user")
                    else -> filterUsers(null)
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        // Setup Search
        etSearchUser.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentSearchQuery = s?.toString() ?: ""
                applyFilters()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // FAB untuk tambah user baru
        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            showCreateOrUpdateBottomSheet(null)
        }

        fetchUsers()
    }

    private fun filterUsers(role: String?) {
        currentFilter = role
        applyFilters()
    }

    private fun applyFilters() {
        // 1. Mulai dengan daftar lengkap
        var filteredList = allUsersList    // 2. Filter berdasarkan tab (role) yang aktif
        if (currentFilter != null) {
            filteredList = filteredList.filter { it.role == currentFilter }.toMutableList()
        }

        // 3. Filter berdasarkan query pencarian dari hasil filter role
        if (currentSearchQuery.isNotEmpty()) {
            val keyword = currentSearchQuery.lowercase()
            filteredList = filteredList.filter { user ->
                user.namaLengkap.lowercase().contains(keyword) ||
                        user.username.lowercase().contains(keyword) ||
                        user.role.lowercase().contains(keyword) ||
                        user.status.lowercase().contains(keyword) ||
                        user.noTelp?.lowercase()?.contains(keyword) == true
            }.toMutableList()
        }

        // 4. Update adapter dengan hasil akhir yang sudah difilter
        userAdapter.updateData(filteredList)

        // 5. Perbarui tampilan empty state
        updateEmptyState(filteredList.isEmpty())
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        emptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
    }

    private fun fetchUsers() {
        api.getUsers().enqueue(object : Callback<UserResponseModel> {
            override fun onResponse(
                call: Call<UserResponseModel>,
                response: Response<UserResponseModel>
            ) {
                if (response.isSuccessful) {
                    val userResponse = response.body()
                    if (userResponse?.success == true && userResponse.data != null) {
                        allUsersList.clear()
                        allUsersList.addAll(userResponse.data)
                        // Reset search dan apply filters
                        currentSearchQuery = ""
                        etSearchUser.setText("")
                        filterUsers(currentFilter) // Re-apply current filter
                    } else {
                        Toast.makeText(
                            this@MenuDataUser,
                            userResponse?.message ?: "Data tidak ditemukan",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    Log.e("API", "Get users failed: ${response.code()} - ${response.errorBody()?.string()}")
                    Toast.makeText(
                        this@MenuDataUser,
                        "Gagal mengambil data: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<UserResponseModel>, t: Throwable) {
                Log.e("API", "Get users failed", t)
                Toast.makeText(
                    this@MenuDataUser,
                    "Gagal terhubung ke server: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    // ================= BOTTOM SHEET: CREATE/UPDATE USER =================
    private fun showCreateOrUpdateBottomSheet(user: UserModel?) {
        val isCreate = user == null
        val dialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.bottomsheet_create_user, null)

        // Initialize views
        val tvSheetTitle = view.findViewById<TextView>(R.id.tvSheetTitle)
        val etUsername = view.findViewById<TextInputEditText>(R.id.etUsername)
        val etPassword = view.findViewById<TextInputEditText>(R.id.etPassword)
        val etNama = view.findViewById<TextInputEditText>(R.id.etNama)
        val etTelp = view.findViewById<TextInputEditText>(R.id.etTelp)
        val spGender = view.findViewById<MaterialAutoCompleteTextView>(R.id.spGender)
        val spRole = view.findViewById<MaterialAutoCompleteTextView>(R.id.spRole)
        val spStatus = view.findViewById<MaterialAutoCompleteTextView>(R.id.spStatus)
        val btnSimpan = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSimpan)
        val btnBatal = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnBatal)

        // Setup UI
        tvSheetTitle?.text = if (isCreate) "Tambah User Baru" else "Update User"
        btnSimpan.text = if (isCreate) "Tambah User" else "Simpan Perubahan"

        // Setup dropdowns
        val jenisKelaminList = arrayOf("male", "female")
        spGender.setAdapter(ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, jenisKelaminList))

        val roleList = arrayOf("admin", "user")
        spRole.setAdapter(ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, roleList))

        val statusList = arrayOf("aktif", "tidak_aktif")
        spStatus.setAdapter(ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, statusList))

        // Jika update, isi form dengan data yang ada
        if (!isCreate && user != null) {
            etUsername.setText(user.username)
            etNama.setText(user.namaLengkap)
            etTelp.setText(user.noTelp ?: "")
            spGender.setText(user.jenisKelamin ?: "", false)
            spRole.setText(user.role, false)
            spStatus.setText(user.status, false)
            // Password tidak diisi untuk update (opsional)
            etPassword.hint = ""
        }

        btnBatal.setOnClickListener { dialog.dismiss() }

        btnSimpan.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val namaLengkap = etNama.text.toString().trim()
            val noTelp = etTelp.text.toString().trim()
            val jenisKelamin = spGender.text.toString().trim()
            val role = spRole.text.toString().trim()
            val status = spStatus.text.toString().trim()

            if (username.isEmpty() || namaLengkap.isEmpty()) {
                Toast.makeText(this, "Username dan nama lengkap wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (isCreate && password.isEmpty()) {
                Toast.makeText(this, "Password wajib diisi untuk user baru!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (isCreate) {
                createUser(username, password, namaLengkap, noTelp, jenisKelamin, role, status)
            } else {
                updateUser(user.id, username, password, namaLengkap, noTelp, jenisKelamin, role, status)
            }
            dialog.dismiss()
        }

        dialog.setContentView(view)
        dialog.show()
    }

    // ================= API: CREATE USER =================
    private fun createUser(username: String, password: String, namaLengkap: String, noTelp: String, jenisKelamin: String, role: String, status: String) {
        val request = UserRequest(
            username = username,
            password = password,
            namaLengkap = namaLengkap,
            noTelp = if (noTelp.isEmpty()) null else noTelp,
            jenisKelamin = if (jenisKelamin.isEmpty()) null else jenisKelamin,
            role = role,
            status = status
        )

        api.createUser(request).enqueue(object : Callback<CreateBarangResponse> {
            override fun onResponse(call: Call<CreateBarangResponse>, response: Response<CreateBarangResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@MenuDataUser, response.body()?.message ?: "User berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                    fetchUsers()
                } else {
                    Log.e("API", "Create user failed: ${response.code()} - ${response.errorBody()?.string()}")
                    Toast.makeText(this@MenuDataUser, "Gagal menambahkan user: ${response.message()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<CreateBarangResponse>, t: Throwable) {
                Log.e("API", "Create user failed", t)
                Toast.makeText(this@MenuDataUser, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        })
    }

    // ================= API: UPDATE USER =================
    private fun updateUser(id: Int, username: String, password: String, namaLengkap: String, noTelp: String, jenisKelamin: String, role: String, status: String) {
        val request = UserRequest(
            id = id,
            username = username,
            password = if (password.isEmpty()) null else password,
            namaLengkap = namaLengkap,
            noTelp = if (noTelp.isEmpty()) null else noTelp,
            jenisKelamin = if (jenisKelamin.isEmpty()) null else jenisKelamin,
            role = role,
            status = status
        )

        api.updateUser(request).enqueue(object : Callback<CreateBarangResponse> {
            override fun onResponse(call: Call<CreateBarangResponse>, response: Response<CreateBarangResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@MenuDataUser, response.body()?.message ?: "User berhasil diperbarui", Toast.LENGTH_SHORT).show()
                    fetchUsers()
                } else {
                    Log.e("API", "Update user failed: ${response.code()} - ${response.errorBody()?.string()}")
                    Toast.makeText(this@MenuDataUser, "Gagal memperbarui user: ${response.message()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<CreateBarangResponse>, t: Throwable) {
                Log.e("API", "Update user failed", t)
                Toast.makeText(this@MenuDataUser, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        })
    }

    // ================= DIALOG KONFIRMASI DELETE =================
    private fun showDeleteConfirmation(user: UserModel) {
        AlertDialog.Builder(this)
            .setTitle("Hapus User")
            .setMessage("Apakah Anda yakin ingin menghapus user '${user.namaLengkap}'?")
            .setPositiveButton("Hapus") { _, _ ->
                deleteUser(user.id)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // ================= API: DELETE USER =================
    private fun deleteUser(id: Int) {
        val request = mapOf("id" to id.toString())

        api.deleteUser(request).enqueue(object : Callback<CreateBarangResponse> {
            override fun onResponse(call: Call<CreateBarangResponse>, response: Response<CreateBarangResponse>) {
                if (response.isSuccessful) {
                    Toast.makeText(this@MenuDataUser, response.body()?.message ?: "User berhasil dihapus", Toast.LENGTH_SHORT).show()
                    fetchUsers()
                } else {
                    Log.e("API", "Delete user failed: ${response.code()} - ${response.errorBody()?.string()}")
                    Toast.makeText(this@MenuDataUser, "Gagal menghapus user: ${response.message()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<CreateBarangResponse>, t: Throwable) {
                Log.e("API", "Delete user failed", t)
                Toast.makeText(this@MenuDataUser, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
