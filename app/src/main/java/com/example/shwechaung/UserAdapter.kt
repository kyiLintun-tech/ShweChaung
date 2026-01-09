package com.example.shwechaung

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.shwechaung.data.User

class UserAdapter(
    private var userList: ArrayList<User>,
    private val onEdit: (User) -> Unit,
    private val onDelete: (User) -> Unit
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    class UserViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvUsername)
        val tvRole: TextView = itemView.findViewById(R.id.tvRole)
        val tvPass: TextView = itemView.findViewById(R.id.tvPassword)
        val btnEdit: Button = itemView.findViewById(R.id.btnEdit)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.user_item_list, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = userList[position]

        holder.tvName.text = user.username
        holder.tvRole.text = user.role
        holder.tvPass.text = user.password

        holder.btnEdit.setOnClickListener {
            onEdit(user)
        }

        holder.btnDelete.setOnClickListener {
            onDelete(user)
        }
    }

    override fun getItemCount(): Int = userList.size

    fun updateList(newList: ArrayList<User>) {
        userList = newList
        notifyDataSetChanged()
    }
}