package com.daycounter.app

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class HistoryAdapter(private val items: MutableList<HistoryItem>) :
    RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDays: TextView = view.findViewById(R.id.tvHistoryDays)
        val tvGoal: TextView = view.findViewById(R.id.tvHistoryGoal)
        val tvDate: TextView = view.findViewById(R.id.tvHistoryDate)
        val tvStatus: TextView = view.findViewById(R.id.tvHistoryStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_history, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val sdf = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())

        holder.tvDays.text = "${item.days} روز"
        holder.tvDate.text = sdf.format(Date(item.timestamp))

        if (item.goalReached) {
            holder.tvStatus.text = "✅ هدف پاس شد"
            holder.tvStatus.setTextColor(Color.parseColor("#4CAF50"))
            holder.itemView.setBackgroundColor(Color.parseColor("#E8F5E9"))
            if (item.goal > 0) {
                holder.tvGoal.text = "هدف: ${item.goal} روز"
            } else {
                holder.tvGoal.text = ""
            }
        } else {
            holder.tvStatus.text = "❌ هدف پاس نشد"
            holder.tvStatus.setTextColor(Color.parseColor("#F44336"))
            holder.itemView.setBackgroundColor(Color.parseColor("#FFEBEE"))
            if (item.goal > 0) {
                holder.tvGoal.text = "هدف: ${item.goal} روز"
            } else {
                holder.tvGoal.text = "بدون هدف"
            }
        }
    }

    override fun getItemCount() = items.size

    fun updateData(newItems: List<HistoryItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}
