package com.example.secondques.views

import com.example.secondques.model.Product

sealed interface ProductState {
    data object Loading : ProductState
    data object Idle : ProductState
    data class Success(val product : List<Product>) : ProductState
    data class Error(val msg : String) : ProductState
}