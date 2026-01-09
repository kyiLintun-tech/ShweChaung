package com.example.shwechaung

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.shwechaung.data.LatexRecord
import com.example.shwechaung.databinding.ActivityInvoiceSlipBinding

class InvoiceSlipActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInvoiceSlipBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInvoiceSlipBinding.inflate(layoutInflater)
        setContentView(binding.root)

        @Suppress("DEPRECATION")
        val record = intent.getParcelableExtra<LatexRecord>("RECORD_DATA")

        if (record != null) {
            setupUI(record)
        } else {
            Toast.makeText(this, "Error: No data found", Toast.LENGTH_SHORT).show()
            finish()
        }

        binding.btnSaveSlip.setOnClickListener {
            Toast.makeText(this, "Slip Saved Successfully", Toast.LENGTH_SHORT).show()
            finish()
        }

        binding.btnPrint.setOnClickListener {
            Toast.makeText(this, "Sending to Printer...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupUI(rec: LatexRecord) {
        binding.tvSlipDate.text = rec.date
        binding.tvSlipSupplier.text = rec.supplierName

        binding.tvSlipTtlLatexWeight.text = "${rec.totalLatexWeight}"+getString(R.string.lbs)
        binding.tvSlipDRC.text = "${rec.drcPercentage}"+getString(R.string.percent)
        binding.tvSlipTtlDryWeight.text = String.format("%.2f", rec.totalDryLatexWeight)+getString(R.string.lbs)
        binding.tvSlipTdyPrice.text = String.format("%.2f", rec.todayPrice)+getString(R.string.kyat)

        binding.tvSlipTotal.text = String.format("%.2f", rec.totalPay)+getString(R.string.kyat)

    }
}