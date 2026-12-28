package com.example.secondques.model

import com.google.gson.annotations.SerializedName

// Pagination: fields changed to match dummyjson (image -> "thumbnail", rating is a number, reviews list)
data class Product(
    val id: Int,
    val price : Double,
    @SerializedName("thumbnail") // dummyjson calls the image field "thumbnail"
    var image : String?,
    val category : String,
    val rating : Double,
    val reviews : List<Any>? = null, // only used to show how many reviews there are
    var isFavorite : Boolean = false
)
