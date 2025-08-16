package com.example.agrimarketplace

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ProductAdapter(
    private val productList: MutableList<Product>, // List of products to display
    private val onProductClick: (Product) -> Unit, // Lambda for product click events
    private val onSearchBuyersClick: (Product) -> Unit // Lambda for "Search Buyers" button click
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        // Inflate the item layout for a single product
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = productList[position]
        holder.bind(product, onProductClick, onSearchBuyersClick)
    }

    override fun getItemCount(): Int = productList.size

    // ViewHolder to hold and bind data for individual product items
    class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val productName: TextView = itemView.findViewById(R.id.productName)
        private val productDescription: TextView = itemView.findViewById(R.id.productDescription)
        private val productPrice: TextView = itemView.findViewById(R.id.productPrice)
        private val searchBuyersButton: Button = itemView.findViewById(R.id.searchBuyersButton)

        // Bind data to the views and set up click listeners
        fun bind(
            product: Product,
            onProductClick: (Product) -> Unit,
            onSearchBuyersClick: (Product) -> Unit
        ) {
            productName.text = product.productName
            productDescription.text = product.description // Bind the product description
            productPrice.text = "₹${product.price}"       // Format price as currency

            // Set click listener for the entire item
            itemView.setOnClickListener { onProductClick(product) }

            // Set click listener for the "Search Buyers" button
            searchBuyersButton.setOnClickListener { onSearchBuyersClick(product) }
        }
    }
}
