package com.example.shwechaung

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import com.example.farmpay.BaseActivity
import com.example.shwechaung.data.LatexRecord
import com.example.shwechaung.data.dbHelper
import com.example.shwechaung.databinding.ActivityInvoiceBinding
import java.util.Calendar

class InvoiceActivity : BaseActivity() {

    private lateinit var binding: ActivityInvoiceBinding
    private lateinit var db: dbHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInvoiceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = dbHelper(this)

        initBaseUi(
            binding.drawerLayout,
            binding.navigationView,
            binding.topBar.btnMenu,
            binding.topBar.topBarTitle
        )
        setPageTitle(getString(R.string.generateInvoice))

        loadCurrentPrice()

        setCurrentDate()

        binding.etInvoiceDate.setOnClickListener { showDatePicker() }

        binding.btnClear.setOnClickListener { clearForm() }

        binding.btnCalculate.setOnClickListener {
            calculateAndProceed()
        }
    }

    private fun setCurrentDate() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        binding.etInvoiceDate.setText("$year-$month-$day")
    }

    private fun loadCurrentPrice() {
        val prefs = getSharedPreferences("LatexAppPrefs", MODE_PRIVATE)
        val savedPrice = prefs.getFloat("TODAY_PRICE", 0.0f)
        binding.etPrice.setText(savedPrice.toString())
    }

    private fun calculateAndProceed() {
        val dateStr = binding.etInvoiceDate.text.toString()
        val supplierStr = binding.etCustomerName.text.toString().trim()
        val weightStr = binding.etTotalLatexWeight.text.toString()
        val drcStr = binding.etDRC.text.toString()
        val priceStr = binding.etPrice.text.toString()

        var isValid = true

        if (supplierStr.isEmpty()) {
            binding.etCustomerName.error = "Supplier Name is required"
            isValid = false
        }

        if (weightStr.isEmpty()) {
            binding.etTotalLatexWeight.error = "Total Latex Weight is required"
            isValid = false
        }

        if (drcStr.isEmpty()) {
            binding.etDRC.error = "DRC % is required"
            isValid = false
        }

        if (dateStr.isEmpty()) {
            binding.etInvoiceDate.error = "Date required"
            isValid = false
        }

        if (!isValid) return

        if (priceStr.isEmpty() || priceStr.toDouble() == 0.0) {
            Toast.makeText(this, getString(R.string.plsEnterPrice), Toast.LENGTH_LONG).show()
            return
        }

        val weight = weightStr.toDouble()
        val drcPercentage = drcStr.toDouble()
        val price = priceStr.toDouble()


        val rawDryWeight = weight * drcPercentage
        val totalDryWeight = kotlin.math.floor(rawDryWeight * 100) / 100
        val totalPay = totalDryWeight * price

        val success = db.insertRecord(
            supplierStr,
            dateStr,
            weight,
            drcPercentage,
            totalDryWeight,
            price,
            totalPay
        )

        if (success) {
            val record = LatexRecord(
                supplierName = supplierStr,
                date = dateStr,
                totalLatexWeight = weight,
                drcPercentage = drcPercentage,
                totalDryLatexWeight = totalDryWeight,
                todayPrice = price,
                totalPay = totalPay
            )

            val intent = Intent(this, InvoiceSlipActivity::class.java)
            intent.putExtra("RECORD_DATA", record)
            startActivity(intent)
            finish()
        } else {
            Toast.makeText(this, "Database Error: Failed to save record", Toast.LENGTH_SHORT).show()
        }
    }

    private fun clearForm() {
        binding.etCustomerName.text?.clear()
        binding.etTotalLatexWeight.text?.clear()
        binding.etDRC.text?.clear()
        setCurrentDate()
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val datePickerDialog = DatePickerDialog(this, { _, year, month, day ->
            binding.etInvoiceDate.setText("$year-${month + 1}-$day")
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
        datePickerDialog.show()
    }
}