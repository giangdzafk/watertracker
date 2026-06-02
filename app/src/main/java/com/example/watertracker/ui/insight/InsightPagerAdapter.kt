package com.example.watertracker.ui.insight

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.recyclerview.widget.RecyclerView
import com.example.watertracker.databinding.ItemInsightCoverBinding
import com.example.watertracker.databinding.ItemInsightSectionBinding

class InsightPagerAdapter(private val item: InsightItem) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_COVER   = 0
        private const val TYPE_SECTION = 1
    }

    override fun getItemCount(): Int = 1 + item.sections.size

    override fun getItemViewType(position: Int): Int =
        if (position == 0) TYPE_COVER else TYPE_SECTION

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_COVER -> CoverVH(ItemInsightCoverBinding.inflate(inflater, parent, false))
            else       -> SectionVH(ItemInsightSectionBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is CoverVH   -> holder.bind(item)
            is SectionVH -> holder.bind(item, position - 1)
        }
    }

    // ── Cover page ────────────────────────────────────────────────────

    inner class CoverVH(private val b: ItemInsightCoverBinding) :
        RecyclerView.ViewHolder(b.root) {

        fun bind(item: InsightItem) {
            b.root.setBackgroundColor(Color.parseColor(item.category.colorHex))
            b.tvCoverCategory.text  = b.root.context.getString(item.category.labelRes)
            b.tvCoverTitle.text     = item.title
            b.tvCoverBody.text      = item.coverBody
            b.tvSwipeHint.visibility = if (item.sections.isNotEmpty()) View.VISIBLE else View.GONE
        }
    }

    // ── Section page ──────────────────────────────────────────────────

    inner class SectionVH(private val b: ItemInsightSectionBinding) :
        RecyclerView.ViewHolder(b.root) {

        fun bind(item: InsightItem, sectionIndex: Int) {
            val section      = item.sections[sectionIndex]
            val sectionCount = item.sections.size
            val isLast       = sectionIndex == sectionCount - 1
            val accentColor  = Color.parseColor(item.category.accentColorHex)

            // Article title (small header)
            b.tvArticleTitle.text = item.title

            // Progress dots
            buildProgressDots(sectionIndex, sectionCount, accentColor)

            // Section number badge — tint the oval drawable
            val badgeBg = (b.tvSectionNumber.background as? GradientDrawable)
                ?: GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    b.tvSectionNumber.background = this
                }
            badgeBg.setColor(accentColor)
            b.tvSectionNumber.text = section.number.toString()

            // Content
            b.tvSectionTitle.text = section.title
            b.tvSectionBody.text  = section.body

            // Hide swipe hint on last section
            b.tvSwipeHint.visibility = if (isLast) View.INVISIBLE else View.VISIBLE
        }

        private fun buildProgressDots(activeIndex: Int, total: Int, accentColor: Int) {
            b.progressContainer.removeAllViews()
            val density = b.root.resources.displayMetrics.density
            val dotW    = (4  * density).toInt()
            val dotH    = (20 * density).toInt()
            val gap     = (5  * density).toInt()

            for (i in 0 until total) {
                val gd = GradientDrawable().apply {
                    shape        = GradientDrawable.RECTANGLE
                    cornerRadius = dotW / 2f
                    setColor(
                        if (i == activeIndex) accentColor
                        else Color.parseColor("#DDE0E6")
                    )
                }
                val dot = View(b.root.context)
                dot.background = gd

                val lp = LinearLayout.LayoutParams(dotW, dotH)
                if (i < total - 1) lp.bottomMargin = gap
                b.progressContainer.addView(dot, lp)
            }
        }
    }
}
