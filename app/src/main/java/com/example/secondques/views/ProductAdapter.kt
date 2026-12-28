package com.example.secondques.views

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.secondques.R
import com.example.secondques.databinding.ItemProductBinding
import com.example.secondques.model.Product

class ProductAdapter(private val onImageClick: (Int) -> Unit) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {
    private var productList : List<Product> = emptyList()
    class ProductViewHolder(val binding : ItemProductBinding): RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
       val binding = ItemProductBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = productList[position]
        holder.binding.tvPrice.text = "Price : $ ${product.price}"
        holder.binding.tvCategory.text = "Category : ${product.category}"
        // Pagination/dummyjson: rating is a plain number now, review count comes from the reviews list
        holder.binding.rating.text = "Rating : ${product.rating} \u2605 (${product.reviews?.size ?: 0})"
        Glide.with(holder.binding.root.context)
            .load(product.image)
            .placeholder(android.R.drawable.ic_menu_report_image)
            .error(android.R.drawable.ic_menu_report_image)
            .fallback(android.R.drawable.ic_menu_report_image)
            .into(holder.binding.ivProduct)
        holder.binding.btnFavorite.setImageResource(
            if (product.isFavorite) R.drawable.baseline_favorite_24_filled else R.drawable.baseline_favorite_24
        )
        holder.binding.btnFavorite.setOnClickListener {
            val curPos = holder.bindingAdapterPosition
            if(curPos != RecyclerView.NO_POSITION) {
                if(product.isFavorite) {
                    holder.binding.btnFavorite.setImageResource(R.drawable.baseline_favorite_24)
                    product.isFavorite = false
                } else {
                    holder.binding.btnFavorite.setImageResource(R.drawable.baseline_favorite_24_filled)
                    product.isFavorite = true
                }
                onImageClick(product.id)
            }
        }
    }

    override fun getItemCount(): Int {
        return productList.size
    }
    fun setProducts(products : List<Product>){
        productList = products
        notifyDataSetChanged()
    }
}