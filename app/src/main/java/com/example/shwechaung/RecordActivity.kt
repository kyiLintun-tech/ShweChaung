package com.example.shwechaung

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.farmpay.BaseActivity
import com.example.shwechaung.data.LatexRecord
import com.example.shwechaung.data.dbHelper
import com.example.shwechaung.databinding.ActivityRecordBinding
import java.util.Locale

class RecordActivity : BaseActivity() {

    private lateinit var binding: ActivityRecordBinding
    private lateinit var db: dbHelper
    private lateinit var adapter: RecordAdapter
    private var fullList = ArrayList<LatexRecord>() // Keeps original copy for search

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Setup Base UI (Drawer)
        initBaseUi(
            binding.drawerLayout,
            binding.navigationView,
            binding.topBar.btnMenu,
            binding.topBar.topBarTitle
        )
        setPageTitle(getString(R.string.record))

        db = dbHelper(this)

        binding.recyclerRecords.layoutManager = LinearLayoutManager(this)

        loadRecords()

        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                filter(newText)
                return true
            }
        })
    }

    private fun loadRecords() {
        fullList = db.getAllLatexRecords()

        adapter = RecordAdapter(fullList) { selectedRecord ->
            val intent = Intent(this, InvoiceSlipActivity::class.java)
            intent.putExtra("RECORD_DATA", selectedRecord)
            startActivity(intent)
        }

        binding.recyclerRecords.adapter = adapter
    }

    private fun filter(text: String?) {
        val query = text?.lowercase(Locale.getDefault()) ?: ""

        val filteredList = ArrayList<LatexRecord>()

        if (query.isEmpty()) {
            filteredList.addAll(fullList)
        } else {
            for (item in fullList) {
                if (item.supplierName.lowercase(Locale.getDefault()).contains(query) ||
                    item.date.contains(query)) {
                    filteredList.add(item)
                }
            }
        }

        adapter.updateList(filteredList)
    }

    override fun onResume() {
        super.onResume()
        loadRecords()
    }
}