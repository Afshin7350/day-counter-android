package com.daycounter.app

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class HistoryAdapter(private val items: MutableList<HistoryItem>) :
    RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivStatus: ImageView = view.findViewById(R.id.ivHistoryStatus)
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
        val ctx = holder.itemView.context
        val sdf = SimpleDateFormat("yyyy/MM/dd", Locale.US)

        holder.tvDays.text = "${item.days} روز"
        holder.tvDate.text = sdf.format(Date(item.timestamp))
        holder.tvGoal.text = if (item.goal > 0) "هدف ${item.goal} روز" else "بدون هدف"

        val ok = item.goalReached
        val color = ContextCompat.getColor(ctx, if (ok) R.color.success else R.color.fail)
        holder.itemView.setBackgroundResource(if (ok) R.drawable.bg_history_ok else R.drawable.bg_history_fail)
        holder.ivStatus.setImageResource(if (ok) R.drawable.ic_check_circle else R.drawable.ic_x_circle)
        holder.ivStatus.imageTintList = ColorStateList.valueOf(color)
        holder.tvStatus.text = if (ok) "هدف پاس شد" else "هدف پاس نشد"
        holder.tvStatus.setTextColor(color)
    }

    override fun getItemCount() = items.size

    fun updateData(newItems: List<HistoryItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}
