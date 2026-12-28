package com.example.secondques.views

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.secondques.data.local.LocalStorage
import com.example.secondques.data.remote.RetrofitClient
import com.example.secondques.data.repository.ProductRepository
import com.example.secondques.model.Product
import com.google.gson.JsonParseException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class ProductViewModel(application: Application) : AndroidViewModel(application) {
    val repository = ProductRepository(RetrofitClient.apiService)
    val pref = LocalStorage(application)
    private val _state : MutableStateFlow<ProductState> = MutableStateFlow(ProductState.Idle)
    var state : StateFlow<ProductState> = _state.asStateFlow()
    private var _searchQuery : MutableStateFlow<String> = MutableStateFlow("")
    private var _sortOrder : MutableStateFlow<SortOrder> = MutableStateFlow(SortOrder.NONE)
    private var allProducts : List<Product> = emptyList()
    private var _favIds = MutableStateFlow(pref.getFavoriteProducts())// observed by activity to update the count of favorite products in the toolbar
    private var _count = MutableStateFlow(_favIds.value.size)
    var count = _count.asStateFlow()
    private var _favProducts : MutableStateFlow<List<Product>> = MutableStateFlow(emptyList()) // observed by favourite fragment
    var favProducts : StateFlow<List<Product>> = _favProducts.asStateFlow()
    // ---------- Pagination ----------
    var limit = 5            // how many products to get in one API call
    var skip = 0             // how many products we already got, the server starts after these
    var isFetching = false   // true while an API call is running, so we don't call again
    var isLastPage = false   // true when the server sends no more products
    // --------------------------------
    init{
        observeSearchQuery()
        observeSortOrder()
        observeFavCount()
    }

    // Pagination: called by Shop / Retry and again every time the user scrolls near the bottom
    fun loadProducts(){
        if(isFetching || isLastPage) return // already loading or nothing left, so do nothing
        viewModelScope.launch{
            isFetching = true
            if(skip == 0) {
                _state.value = ProductState.Loading // full screen loader only for the first page
            }
            try{
                val response = repository.getpr(limit, skip)
                if(response.products.size == 0){
                    isLastPage = true // server sent nothing, we have all products
                }
                else{
                    skip = skip + limit // next call starts after these products
                    allProducts = allProducts + response.products // add new page to the old list
                    filterproducts(_searchQuery.value, _sortOrder.value, _favIds.value)
                }

            }catch(e: IOException){
                if(skip == 0) { // show error screen only if the first page failed
                    _state.value = ProductState.Error(e.message ?: "Unable to connect. Check your internet and try again.")
                }
            }catch(e: HttpException){
                if(skip == 0) {
                    _state.value = ProductState.Error("${e.code()} ${e.message}")
                }
            }catch(e: JsonParseException){
                if(skip == 0) {
                    _state.value = ProductState.Error("Unable to read the product data. Please try again.")
                }
            }finally{
                isFetching = false // call finished, allow the next one
            }
        }
    }
    fun setSearchQuer(query:String){
        // this will be called when user will click on search icon and type something in search bar
        _searchQuery.value = query
    }
    fun observeSearchQuery(){
        viewModelScope.launch{
            _searchQuery.debounce(300).distinctUntilChanged().collect{
                query ->
               if(allProducts.isNotEmpty()){
                   filterproducts(query = query,_sortOrder.value ,  ids = _favIds.value)
               }
            }
        }
    }
    fun observeSortOrder(){
        viewModelScope.launch{
            _sortOrder.collect{sort ->
                if(allProducts.isNotEmpty()){
                    filterproducts(sort = sort, query = _searchQuery.value , ids = _favIds.value)
                }
            }
        }
    }
    fun observeFavCount(){
        viewModelScope.launch{
            _favIds.collect{
                query ->
                if(allProducts.isNotEmpty()){
                    filterproducts(sort = _sortOrder.value, query = _searchQuery.value , ids = query)
                }
            }
        }
    }
    fun onSort(sort: SortOrder){
        _sortOrder.value = sort
    }
    fun filterproducts(query:String = "" , sort: SortOrder = SortOrder.NONE , ids : Set<Int> = emptySet()){
        val allProdsWithStatus = emptyList<Product>().toMutableList()
        val favProds = emptyList<Product>().toMutableList()
        for(prod in allProducts){
            if(prod.id in ids){
                prod.isFavorite = true
                favProds.add(prod)
            }
            else{
                prod.isFavorite = false
            }
            allProdsWithStatus.add(prod)
        }
        _favProducts.value = favProds
        _count.value = favProds.size

        val filteredProducts = allProdsWithStatus.filter {
            it.category.contains(query, ignoreCase = true)
        }
        val sortProd = when(sort){
            SortOrder.NONE -> filteredProducts
            SortOrder.HIGH_TO_LOW -> filteredProducts.sortedByDescending { it.price }
            SortOrder.LOW_TO_HIGH -> filteredProducts.sortedBy { it.price }
        }
        _state.value = ProductState.Success(sortProd)
    }

    fun toggleFavorite(id:Int){
       val updateIdList = pref.saveFavoriteProducts(id)
         _favIds.value = updateIdList
        _count.value = updateIdList.size
    }
}