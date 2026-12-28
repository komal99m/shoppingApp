package com.example.secondques.data.remote

import com.example.secondques.model.Product
import com.example.secondques.model.Rating
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class RetrofitApiServiceTest {
    @Test
    fun productsEndpointParsesTopLevelArray() = runBlocking {
        val json = """[{"id":1,"title":"Product","price":12.5,"description":"Description","category":"electronics","image":"https://example.com/image.jpg","rating":{"rate":4.5,"count":10}}]"""
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(json.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()
        val service = Retrofit.Builder()
            .baseUrl("https://example.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RetrofitApiService::class.java)

        val products: Any = service.getProducts()

        assertEquals(
            listOf(Product(1, 12.5, "https://example.com/image.jpg", "electronics", Rating(4.5, 10))),
            products
        )
    }
}
