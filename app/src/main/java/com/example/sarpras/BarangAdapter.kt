package com.example.sarpras

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

// Konstruktor utama yang lebih sederhana dan standar
class BarangAdapter(
    private var listBarang: List<ModelBarang>,
    private val onUpdateClickListener: (ModelBarang) -> Unit,
    private val onDeleteClickListener: (ModelBarang) -> Unit
) : RecyclerView.Adapter<BarangAdapter.ViewHolder>() {

    // Menyimpan daftar asli untuk fungsionalitas filter
    private var listAll: List<ModelBarang> = listBarang

    // Menghubungkan view dari layout item_barang.xml
    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgBarang: ImageView = itemView.findViewById(R.id.imgBarang)
        val tvNamaBarang: TextView = itemView.findViewById(R.id.tvNamaBarang)
        val tvJumlah: TextView = itemView.findViewById(R.id.tvJumlah)
        val btnUpdate: TextView = itemView.findViewById(R.id.btnUpdate_barang)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete_barang)
    }

    // Membuat ViewHolder baru
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_barang, parent, false)
        return ViewHolder(view)
    }

    // Mengikat data dari listBarang ke view di setiap item
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = listBarang[position]
        holder.tvNamaBarang.text = item.nama_barang
        holder.tvJumlah.text = "${item.stok} Unit"

        // Menggunakan Glide untuk memuat gambar dari URL
        val imageUrl = "http://192.168.1.5/sarpras_api/uploads/${item.foto}" // GANTI IP JIKA PERLU
        Glide.with(holder.itemView.context)
            .load(imageUrl)
            .placeholder(R.drawable.ic_barang) // Gambar default saat loading
            .error(R.drawable.ic_barang)       // Gambar default jika gagal load
            .into(holder.imgBarang)

        // Memberikan aksi klik pada kedua tombol
        holder.btnUpdate.setOnClickListener {
            onUpdateClickListener(item)
        }

        holder.btnDelete.setOnClickListener {
            onDeleteClickListener(item)
        }
    }

    // Mengembalikan jumlah total item dalam list
    override fun getItemCount(): Int = listBarang.size

    // Fungsi untuk memperbarui data di adapter
    fun updateData(newList: List<ModelBarang>) {
        listBarang = newList
        listAll = newList
        notifyDataSetChanged()
    }

    // Fungsi untuk memfilter data berdasarkan keyword pencarian
    fun filter(keyword: String) {
        listBarang = if (keyword.isEmpty()) {
            listAll
        } else {
            listAll.filter {
                it.nama_barang.contains(keyword, ignoreCase = true)
            }
        }
        notifyDataSetChanged()
    }
}
