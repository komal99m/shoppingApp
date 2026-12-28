package com.example.secondques.data.local

import android.content.Context

class LocalStorage(context : Context) {
    private val sharedPreferences = context.getSharedPreferences("fav_prefs", Context.MODE_PRIVATE)
    fun getFavoriteProducts(): Set<Int> {
        val stringSet = sharedPreferences.getStringSet("favorite_products", emptySet())?: emptySet()
        val inSet = mutableSetOf<Int>()
        for(str in stringSet){
            inSet.add(str.toInt())
        }
        return inSet
    }
    fun saveFavoriteProducts(favId : Int): Set<Int>{
        val currentList = getFavoriteProducts().toMutableSet()
        if (currentList.contains(favId)) {
            // already a favourite -> user un-hearted it, so remove it
            currentList.remove(favId)
        } else {
            // not a favourite yet -> user hearted it, so add it
            currentList.add(favId)
        }
        val stringSet = mutableSetOf<String>()
        for(id in currentList){
            stringSet.add(id.toString())
        }
        sharedPreferences.edit().putStringSet("favorite_products", stringSet).apply()
        return currentList
    }
}