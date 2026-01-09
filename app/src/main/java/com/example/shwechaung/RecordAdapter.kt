package com.example.shwechaung

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.shwechaung.data.LatexRecord

class RecordAdapter(
    private var recordList: ArrayList<LatexRecord>,
    private val onItemClick: (LatexRecord) -> Unit
) : RecyclerView.Adapter<RecordAdapter.RecordViewHolder>() {

    class RecordViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val tvSupplier: TextView = view.findViewById(R.id.tvSupplier)
        val tvWeight: TextView = view.findViewById(R.id.tvWeight)
        val tvAmount: TextView = view.findViewById(R.id.tvAmount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecordViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_history, parent, false)
        return RecordViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecordViewHolder, position: Int) {
        val rec = recordList[position]
        val context = holder.itemView.context

        holder.tvDate.text = rec.date
        holder.tvSupplier.text = rec.supplierName
        holder.tvWeight.text = String.format("%.2f lbs", rec.totalLatexWeight)
        holder.tvAmount.text = String.format("$ %.0f", rec.totalPay)

        holder.itemView.setOnClickListener {
            onItemClick(rec)
        }
    }

    override fun getItemCount() = recordList.size

    fun updateList(newList: ArrayList<LatexRecord>) {
        recordList = newList
        notifyDataSetChanged()
    }
}