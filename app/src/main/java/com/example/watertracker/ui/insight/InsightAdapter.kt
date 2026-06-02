package com.example.watertracker.ui.insight

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.StringRes
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.watertracker.R
import com.example.watertracker.databinding.ItemInsightBinding

enum class InsightCategory(
    @StringRes val labelRes: Int,
    val colorHex: String,
    val accentColorHex: String
) {
    WATER_DRINKING  (R.string.insight_cat_water,  "#D4F7CF", "#2E7D32"),
    BEAUTY          (R.string.insight_cat_beauty,  "#F9B3B3", "#C62828"),
    SELF_CARE       (R.string.insight_cat_selfcare,"#FEE59A", "#E65100"),
    HEALTH          (R.string.insight_cat_health,  "#FFCCFA", "#880E4F"),
    CARDIOVASCULAR  (R.string.insight_cat_cardio,  "#BCDFFA", "#1565C0"),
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
