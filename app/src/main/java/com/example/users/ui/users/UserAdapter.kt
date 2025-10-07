package com.example.users.ui.users

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.users.R

class UserAdapter(
    private val onEdit: (UserItem) -> Unit,
    private val onDelete: (UserItem) -> Unit
) : ListAdapter<UserItem, UserAdapter.UserVH>(Diff) {

    object Diff : DiffUtil.ItemCallback<UserItem>() {
        override fun areItemsTheSame(oldItem: UserItem, newItem: UserItem): Boolean =
            oldItem.user_id == newItem.user_id

        override fun areContentsTheSame(oldItem: UserItem, newItem: UserItem): Boolean =
            oldItem == newItem
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserVH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_user, parent, false)
        return UserVH(v)
    }

    override fun onBindViewHolder(holder: UserVH, position: Int) {
        val item = getItem(position)
        holder.bind(item, onEdit, onDelete)
    }

    class UserVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tvName)
        private val tvEmail: TextView = itemView.findViewById(R.id.tvEmail)
        private val btnEdit: ImageButton = itemView.findViewById(R.id.btnEdit)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)

        fun bind(item: UserItem, onEdit: (UserItem) -> Unit, onDelete: (UserItem) -> Unit) {
            tvName.text = item.name
            tvEmail.text = item.email
            btnEdit.setOnClickListener { onEdit(item) }
            btnDelete.setOnClickListener { onDelete(item) }
        }
    }
}



