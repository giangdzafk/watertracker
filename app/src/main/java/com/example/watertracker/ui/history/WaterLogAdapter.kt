package com.example.watertracker.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.watertracker.data.local.entity.WaterLog
import com.example.watertracker.databinding.ItemWaterLogBinding
import java.text.SimpleDateFormat
import java.util.*

class WaterLogAdapter(
    private val onDelete: (WaterLog) -> Unit
) : ListAdapter<WaterLog, WaterLogAdapter.VH>(DIFF) {

    private val timeFmt = SimpleDateFormat("hh:mm a", Locale.getDefault())

    inner class VH(private val b: ItemWaterLogBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(log: WaterLog) {
            b.tvAmount.text = "+${log.amountMl} ml"
            b.tvTime.text = timeFmt.format(Date(log.timestamp))
            b.btnDelete.setOnClickListener { onDelete(log) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemWaterLogBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<WaterLog>() {
            override fun areItemsTheSame(a: WaterLog, b: WaterLog) = a.id == b.id
            override fun areContentsTheSame(a: WaterLog, b: WaterLog) = a == b
        }
    }
}
