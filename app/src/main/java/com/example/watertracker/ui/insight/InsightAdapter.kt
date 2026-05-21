package com.example.watertracker.ui.insight

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.watertracker.databinding.ItemInsightBinding

data class InsightItem(
    val emoji: String,
    val title: String,
    val description: String
)

class InsightAdapter(
    private val items: List<InsightItem>
) : RecyclerView.Adapter<InsightAdapter.VH>() {

    inner class VH(private val b: ItemInsightBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: InsightItem) {
            b.tvEmoji.text = item.emoji
            b.tvTitle.text = item.title
            b.tvDescription.text = item.description
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemInsightBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])

    override fun getItemCount() = items.size
}
