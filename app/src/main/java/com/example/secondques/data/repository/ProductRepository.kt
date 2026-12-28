package com.example.secondques.data.repository

import com.example.secondques.data.remote.RetrofitApiService
import com.example.secondques.model.ProductResponse

class ProductRepository(val apiService: RetrofitApiService) {
    // Pagination: get `limit` products, starting after `skip` products
    suspend fun getpr(limit :Int , skip :Int) : ProductResponse {
        return apiService.getProducts(limit,skip)
    }
}