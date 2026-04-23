package com.example.baitap_api.activity

import com.example.baitap_api.api.ApiService
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.baitap_api.Order
import com.example.baitap_api.adapter.OrderAdapter
import com.example.baitap_api.R
import com.google.android.material.floatingactionbutton.FloatingActionButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {

    lateinit var api: ApiService
    lateinit var adapter: OrderAdapter
    lateinit var recyclerView: RecyclerView
    lateinit var btnAdd: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerView)
        btnAdd = findViewById(R.id.btnAdd)

        recyclerView.layoutManager = LinearLayoutManager(this)

        // ✅ KHỞI TẠO ADAPTER 1 LẦN DUY NHẤT
        adapter = OrderAdapter(mutableListOf())
        recyclerView.adapter = adapter

        // ================== FAB EFFECT ==================
        val scaleX = PropertyValuesHolder.ofFloat("scaleX", 1f, 1.15f, 1f)
        val scaleY = PropertyValuesHolder.ofFloat("scaleY", 1f, 1.15f, 1f)
        val alpha = PropertyValuesHolder.ofFloat("alpha", 1f, 0.7f, 1f)

        val animator = ObjectAnimator.ofPropertyValuesHolder(btnAdd, scaleX, scaleY, alpha)
        animator.duration = 1000
        animator.repeatCount = ValueAnimator.INFINITE
        animator.start()
        // ===============================================

        btnAdd.setOnClickListener {
            showDialog()
        }

        // Retrofit
        val retrofit = Retrofit.Builder()
            .baseUrl("http://192.168.11.168:3000/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        api = retrofit.create(ApiService::class.java)

        // ================= LOAD DATA =================
        loadData()
    }

    // ================= FUNCTION LOAD DATA =================
    private fun loadData() {
        api.getOrders().enqueue(object : Callback<List<Order>> {
            override fun onResponse(
                call: Call<List<Order>>,
                response: Response<List<Order>>
            ) {
                if (response.isSuccessful) {
                    val data = response.body() ?: emptyList()

                    // ✅ UPDATE DATA ĐÚNG CÁCH
                    adapter.setData(data)
                }
            }

            override fun onFailure(call: Call<List<Order>>, t: Throwable) {
                Log.e("API_ERROR", t.message.toString())
            }
        })
    }

    // ================= DIALOG =================
    fun showDialog(order: Order? = null) {

        val view = layoutInflater.inflate(R.layout.dialog_order, null)

        val edtName = view.findViewById<android.widget.EditText>(R.id.edtName)
        val edtPhone = view.findViewById<android.widget.EditText>(R.id.edtPhone)
        val edtPrice = view.findViewById<android.widget.EditText>(R.id.edtPrice)
        val edtStatus = view.findViewById<android.widget.EditText>(R.id.edtStatus)

        if (order != null) {
            edtName.setText(order.customer_name)
            edtPhone.setText(order.phone_number)
            edtPrice.setText(order.total_price.toString())
            edtStatus.setText(order.status)
        }

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle(if (order == null) "Thêm đơn" else "Sửa đơn")
            .setView(view)
            .setPositiveButton("Lưu") { _, _ ->

                val name = edtName.text.toString()
                val phone = edtPhone.text.toString()
                val price = edtPrice.text.toString().toIntOrNull() ?: 0
                val status = edtStatus.text.toString()

                if (order == null) {

                    val newOrder = Order(
                        customer_name = name,
                        phone_number = phone,
                        total_price = price,
                        status = status
                    )

                    api.addOrder(newOrder).enqueue(object : Callback<Order> {
                        override fun onResponse(call: Call<Order>, response: Response<Order>) {

                            if (response.isSuccessful) {
                                // 🔥 reload lại toàn bộ list
                                loadData()
                            }
                        }

                        override fun onFailure(call: Call<Order>, t: Throwable) {
                            Log.e("ADD_ERROR", t.message.toString())
                        }
                    })

                } else {

                    val updated = Order(order.id, name, phone, price, status)

                    api.updateOrder(order.id!!, updated).enqueue(object : Callback<Order> {
                        override fun onResponse(call: Call<Order>, response: Response<Order>) {

                            order.customer_name = name
                            order.phone_number = phone
                            order.total_price = price
                            order.status = status

                            adapter.notifyDataSetChanged()
                        }

                        override fun onFailure(call: Call<Order>, t: Throwable) {
                            Log.e("UPDATE_ERROR", t.message.toString())
                        }
                    })
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}