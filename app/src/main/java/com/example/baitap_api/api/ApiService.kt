package com.example.baitap_api.api

import com.example.baitap_api.Order
import retrofit2.Call
import retrofit2.http.*

interface ApiService {

    @GET("orders")
    fun getOrders(): Call<List<Order>>

    @POST("orders")
    fun addOrder(@Body order: Order): Call<Order>

    @PUT("orders/{id}")
    fun updateOrder(
        @Path("id") id: Int,
        @Body order: Order
    ): Call<Order>

    @DELETE("orders/{id}")
    fun deleteOrder(
        @Path("id") id: Int
    ): Call<Void>
}