package com.example.baitap_api

data class Order(
    var id: Int? = null,
    var customer_name: String,
    var phone_number: String,
    var total_price: Int,
    var status: String
)