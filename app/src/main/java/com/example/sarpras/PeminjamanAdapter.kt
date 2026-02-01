package com.example.sarpras

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.sarpras.API.ApiRetrofit
import com.google.android.material.button.MaterialButton

class PeminjamanAdapter(
    private var peminjamanList: List<PeminjamanModel>,
    private val onReturnClick: (PeminjamanModel) -> Unit
) : RecyclerView.Adapter<PeminjamanAdapter.PeminjamanViewHolder>() {

    fun updateData(newList: List<PeminjamanModel>) {
        peminjamanList = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PeminjamanViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_peminjaman, parent, false)
        return PeminjamanViewHolder(view)
    }

    override fun onBindViewHolder(holder: PeminjamanViewHolder, position: Int) {
        holder.bind(peminjamanList[position])
    }

    override fun getItemCount(): Int = peminjamanList.size

    inner class PeminjamanViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivItemIcon: ImageView = itemView.findViewById(R.id.ivItemIcon)
        private val tvItemName: TextView = itemView.findViewById(R.id.tvItemName)
        private val tvItemType: TextView = itemView.findViewById(R.id.tvItemType)
        private val tvBorrowDate: TextView = itemView.findViewById(R.id.tvBorrowDate)
        private val tvQuantity: TextView = itemView.findViewById(R.id.tvQuantity)
        private val tvNotes: TextView = itemView.findViewById(R.id.tvNotes)
        private val btnReturn: MaterialButton = itemView.findViewById(R.id.btnReturn)

        fun bind(peminjaman: PeminjamanModel) {
            // Set item name and type
            val itemName = peminjaman.nama_barang ?: peminjaman.nama_ruangan ?: "Item Tidak Dikenal"
            tvItemName.text = itemName

            // Set type and icon
            val imageUrl: String? = ApiRetrofit.getImageUrl(peminjaman.foto_barang ?: peminjaman.foto_ruangan)

            if (imageUrl != null) {
                Glide.with(itemView.context)
                    .load(imageUrl)
                    .placeholder(if (peminjaman.id_barang != null) R.drawable.ic_item else R.drawable.ic_room)
                    .error(if (peminjaman.id_barang != null) R.drawable.ic_item else R.drawable.ic_room)
                    .into(ivItemIcon)
                // Set item type text
                tvItemType.text = if (peminjaman.id_barang != null) "Barang" else "Ruangan"
            } else {
                // Set default icon based on item type
                if (peminjaman.id_barang != null) {
                    tvItemType.text = "Barang"
                    ivItemIcon.setImageResource(R.drawable.ic_item)
                } else {
                    tvItemType.text = "Ruangan"
                    ivItemIcon.setImageResource(R.drawable.ic_room)
                }
            }

            // Set borrow date
            tvBorrowDate.text = peminjaman.tanggal_pinjam

            // Set quantity
            tvQuantity.text = peminjaman.jumlah.toString()

            // Set notes if available
            if (!peminjaman.catatan.isNullOrEmpty()) {
                tvNotes.text = "Catatan: ${peminjaman.catatan}"
                tvNotes.visibility = View.VISIBLE
            } else {
                tvNotes.visibility = View.GONE
            }

            // Set return button click listener
            btnReturn.setOnClickListener {
                onReturnClick(peminjaman)
            }
        }
    }
}