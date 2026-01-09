package com.example.shwechaung

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.shwechaung.data.LatexRecord
import io.github.jan.supabase.postgrest.getSerialName

class HistoryAdapter(private val recordList: ArrayList<LatexRecord>) : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val tvSupplier: TextView = view.findViewById(R.id.tvSupplier)
        val tvWeight: TextView = view.findViewById(R.id.tvWeight)
        val tvAmount: TextView = view.findViewById(R.id.tvAmount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_history, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val rec = recordList[position]
        val context = holder.itemView.context
        holder.tvDate.text = rec.date
        holder.tvSupplier.text = rec.supplierName
        holder.tvWeight.text = "${String.format("%.1f", rec.totalLatexWeight)} ${context.getString(R.string.lbs)}"
        holder.tvAmount.text = "${String.format("%.0f", rec.totalPay)} ${context.getString(R.string.kyat)}"
    }

    override fun getItemCount() = recordList.size
}