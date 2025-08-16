package com.example.agrimarketplace

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ProductDetailsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_details)

        val product: Product = intent.getSerializableExtra("product") as Product

        val productNameTextView: TextView = findViewById(R.id.productNameTextView)
        val productDescriptionTextView: TextView = findViewById(R.id.productDescriptionTextView)
        val productPriceTextView: TextView = findViewById(R.id.productPriceTextView)
        val addToCartButton: Button = findViewById(R.id.addToCartButton)

        // Display product details
        productNameTextView.text = product.name
        productDescriptionTextView.text = product.description
        productPriceTextView.text = "$${product.price}"

        // Add product to cart
        addToCartButton.setOnClickListener {
            addToCart(product)
        }
    }

    private fun addToCart(product: Product) {
        val sharedPreferences = getSharedPreferences("CartPrefs", Context.MODE_PRIVATE)
        val gson = Gson()
        val cartType = object : TypeToken<MutableList<Product>>() {}.type
        val existingCartJson = sharedPreferences.getString("cart", null)
        val existingCart: MutableList<Product> =
            if (existingCartJson != null) gson.fromJson(existingCartJson, cartType)
            else mutableListOf()

        // Check if the product is already in the cart
        val isProductInCart = existingCart.any { it.id == product.id }

        if (isProductInCart) {
            Toast.makeText(this, "${product.name} is already requested", Toast.LENGTH_SHORT).show()
        } else {
            // Add product to the cart if it's not already there
            existingCart.add(product)

            // Save updated cart back to SharedPreferences
            val updatedCartJson = gson.toJson(existingCart)
            val editor = sharedPreferences.edit()
            editor.putString("cart", updatedCartJson)
            editor.apply()

            Toast.makeText(this, "${product.name} requested successfully", Toast.LENGTH_SHORT).show()
        }
    }
}
