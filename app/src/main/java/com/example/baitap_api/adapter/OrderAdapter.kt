package com.example.baitap_api.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.baitap_api.Order
import com.example.baitap_api.R

class OrderAdapter(val list: MutableList<Order>) :
    RecyclerView.Adapter<OrderAdapter.ViewHolder>() {

    @SuppressLint("NotifyDataSetChanged")
    fun setData(newList: List<Order>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }

    fun addOrder(order: Order) {
        list.add(order)
        notifyItemInserted(list.size - 1)
    }

    fun removeOrder(position: Int) {
        list.removeAt(position)
        notifyItemRemoved(position)
    }

    fun updateOrder(position: Int, order: Order) {
        list[position] = order
        notifyItemChanged(position)
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val name: TextView = itemView.findViewById(R.id.tvName)
        val price: TextView = itemView.findViewById(R.id.tvPrice)
        val btnMenu: ImageView = itemView.findViewById(R.id.btnMenu)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.name.text = item.customer_name
        holder.price.text = item.total_price.toString()

        holder.btnMenu.setOnClickListener { view ->
            val popup = PopupMenu(view.context, view)
            popup.inflate(R.menu.menu_item)

            popup.setOnMenuItemClickListener {
                val pos = holder.adapterPosition
                if (pos == RecyclerView.NO_POSITION) return@setOnMenuItemClickListener false

                when (it.itemId) {
                    R.id.menu_edit -> {
                        val context = view.context as com.example.baitap_api.activity.MainActivity
                        context.showDialog(list[pos])
                        true
                    }

                    R.id.menu_delete -> {
                        val context = view.context as com.example.baitap_api.activity.MainActivity

                        context.api.deleteOrder(list[pos].id!!).enqueue(
                            object : retrofit2.Callback<Void> {
                                override fun onResponse(
                                    call: retrofit2.Call<Void>,
                                    response: retrofit2.Response<Void>
                                ) {
                                    removeOrder(pos)
                                }

                                override fun onFailure(call: retrofit2.Call<Void>, t: Throwable) {
                                    android.util.Log.e("DELETE_ERROR", t.message.toString())
                                }
                            }
                        )
                        true
                    }

                    else -> false
                }
            }
            popup.show()
        }
    }

    override fun getItemCount(): Int = list.size
}