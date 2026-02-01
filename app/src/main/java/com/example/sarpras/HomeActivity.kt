package com.example.sarpras

import UserData
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.google.android.material.bottomnavigation.BottomNavigationView

class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // Panggil fungsi untuk setup data admin dari Intent
        setupAdminDataFromIntent()

        // Panggil fungsi untuk setup menu-menu
        setupMenuListeners()

        // Panggil fungsi untuk setup bottom navigation
        setupBottomNavigation()
    }

    private fun setupAdminDataFromIntent() {
        val userData = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("USER_DATA", UserData::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra<UserData>("USER_DATA")
        }

        if (userData != null) {
            // Inisialisasi TextView dari layout
            val tvAdminName = findViewById<TextView>(R.id.tv_admin_name)
            val tvAdminEmail = findViewById<TextView>(R.id.tv_admin_email)
            val tvAdminGender = findViewById<TextView>(R.id.tv_admin_gender)

            // Set data admin ke TextView
            tvAdminName.text = userData.nama_lengkap
            tvAdminEmail.text = userData.username
            tvAdminGender.text = userData.jenis_kelamin
        } else {
            Toast.makeText(this, "Gagal mendapatkan data admin.", Toast.LENGTH_LONG).show()
        }
    }

    private fun setupMenuListeners() {
        // ===== MENU BARANG =====
        val menuBarang = findViewById<CardView>(R.id.menuBarang)
        menuBarang.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

        // ===== MENU RUANGAN =====
        val menuRuangan = findViewById<CardView>(R.id.menuRuangan)
        menuRuangan.setOnClickListener {
            val intent = Intent(this, RoomActivity::class.java)
            startActivity(intent)
        }

        // ===== MENU DATA USER =====
        val menuUser = findViewById<CardView>(R.id.menuUser)
        menuUser.setOnClickListener {
            val intent = Intent(this, MenuDataUser::class.java)
            startActivity(intent)
        }

        // ===== MENU LAPORAN / APPROVE RUANGAN =====
        val menuLaporan = findViewById<CardView>(R.id.menuLaporan)
        menuLaporan.setOnClickListener {
            val intent = Intent(this, ApproveRuanganActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupBottomNavigation() {
        // ===== BOTTOM NAV =====
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_nav)
        bottomNav.selectedItemId = R.id.nav_home

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_scan -> {
                    Toast.makeText(this, "Scan", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.nav_profile -> {
                    Toast.makeText(this, "Profil", Toast.LENGTH_SHORT).show()
                    true
                }
                else -> false
            }
        }
    }
}
