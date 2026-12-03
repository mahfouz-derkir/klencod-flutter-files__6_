package com.rsvx7.wifiaudit.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.rsvx7.wifiaudit.R
import com.rsvx7.wifiaudit.data.KeyCandidate

class KeyAdapter : RecyclerView.Adapter<KeyAdapter.Holder>() {

    private val items = mutableListOf<KeyCandidate>()

    fun submit(list: List<KeyCandidate>) {
        val old = items.toList()
        val diff = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
            override fun getOldListSize() = old.size
            override fun getNewListSize() = list.size
            override fun areItemsTheSame(o: Int, n: Int) = old[o].value == list[n].value
            override fun areContentsTheSame(o: Int, n: Int) = old[o] == list[n]
        })
        items.clear()
        items.addAll(list)
        diff.dispatchUpdatesTo(this)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_key, parent, false)
        return Holder(v)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(items[position])

    inner class Holder(v: View) : RecyclerView.ViewHolder(v) {
        private val key: TextView = v.findViewById(R.id.tvKey)
        private val source: TextView = v.findViewById(R.id.tvSource)
        private val score: TextView = v.findViewById(R.id.tvScore)

        fun bind(c: KeyCandidate) {
            key.text = c.value
            source.text = c.sourceLabel
            score.text = itemView.context.getString(R.string.score_format, c.score)

            score.setBackgroundResource(
                when {
                    c.score >= 80 -> R.drawable.bg_score_high
                    c.score >= 60 -> R.drawable.bg_score_mid
                    else -> R.drawable.bg_score_low
                }
            )

            itemView.setOnClickListener {
                val cm = itemView.context
                    .getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("key", c.value))
                Toast.makeText(itemView.context, R.string.copied, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
