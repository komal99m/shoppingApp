package com.example.secondques

import android.os.Bundle
import android.text.Editable
import android.view.View
import android.widget.PopupMenu
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.secondques.databinding.MainActivityBinding
import com.example.secondques.views.FavouriteFragment
import com.example.secondques.views.ProductAdapter
import com.example.secondques.views.ProductState
import com.example.secondques.views.ProductViewModel
import com.example.secondques.views.SortOrder
import kotlinx.coroutines.launch


class MainActivity : AppCompatActivity() {
    private val viewModel: ProductViewModel by viewModels()
    private lateinit var binding: MainActivityBinding
    private val adapter = ProductAdapter { id ->
        viewModel.toggleFavorite(id) // giving selected item id to viewmodel to save in shared preference
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = MainActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        binding.rvProducts.layoutManager = GridLayoutManager(this, 2)
        binding.rvProducts.adapter = adapter
        setUpPagination()
        setClickListeners()
        setUpObservers()
    }

    private fun setClickListeners() {
        binding.btnShop.setOnClickListener {
            binding.btnShop.visibility = View.GONE
            viewModel.loadProducts()
        }
        binding.btnRetry.setOnClickListener {
            binding.btnRetry.isEnabled = false
            viewModel.loadProducts()
        }
        binding.ivSearch.setOnClickListener {
            if (binding.etSearch.visibility == View.VISIBLE) {
                binding.etSearch.visibility = View.GONE
            } else {
                binding.etSearch.visibility = View.VISIBLE
            }
        }
        binding.etSearch.doAfterTextChanged { it: Editable? ->
            viewModel.setSearchQuer(it.toString())
        }
        binding.ivSort.setOnClickListener {
            val popUpMenu = PopupMenu(this,binding.ivSort)
            popUpMenu.menuInflater.inflate(R.menu.sorting_pop_up_menu,popUpMenu.menu)
            popUpMenu.setOnMenuItemClickListener { menuItem ->
                when(menuItem.itemId){
                    R.id.sort_none ->{
                        viewModel.onSort(SortOrder.NONE)
                        true
                    }
                     R.id.sort_low_to_high ->{
                        viewModel.onSort(SortOrder.LOW_TO_HIGH)
                        true
                    }
                     R.id.sort_high_to_low ->{
                        viewModel.onSort(SortOrder.HIGH_TO_LOW)
                        true
                    }
                    else -> false
                }
            }
            popUpMenu.show()
        }
        binding.flCart.setOnClickListener { openFavourites() }
        binding.ivCart.setOnClickListener { openFavourites() }
    }
    // Pagination: when the user scrolls near the bottom, ask the ViewModel for the next page
    private fun setUpPagination() {
        binding.rvProducts.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                val layoutManager = recyclerView.layoutManager as GridLayoutManager
                val lastVisible = layoutManager.findLastVisibleItemPosition()
                val total = layoutManager.itemCount
                if (dy > 0 && lastVisible >= total - 3) { // scrolling down and close to the end
                    viewModel.loadProducts()
                }
            }
        })
    }

    private fun openFavourites() {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainerView, FavouriteFragment())
            .addToBackStack(null)
            .commit()
    }
    private fun setUpObservers() {
        lifecycleScope.launch{
            repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED){
                viewModel.state.collect{
                    state ->
                    when(state){
                        is ProductState.Idle -> {
                            binding.progressBar.visibility = View.GONE
                            binding.tvError.visibility = View.GONE
                            binding.btnRetry.visibility = View.GONE
                            binding.rvProducts.visibility = View.GONE
                            binding.btnShop.visibility = View.VISIBLE
                            binding.ivSearch.isEnabled = false
                            binding.ivSort.isEnabled = false
                        }
                        is ProductState.Loading -> {
                            binding.progressBar.visibility = View.VISIBLE
                            binding.tvError.visibility = View.GONE
                            binding.btnRetry.visibility = View.GONE
                            binding.rvProducts.visibility = View.GONE
                            binding.btnShop.visibility = View.GONE
                            binding.ivSearch.isEnabled = false
                            binding.ivSort.isEnabled = false
                        }
                        is ProductState.Success -> {
                            binding.progressBar.visibility = View.GONE
                            binding.tvError.visibility = View.GONE
                            binding.btnRetry.visibility = View.GONE
                            binding.rvProducts.visibility = View.VISIBLE
                            adapter.setProducts(state.product)
                            binding.ivSort.isEnabled = true
                            binding.ivSearch.isEnabled = true
                        }
                        is ProductState.Error -> {
                            binding.progressBar.visibility = View.GONE
                            binding.tvError.text = state.msg
                            binding.tvError.visibility = View.VISIBLE
                            binding.btnRetry.visibility = View.VISIBLE
                            binding.rvProducts.visibility = View.GONE
                            binding.btnRetry.isEnabled = true
                        }
                    }
                }
            }
        }
        lifecycleScope.launch{
            repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED){ // observing count state flow to update counter badge in wishlist
                viewModel.count.collect{
                    count ->
                   if(count > 0){
                       binding.tvCartCount.text = "${count}"
                       binding.tvCartCount.visibility = View.VISIBLE
                   }
                    else{
                          binding.tvCartCount.visibility = View.GONE
                   }
                }
            }
        }
    }
}