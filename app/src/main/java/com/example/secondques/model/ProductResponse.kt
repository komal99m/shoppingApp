package com.example.secondques.model

// Pagination: dummyjson sends the list inside "products", e.g. { "products": [...] }
data class ProductResponse(
    val products : List<Product>
)
