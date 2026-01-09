package com.example.shwechaung

import android.content.Context
import android.graphics.Color // Needed for chart colors
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.farmpay.BaseActivity
import com.example.shwechaung.data.dbHelper
import com.example.shwechaung.databinding.ActivityMainBinding

// --- IMPORT CHART LIBRARIES ---
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter

class MainActivity : BaseActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: dbHelper
    private var currentDailyPrice: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initBaseUi(
            binding.drawerLayout,
            binding.navigationView,
            binding.topBar.btnMenu,
            binding.topBar.topBarTitle
        )
        setPageTitle(getString(R.string.dashboard))

        db = dbHelper(this)

        binding.recyclerHistory.layoutManager = LinearLayoutManager(this)

        binding.cardTodayPrice.setOnClickListener {
            checkPermissionAndShowDialog()
        }
    }

    override fun onResume() {
        super.onResume()
        refreshDashboard()
    }

    private fun refreshDashboard() {
        val prefs = getSharedPreferences("LatexAppPrefs", Context.MODE_PRIVATE)
        currentDailyPrice = prefs.getFloat("TODAY_PRICE", 0.0f).toDouble()

        binding.tvTodayPrice.text = getString(R.string.tdyPrice)+"\n %.2f".format(currentDailyPrice) + " " + getString(R.string.kyat)

        val totals = db.getDashboardTotals()
        binding.tvTotalWeight.text = getString(R.string.ttlLatexWeight)+"\n${String.format("%.2f", totals.first)}" + getString(R.string.lbs)
        binding.tvTotalDryWeight.text = getString(R.string.ttlDryLatexWeight)+"\n${String.format("%.2f", totals.second)}"  + getString(R.string.lbs)
        binding.tvTotalPayout.text =  getString(R.string.ttlBuy)+"\n ${String.format("%.2f", totals.third)}" + " " + getString(R.string.kyat)

        val historyList = db.getRecentRecords()
        val adapter = HistoryAdapter(historyList)
        binding.recyclerHistory.adapter = adapter

        setupBarChart()
        setupLineChart()
    }

    private fun setupBarChart() {
        val dataMap = db.getDailyChartData()
        val entries = ArrayList<BarEntry>()
        val labels = ArrayList<String>()

        var index = 0f
        for ((date, weight) in dataMap) {
            entries.add(BarEntry(index, weight))
            labels.add(date)
            index++
        }

        val dataSet = BarDataSet(entries, getString(R.string.dailyWeight))
        dataSet.color = Color.parseColor("#009688")
        dataSet.valueTextSize = 10f

        val barData = BarData(dataSet)
        binding.chartDaily.data = barData

        binding.chartDaily.description.isEnabled = false
        binding.chartDaily.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        binding.chartDaily.xAxis.position = XAxis.XAxisPosition.BOTTOM
        binding.chartDaily.xAxis.setDrawGridLines(false)
        binding.chartDaily.axisRight.isEnabled = false
        binding.chartDaily.animateY(1000)
        binding.chartDaily.invalidate()
    }
    private fun setupLineChart() {
        val dataMap = db.getMonthlyChartData()
        val entries = ArrayList<Entry>()
        val labels = ArrayList<String>()

        var index = 0f
        for ((month, weight) in dataMap) {
            entries.add(Entry(index, weight))
            labels.add(month)
            index++
        }

        val dataSet = LineDataSet(entries, getString(R.string.monthlyTrend))

        dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER
        dataSet.cubicIntensity = 0.2f
        dataSet.setDrawFilled(true)
        dataSet.fillColor = Color.parseColor("#2196F3")
        dataSet.fillAlpha = 50
        dataSet.color = Color.parseColor("#2196F3")
        dataSet.lineWidth = 2f
        dataSet.setDrawCircles(true)
        dataSet.setCircleColor(Color.parseColor("#2196F3"))
        dataSet.circleRadius = 4f
        dataSet.setDrawValues(false)

        val lineData = LineData(dataSet)
        binding.chartMonthly.data = lineData

        binding.chartMonthly.description.isEnabled = false
        binding.chartMonthly.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        binding.chartMonthly.xAxis.position = XAxis.XAxisPosition.BOTTOM
        binding.chartMonthly.xAxis.setDrawGridLines(false)
        binding.chartMonthly.axisRight.isEnabled = false
        binding.chartMonthly.animateX(1500)
        binding.chartMonthly.invalidate()
    }

    private fun checkPermissionAndShowDialog() {
        val prefs = getSharedPreferences("LatexAppPrefs", Context.MODE_PRIVATE)
        val role = prefs.getString("USER_ROLE", "Staff")
        if (role.equals("Admin", ignoreCase = true)) {
            showPriceUpdateDialog()
        } else {
            Toast.makeText(this, "Permission Denied: Only Admins can set the price.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveDailyPrice(newPrice: Double) {
        val prefs = getSharedPreferences("LatexAppPrefs", Context.MODE_PRIVATE)
        prefs.edit().putFloat("TODAY_PRICE", newPrice.toFloat()).apply()
        refreshDashboard()
    }

    private fun showPriceUpdateDialog() {
        val inputEdit = EditText(this)
        inputEdit.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        inputEdit.hint = getString(R.string.enterPrice)
        inputEdit.setText(currentDailyPrice.toString())

        val container = android.widget.FrameLayout(this)
        val params = android.widget.FrameLayout.LayoutParams(
            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )
        params.leftMargin = 50
        params.rightMargin = 50
        inputEdit.layoutParams = params
        container.addView(inputEdit)

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.setPrice))
            .setMessage(getString(R.string.enterNewPrice))
            .setView(container)
            .setPositiveButton(getString(R.string.update)) { _, _ ->
                val text = inputEdit.text.toString()
                if (text.isNotEmpty()) {
                    val newPrice = text.toDoubleOrNull() ?: 0.0
                    saveDailyPrice(newPrice)
                    Toast.makeText(this, "Price Updated!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }
}