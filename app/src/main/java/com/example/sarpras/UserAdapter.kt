package com.example.sarpras

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton

class UserAdapter(
    // Ubah userList menjadi var agar bisa diganti dari luar
    private var userList: List<UserModel>,
    private val onEditClick: (UserModel) -> Unit,
    private val onDeleteClick: (UserModel) -> Unit
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    // ViewHolder tetap sama
    class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvUserName: TextView = itemView.findViewById(R.id.tvUserName)
        val tvUserEmail: TextView = itemView.findViewById(R.id.tvUserEmail)
        val tvUserRole: TextView = itemView.findViewById(R.id.tvUserRole)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        val btnEdit: MaterialButton = itemView.findViewById(R.id.btnEdit)
        val btnDelete: MaterialButton = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user_row, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = userList[position]

        holder.tvUserName.text = user.namaLengkap
        holder.tvUserEmail.text = user.username

        holder.tvUserRole.text = user.role.replaceFirstChar { it.uppercase() }
        val roleBg = if (user.role == "admin") {
            ContextCompat.getDrawable(holder.itemView.context, R.drawable.bg_role_admin)
        } else {
            ContextCompat.getDrawable(holder.itemView.context, R.drawable.bg_role_user)
        }
        holder.tvUserRole.background = roleBg

        holder.tvStatus.text = user.status.replaceFirstChar { it.uppercase() }
        val statusBg = if (user.status == "aktif") {
            ContextCompat.getDrawable(holder.itemView.context, R.drawable.bg_status_aktif)
        } else {
            ContextCompat.getDrawable(holder.itemView.context, R.drawable.bg_status_tidak_aktif)
        }
        holder.tvStatus.background = statusBg

        holder.btnEdit.setOnClickListener { onEditClick(user) }
        holder.btnDelete.setOnClickListener { onDeleteClick(user) }
    }

    override fun getItemCount(): Int {
        return userList.size
    }

    // Buat fungsi updateData yang sederhana
    fun updateData(newList: List<UserModel>) {
        this.userList = newList
        notifyDataSetChanged() // Beri tahu RecyclerView untuk render ulang
    }
}

