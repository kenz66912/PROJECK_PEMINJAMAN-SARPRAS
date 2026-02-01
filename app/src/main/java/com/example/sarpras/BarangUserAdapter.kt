package com.example.sarpras

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class BarangUserAdapter(private var list: MutableList<ModelBarang>) :
    RecyclerView.Adapter<BarangUserAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val img: ImageView = itemView.findViewById(R.id.imgBarang)
        val nama: TextView = itemView.findViewById(R.id.txtNama)
        val stok: TextView = itemView.findViewById(R.id.txtStok)
        val kondisi: TextView = itemView.findViewById(R.id.txtKondisi)
        val btnAdd: ImageView = itemView.findViewById(R.id.btnAdd)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_barang_user, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val barang = list[position]

        holder.nama.text = barang.nama_barang
        holder.stok.text = "Stok: ${barang.stok}"
        holder.kondisi.text = "Kondisi: ${barang.kondisi}"

        holder.btnAdd.setOnClickListener {
            val intent = Intent(holder.itemView.context, FormPinjamActivity::class.java)
            intent.putExtra("id_barang", barang.id_barang)
            intent.putExtra("nama_barang", barang.nama_barang)
            holder.itemView.context.startActivity(intent)
        }


        val fotoUrl = barang.foto

        if (fotoUrl.isNullOrEmpty()) {
            holder.img.setImageResource(R.drawable.ic_barang)
        } else {
            Glide.with(holder.itemView.context)
                .load("http://192.168.1.5/sarpras_api/uploads/$fotoUrl")
                .placeholder(R.drawable.ic_barang)
                .error(R.drawable.ic_barang)
                .into(holder.img)
        }
    }

    fun updateData(newList: List<ModelBarang>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }
}
