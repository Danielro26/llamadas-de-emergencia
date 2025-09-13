package com.example.llamadasdeemergencia

import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CallHistoryAdapter(private val calls: List<CallItem>) :
    RecyclerView.Adapter<CallHistoryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val number: TextView = view.findViewById(R.id.tvNumber)
        val type: TextView = view.findViewById(R.id.tvType)
        val date: TextView = view.findViewById(R.id.tvDate)
        val duration: TextView = view.findViewById(R.id.tvDuration)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.item_call, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val call = calls[position]
        holder.number.text = "Número: ${call.number}"
        holder.type.text = "Tipo: ${call.type}"
        holder.date.text = "Fecha: ${
            DateFormat.format("dd/MM/yyyy HH:mm", call.date)
        }"
        holder.duration.text = "Duración: ${call.duration} segundos"
    }

    override fun getItemCount() = calls.size
}
