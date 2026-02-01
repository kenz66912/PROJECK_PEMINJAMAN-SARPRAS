// File: RoomAdapter.kt
package com.example.sarpras

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class RoomAdapter(
    private var listRuangan: List<ModelRuangan>,
    private val onUpdateClickListener: (ModelRuangan) -> Unit,
    private val onDeleteClickListener: (ModelRuangan) -> Unit
) : RecyclerView.Adapter<RoomAdapter.ViewHolder>() {

    private var listAll: List<ModelRuangan> = listRuangan

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgRuangan: ImageView = itemView.findViewById(R.id.imgRuangan)
        val tvNamaRuangan: TextView = itemView.findViewById(R.id.tvNamaRuangan)
        val tvLokasi: TextView = itemView.findViewById(R.id.tvLokasi)
        val tvKapasitas: TextView = itemView.findViewById(R.id.tvKapasitas)
        val tvFasilitas: TextView = itemView.findViewById(R.id.tvFasilitas)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        val btnUpdate: TextView = itemView.findViewById(R.id.btnUpdate_ruangan)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete_ruangan)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ruangan, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = listRuangan[position]

        // Load room image using Glide
        val imageUrl = "http://192.168.1.5/sarpras_api/uploads/${item.foto}"
        Glide.with(holder.itemView.context)
            .load(imageUrl)
            .placeholder(R.drawable.ic_room)
            .error(R.drawable.ic_room)
            .into(holder.imgRuangan)

        holder.tvNamaRuangan.text = item.namaRuangan ?: "Nama Ruangan"
        holder.tvLokasi.text = item.lokasi ?: "Lokasi tidak tersedia"
        holder.tvKapasitas.text = "${item.kapasitas ?: 0} Orang"
        holder.tvFasilitas.text = item.fasilitas ?: "Fasilitas tidak tersedia"
        
        // Format status untuk display (capitalize first letter)
        val statusDisplay = item.status?.replaceFirstChar { it.uppercaseChar() } ?: "Tersedia"
        holder.tvStatus.text = statusDisplay

        // PERBAIKAN: Set warna status secara dinamis sesuai enum: 'tersedia', 'dipakai', 'perbaikan'
        val statusLower = item.status?.lowercase() ?: "tersedia"
        val isAvailable = statusLower == "tersedia"
        val isMaintenance = statusLower == "perbaikan"
        val statusColor = when {
            isAvailable -> Color.parseColor("#4CAF50") // Green untuk tersedia
            isMaintenance -> Color.parseColor("#FF9800") // Orange untuk perbaikan
            else -> Color.parseColor("#F44336") // Red untuk dipakai
        }
        val statusBg = when {
            isAvailable -> R.drawable.bg_status_available
            isMaintenance -> R.drawable.bg_status_unavailable // Bisa buat drawable khusus untuk perbaikan
            else -> R.drawable.bg_status_unavailable
        }
        holder.tvStatus.setTextColor(statusColor)
        holder.tvStatus.setBackgroundResource(statusBg)

        holder.btnUpdate.setOnClickListener { onUpdateClickListener(item) }
        holder.btnDelete.setOnClickListener { onDeleteClickListener(item) }
    }

    override fun getItemCount(): Int = listRuangan.size

    fun updateData(newList: List<ModelRuangan>) {
        listAll = newList
        filter("") // Panggil filter untuk mengaplikasikan data baru
    }

    fun filter(keyword: String) {
        listRuangan = if (keyword.isBlank()) {
            listAll
        } else {
            listAll.filter {
                (it.namaRuangan ?: "").contains(keyword, ignoreCase = true) ||
                        (it.lokasi ?: "").contains(keyword, ignoreCase = true) ||
                        (it.deskripsi ?: "").contains(keyword, ignoreCase = true)
            }
        }
        notifyDataSetChanged()
    }
}
