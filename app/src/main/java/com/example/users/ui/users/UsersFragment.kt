package com.example.users.ui.users

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.example.users.R
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class UsersFragment : Fragment() {

    private lateinit var recycler: RecyclerView
    private lateinit var fab: FloatingActionButton
    private val adapter = UserAdapter(
        onEdit = { user ->
            val args = Bundle().apply {
                putString("user_id", user.user_id)
                putString("name", user.name)
                putString("dni", user.dni)
                putString("phone", user.phone)
                putString("email", user.email)
                putString("state", user.state)
            }
            findNavController().navigate(R.id.nav_add_edit_user, args)
        },
        onDelete = { user -> deleteUser(user.user_id) }
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        val v = inflater.inflate(R.layout.fragment_users, container, false)
        recycler = v.findViewById(R.id.recyclerUsers)
        recycler.adapter = adapter
        fab = v.findViewById(R.id.fabAddUser)
        fab.setOnClickListener {
            findNavController().navigate(R.id.nav_add_edit_user)
        }
        return v
    }

    override fun onResume() {
        super.onResume()
        loadUsers()
    }

    private fun loadUsers() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val users = UserApi.fetchUsers()
                adapter.submitList(users)
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error de conexión", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun deleteUser(userId: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                Toast.makeText(requireContext(), "Eliminando user_id: $userId", Toast.LENGTH_SHORT).show()
                val ok = UserApi.deleteUser(userId)
                if (ok) {
                    loadUsers()
                } else {
                    Toast.makeText(requireContext(), "No se pudo eliminar", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error de conexión", Toast.LENGTH_SHORT).show()
            }
        }
    }
}



