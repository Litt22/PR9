package com.example.jsonlab12

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class FlightAdapter(private var items: List<Flight>) :
    RecyclerView.Adapter<FlightAdapter.VH>() {

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val text: TextView = view.findViewById(android.R.id.text1)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_1, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.text.text = "${item.code} | ${item.price} ₽ | ${item.route.from} | Услуг: ${item.services.size}"
    }

    override fun getItemCount() = items.size

    fun updateList(newItems: List<Flight>) {
        items = newItems
        notifyDataSetChanged()
    }
}
