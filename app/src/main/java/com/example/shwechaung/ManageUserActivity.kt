package com.example.shwechaung

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.farmpay.BaseActivity
import com.example.shwechaung.data.dbHelper
import com.example.shwechaung.databinding.ActivityManageUserBinding

class ManageUserActivity : BaseActivity() {

    // 1. Correct Binding Class
    private lateinit var binding: ActivityManageUserBinding
    private lateinit var db: dbHelper
    private lateinit var userAdapter: UserAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityManageUserBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = dbHelper(this)

        initBaseUi(
            binding.drawerLayout,
            binding.navigationView,
            binding.topBar.btnMenu,
            binding.topBar.topBarTitle
        )
        setPageTitle(getString(R.string.userList))

        setupRecyclerView()

        binding.fabAddUser.setOnClickListener {
            val intent = Intent(this, AddUserDialogActivity::class.java)
            startActivity(intent)
        }
    }

    private fun setupRecyclerView() {
        binding.rvUserList.layoutManager = LinearLayoutManager(this)

        userAdapter = UserAdapter(
            ArrayList(),
            onEdit = { user ->
                val intent = Intent(this, AddUserDialogActivity::class.java)
                intent.putExtra("USER_DATA", user)
                startActivity(intent)
            },
            onDelete = { user ->
                showDeleteDialog(user)
            }
        )
        binding.rvUserList.adapter = userAdapter
    }

    override fun onResume() {
        super.onResume()
        loadUsers()
    }

    private fun loadUsers() {
        val users = db.getAllUsers()
        userAdapter.updateList(users)
    }

    private fun showDeleteDialog(user: com.example.shwechaung.data.User) {
        AlertDialog.Builder(this)
            .setTitle("Delete User")
            .setMessage("Are you sure you want to delete ${user.username}?")
            .setPositiveButton("Delete") { _, _ ->
                val success = db.deleteUser(user.id)
                if (success) {
                    loadUsers()
                    Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}