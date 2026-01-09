package com.example.shwechaung

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import com.example.farmpay.BaseActivity
import com.example.shwechaung.data.User
import com.example.shwechaung.data.dbHelper
import com.example.shwechaung.databinding.ActivityAddUserDialogBinding

class AddUserDialogActivity : BaseActivity() {

    private lateinit var binding: ActivityAddUserDialogBinding
    private lateinit var db: dbHelper
    private var userToEdit: User? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddUserDialogBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = dbHelper(this)

        initBaseUi(
            binding.drawerLayout,
            binding.navigationView,
            binding.topBar.btnMenu,
            binding.topBar.topBarTitle
        )

        setupSpinner()

        @Suppress("DEPRECATION")
        userToEdit = intent.getParcelableExtra("USER_DATA")

        if (userToEdit != null) {
            setPageTitle(getString(R.string.editUser))
            binding.btnSave.text = getString(R.string.update)
            populateFields(userToEdit!!)
        } else {
            setPageTitle(getString(R.string.addNewUser))
            binding.btnSave.text = getString(R.string.save)
        }

        setupClickListeners()
    }

    private fun populateFields(user: User) {
        binding.etDialogUsername.setText(user.username)
        binding.etDialogPassword.setText(user.password)

        val adapter = binding.spDialogRole.adapter as ArrayAdapter<String>
        val position = adapter.getPosition(user.role)
        if (position >= 0) {
            binding.spDialogRole.setSelection(position)
        }
    }

    private fun setupSpinner() {
        val roles = arrayOf("Admin", "Staff", "Manager")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, roles)
        binding.spDialogRole.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.btnCancel.setOnClickListener { finish() }

        binding.btnSave.setOnClickListener {
            saveOrUpdateUser()
        }
    }

    private fun saveOrUpdateUser() {
        val name = binding.etDialogUsername.text.toString().trim()
        val pass = binding.etDialogPassword.text.toString().trim()
        val role = binding.spDialogRole.selectedItem.toString()

        if (name.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (userToEdit == null) {
            val newUser = User(username = name, password = pass, role = role)
            val success = db.addUser(newUser)
            if (success) {
                Toast.makeText(this, "User Created!", Toast.LENGTH_SHORT).show()
                finish()
            }
        } else {
            val updatedUser = User(id = userToEdit!!.id, username = name, password = pass, role = role)
            val success = db.updateUser(updatedUser)
            if (success) {
                Toast.makeText(this, "User Updated!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}