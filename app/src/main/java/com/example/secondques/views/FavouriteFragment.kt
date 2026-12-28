package com.example.secondques.views

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.example.secondques.R
import com.example.secondques.databinding.FragmentFavouriteBinding
import kotlinx.coroutines.launch

class FavouriteFragment : Fragment() {
    private lateinit var  binding: FragmentFavouriteBinding
    private val viewModel : ProductViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentFavouriteBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val adapter = ProductAdapter{id ->
            viewModel.toggleFavorite(id) // giving selected item id to viewmodel to save in shared preference
        }
        binding.rvFavProducts.adapter = adapter
        binding.rvFavProducts.layoutManager = GridLayoutManager(requireContext(), 2)
        setUpObservers(adapter)
        setClickListeners()
    }
    fun setClickListeners(){
        binding.ivBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }
    fun setUpObservers(adapter: ProductAdapter){
        lifecycleScope.launch{
            repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED){
                viewModel.favProducts.collect{ list ->
                    if(list.isEmpty()){
                        binding.tvNoFavProducts.visibility = View.VISIBLE
                        binding.rvFavProducts.visibility = View.GONE
                    } else {
                        binding.tvNoFavProducts.visibility = View.GONE
                        binding.rvFavProducts.visibility = View.VISIBLE
                        adapter.setProducts(list)
                    }

                }
            }
        }
    }

}