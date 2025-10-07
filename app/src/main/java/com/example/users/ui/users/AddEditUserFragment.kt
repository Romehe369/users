package com.example.users.ui.users

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.users.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class AddEditUserFragment : Fragment() {

    private lateinit var etName: TextInputEditText
    private lateinit var etDni: TextInputEditText
    private lateinit var etPhone: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etState: TextInputEditText
    private lateinit var btnSave: MaterialButton

    private var editingUserId: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        val v = inflater.inflate(R.layout.fragment_add_edit_user, container, false)
        etName = v.findViewById(R.id.etName)
        etDni = v.findViewById(R.id.etDni)
        etPhone = v.findViewById(R.id.etPhone)
        etEmail = v.findViewById(R.id.etEmail)
        etState = v.findViewById(R.id.etState)
        btnSave = v.findViewById(R.id.btnSave)

        val args = arguments
        editingUserId = args?.getString("user_id").takeUnless { it.isNullOrEmpty() }
        if (editingUserId != null) {
            etName.setText(args?.getString("name") ?: "")
            etDni.setText(args?.getString("dni") ?: "")
            etPhone.setText(args?.getString("phone") ?: "")
            etEmail.setText(args?.getString("email") ?: "")
            etState.setText(args?.getString("state") ?: "")
            btnSave.text = getString(R.string.save)
        }

        btnSave.setOnClickListener { onSave() }
        return v
    }

    private fun onSave() {
        val name = etName.text?.toString()?.trim().orEmpty()
        val dni = etDni.text?.toString()?.trim().orEmpty()
        val phone = etPhone.text?.toString()?.trim().orEmpty()
        val email = etEmail.text?.toString()?.trim().orEmpty()
        val state = etState.text?.toString()?.trim().orEmpty()
        if (name.isEmpty() || dni.isEmpty()) {
            Toast.makeText(requireContext(), "Complete los campos requeridos", Toast.LENGTH_SHORT).show()
            return
        }
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val user = UserItem(editingUserId ?: "", name, dni, phone, email, state)
                val ok = if (editingUserId == null) UserApi.createUser(user) else UserApi.editUser(user)
                if (ok) {
                    requireActivity().onBackPressedDispatcher.onBackPressed()
                } else {
                    Toast.makeText(requireContext(), "Operación fallida", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error de conexión", Toast.LENGTH_SHORT).show()
            }
        }
    }
}



