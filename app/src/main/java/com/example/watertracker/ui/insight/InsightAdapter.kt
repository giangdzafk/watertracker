package com.example.watertracker.ui.insight

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.watertracker.databinding.ItemInsightBinding

enum class InsightCategory(
    val displayName: String,
    val colorHex: String,
    val accentColorHex: String
) {
    WATER_DRINKING  ("Water Drinking",       "#B2EBF2", "#00838F"),
    BEAUTY          ("Beauty & Skincare",     "#FCE4EC", "#C2185B"),
    SELF_CARE       ("Self-care",             "#E8F5E9", "#2E7D32"),
    HEALTH          ("Health Lifestyle",      "#FFF8E1", "#F57F17"),
    CARDIOVASCULAR  ("Cardiovascular Health", "#EDE7F6", "#6A1B9A")
}

data class InsightSection(
    val number: Int,
    val title: String,
    val body: String
)

data class InsightItem(
    val title: String,
    val description: String,
    val category: InsightCategory,
    val coverBody: String = description,
    val sections: List<InsightSection> = emptyList()
)

object InsightDiff : DiffUtil.ItemCallback<InsightItem>() {
    override fun areItemsTheSame(a: InsightItem, b: InsightItem) =
        a.title == b.title
    override fun areContentsTheSame(a: InsightItem, b: InsightItem) = a == b
}

class InsightAdapter : ListAdapter<InsightItem, InsightAdapter.VH>(InsightDiff) {

    var onItemClick: ((InsightItem) -> Unit)? = null

    inner class VH(private val b: ItemInsightBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: InsightItem) {
            b.layoutCard.setBackgroundColor(Color.parseColor(item.category.colorHex))
            b.tvCategory.text = item.category.displayName
            b.tvTitle.text    = item.title
            b.root.setOnClickListener { onItemClick?.invoke(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemInsightBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))
}
