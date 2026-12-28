package com.example.secondques.data.remote

import com.example.secondques.model.ProductResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface RetrofitApiService {
    // Pagination: limit = how many products, skip = how many products to jump over
    @GET("products")
    suspend fun getProducts(
        @Query("limit")limit : Int,
        @Query("skip")skip : Int
    ): ProductResponse
}