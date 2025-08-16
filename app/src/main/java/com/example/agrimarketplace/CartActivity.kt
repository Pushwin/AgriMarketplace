package com.example.agrimarketplace

import android.content.Context
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class CartActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        val cartItemsListView: ListView = findViewById(R.id.cartItemsListView)
        val totalPriceTextView: TextView = findViewById(R.id.totalPriceTextView)
        val checkoutButton: Button = findViewById(R.id.checkoutButton)

        // Load cart items from SharedPreferences
        val cartItems = loadCartItems()

        // Display cart items in ListView
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, cartItems.map { it.name })
        cartItemsListView.adapter = adapter

        // Show total price
        val totalPrice = cartItems.sumOf { it.price }
        totalPriceTextView.text = "Total: $${"%.2f".format(totalPrice)}"

        // Handle item removal from cart
        cartItemsListView.setOnItemLongClickListener { _, _, position, _ ->
            val itemToRemove = cartItems[position]
            removeFromCart(itemToRemove)
            cartItems.removeAt(position)
            adapter.notifyDataSetChanged()
            Toast.makeText(this, "${itemToRemove.name} removed from cart", Toast.LENGTH_SHORT).show()
            // Update total price
            val updatedTotalPrice = cartItems.sumOf { it.price }
            totalPriceTextView.text = "Total: $${"%.2f".format(updatedTotalPrice)}"
            true
        }

        // Proceed to checkout
        checkoutButton.setOnClickListener {
            if (cartItems.isNotEmpty()) {
                // Proceed to checkout
                Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_SHORT).show()
                clearCart()
                finish() // Close CartActivity
            } else {
                Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadCartItems(): MutableList<Product> {
        val sharedPreferences = getSharedPreferences("CartPrefs", Context.MODE_PRIVATE)
        val gson = Gson()
        val cartType = object : TypeToken<MutableList<Product>>() {}.type
        val existingCartJson = sharedPreferences.getString("cart", null)
        return if (existingCartJson != null) {
            gson.fromJson(existingCartJson, cartType)
        } else {
            mutableListOf()
        }
    }

    private fun removeFromCart(product: Product) {
        val sharedPreferences = getSharedPreferences("CartPrefs", Context.MODE_PRIVATE)
        val gson = Gson()
        val cartType = object : TypeToken<MutableList<Product>>() {}.type
        val existingCartJson = sharedPreferences.getString("cart", null)
        val existingCart: MutableList<Product> =
            if (existingCartJson != null) gson.fromJson(existingCartJson, cartType)
            else mutableListOf()

        // Remove product from cart
        existingCart.remove(product)

        // Save updated cart to SharedPreferences
        val updatedCartJson = gson.toJson(existingCart)
        val editor = sharedPreferences.edit()
        editor.putString("cart", updatedCartJson)
        editor.apply()
    }

    private fun clearCart() {
        val sharedPreferences = getSharedPreferences("CartPrefs", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.remove("cart")
        editor.apply()
    }
}
