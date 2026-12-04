package com.example.walog

import android.content.res.ColorStateList
import android.graphics.Color
import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MsgAdapter : RecyclerView.Adapter<MsgAdapter.VH>() {

    private var items: List<Msg> = emptyList()
    private val dayFmt = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
    private val todayFmt = SimpleDateFormat("HH:mm", Locale.getDefault())

    private val palette = intArrayOf(
        Color.parseColor("#00897B"), Color.parseColor("#5C6BC0"),
        Color.parseColor("#EF6C00"), Color.parseColor("#8E24AA"),
        Color.parseColor("#C2185B"), Color.parseColor("#1E88E5"),
        Color.parseColor("#6D4C41"), Color.parseColor("#43A047")
    )

    fun submit(list: List<Msg>) {
        items = list
        notifyDataSetChanged()
    }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val card: MaterialCardView = v.findViewById(R.id.card)
        val avatar: TextView = v.findViewById(R.id.avatar)
        val sender: TextView = v.findViewById(R.id.sender)
        val time: TextView = v.findViewById(R.id.time)
        val message: TextView = v.findViewById(R.id.message)
        val badge: TextView = v.findViewById(R.id.badge)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_msg, parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(h: VH, position: Int) {
        val m = items[position]
        val ctx = h.itemView.context

        val initial = if (m.sender.isNotEmpty())
            String(Character.toChars(m.sender.codePointAt(0))).uppercase()
        else "?"
        h.avatar.text = initial
        h.avatar.backgroundTintList =
            ColorStateList.valueOf(palette[(m.sender.hashCode() and 0x7fffffff) % palette.size])

        h.sender.text = m.sender
        h.message.text = m.text
        h.time.text = if (DateUtils.isToday(m.time)) todayFmt.format(Date(m.time))
        else dayFmt.format(Date(m.time))

        if (m.deleted) {
            h.badge.visibility = View.VISIBLE
            h.card.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.deleted_bg))
            h.card.strokeColor = ContextCompat.getColor(ctx, R.color.deleted_stroke)
        } else {
            h.badge.visibility = View.GONE
            h.card.setCardBackgroundColor(ContextCompat.getColor(ctx, R.color.card_bg))
            h.card.strokeColor = ContextCompat.getColor(ctx, R.color.card_stroke)
        }
    }
}
