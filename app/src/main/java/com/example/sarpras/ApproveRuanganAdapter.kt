package com.example.sarpras

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class ApproveRuanganAdapter(
    private var list: List<PeminjamanModel>,
    private val onApprove: (PeminjamanModel) -> Unit,
    private val onReject: (PeminjamanModel) -> Unit
) : RecyclerView.Adapter<ApproveRuanganAdapter.ViewHolder>() {

    fun updateData(newList: List<PeminjamanModel>) {
        list = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_approve_ruangan, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(list[position])
    }

    override fun getItemCount(): Int = list.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvNamaRuangan: TextView = itemView.findViewById(R.id.tvNamaRuangan)
        private val tvNamaPeminjam: TextView = itemView.findViewById(R.id.tvNamaPeminjam)
        private val tvTanggal: TextView = itemView.findViewById(R.id.tvTanggal)
        private val tvDeskripsi: TextView = itemView.findViewById(R.id.tvDeskripsi)
        private val btnApprove: MaterialButton = itemView.findViewById(R.id.btnApprove)
        private val btnReject: MaterialButton = itemView.findViewById(R.id.btnReject)

        fun bind(item: PeminjamanModel) {
            tvNamaRuangan.text = item.nama_ruangan ?: "Ruangan"
            tvNamaPeminjam.text = "Pemohon: ${item.nama_peminjam ?: "-"}"
            tvTanggal.text = "Tanggal: ${item.tanggal_pinjam}"
            tvDeskripsi.text = "Deskripsi: ${item.catatan ?: "-"}"

            btnApprove.setOnClickListener { onApprove(item) }
            btnReject.setOnClickListener { onReject(item) }
        }
    }
}

