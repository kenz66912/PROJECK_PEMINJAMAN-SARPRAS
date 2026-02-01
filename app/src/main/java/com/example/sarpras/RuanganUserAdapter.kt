// File: RuanganUserAdapter.kt
package com.example.sarpras

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class RuanganUserAdapter(
    private var listRuangan: List<ModelRuangan>,
    private val onPinjamClickListener: (ModelRuangan) -> Unit
) : RecyclerView.Adapter<RuanganUserAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // --- PERBAIKAN: Menyesuaikan ID dengan item_ruangan_user.xml ---
        val imgRuangan: ImageView = itemView.findViewById(R.id.imgRuangan1)
        val tvNamaRuangan: TextView = itemView.findViewById(R.id.tvNamaRuangan1)
        val tvLokasi: TextView = itemView.findViewById(R.id.tvLokasi1)
        val tvKapasitas: TextView = itemView.findViewById(R.id.tvKapasitas1)
        val tvFasilitas: TextView = itemView.findViewById(R.id.tvFasilitas1)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus1)
        val btnAdd: ImageView = itemView.findViewById(R.id.btnAdd1) // Tombol pinjam
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ruangan_user, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = listRuangan[position]

        val imageUrl = "http://192.168.1.5/sarpras_api/uploads/${item.foto}"
        Glide.with(holder.itemView.context)
            .load(imageUrl)
            .placeholder(R.drawable.ic_room)
            .error(R.drawable.ic_room)
            .into(holder.imgRuangan)

        // Bind data ke TextViews
        holder.tvNamaRuangan.text = item.namaRuangan
        holder.tvLokasi.text = item.lokasi
        holder.tvKapasitas.text = "${item.kapasitas ?: 0} Orang"
        holder.tvFasilitas.text = item.fasilitas ?: "-"

        // Atur status (teks, warna, background)
        val statusText = item.status?.replaceFirstChar { it.uppercaseChar() } ?: "Tersedia"
        holder.tvStatus.text = statusText

        val statusColor: Int
        val statusBgRes: Int

        when (item.status?.lowercase()) {
            "tersedia" -> {
                statusColor = Color.parseColor("#4CAF50") // Hijau
                statusBgRes = R.drawable.bg_status_available
            }
            "perbaikan" -> {
                statusColor = Color.parseColor("#FF9800") // Oranye
                statusBgRes = R.drawable.bg_status_unavailable // Ganti jika ada drawable khusus
            }
            else -> { // "dipakai"
                statusColor = Color.parseColor("#F44336") // Merah
                statusBgRes = R.drawable.bg_status_unavailable
            }
        }
        holder.tvStatus.setTextColor(statusColor)
        holder.tvStatus.setBackgroundResource(statusBgRes)

        // Handle klik pada tombol pinjam (ImageView)
        holder.btnAdd.setOnClickListener { onPinjamClickListener(item) }

        // Nonaktifkan tombol jika ruangan tidak tersedia
        val isAvailable = item.status?.lowercase() == "tersedia"
        holder.btnAdd.isEnabled = isAvailable
        holder.btnAdd.imageAlpha = if (isAvailable) 255 else 100 // Redupkan jika nonaktif
    }

    override fun getItemCount(): Int = listRuangan.size

    fun updateData(newList: List<ModelRuangan>) {
        listRuangan = newList
        notifyDataSetChanged()
    }
}
