package com.nisa.tugasproyek

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class TransactionAdapter(
    private val items: List<Any>, // Menggunakan Any agar bisa berisi String (Tanggal) atau Transaction
    private val onItemClick: (Transaction) -> Unit,
    private val onItemLongClick: (Transaction) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_ITEM = 1
    }

    override fun getItemViewType(position: Int): Int {
        return if (items[position] is String) TYPE_HEADER else TYPE_ITEM
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            val view = inflater.inflate(android.R.layout.simple_list_item_1, parent, false)
            HeaderViewHolder(view)
        } else {
            val view = inflater.inflate(R.layout.item_transaction, parent, false)
            ItemViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is HeaderViewHolder) {
            val date = items[position] as String
            holder.tvDate.text = date
            holder.tvDate.setTextColor(Color.GRAY)
            holder.tvDate.textSize = 14f
        } else if (holder is ItemViewHolder) {
            val trx = items[position] as Transaction
            holder.tvTitle.text = trx.title
            val formattedAmount = String.format("%,d", trx.amount)
            if (trx.type == "IN") {
                holder.tvAmount.text = "+ Rp $formattedAmount"
                holder.tvAmount.setTextColor(Color.parseColor("#4CAF50"))
            } else {
                holder.tvAmount.text = "- Rp $formattedAmount"
                holder.tvAmount.setTextColor(Color.parseColor("#F44336"))
            }
            holder.itemView.setOnClickListener { onItemClick(trx) }
            holder.itemView.setOnLongClickListener { onItemLongClick(trx); true }
        }
    }

    override fun getItemCount(): Int = items.size

    class HeaderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDate: TextView = view.findViewById(android.R.id.text1)
    }

    class ItemViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvAmount: TextView = view.findViewById(R.id.tvAmount)
    }
}