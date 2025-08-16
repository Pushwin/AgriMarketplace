package com.example.agrimarketplace

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class BuyerProductSelectionActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buyer_product_selection)

        // Spinner for predefined product list
        val productSpinner: Spinner = findViewById(R.id.productSpinner)
        val products = listOf(
            "Areca Nut", "Ash Gourd", "Aloe Vera", "Apple", "Banana", "Barley", "Beans", "Betel Leaf", "Black Pepper", "Brinjal",
            "Cabbage", "Carrot", "Cardamom", "Cashew Nuts", "Cauliflower", "Chickpeas", "Chili", "Coconut", "Coffee", "Cotton",
            "Cucumber", "Drumstick", "Garlic", "Ginger", "Groundnut", "Guava", "Jackfruit", "Jowar", "Lemon", "Maize", "Mango",
            "Mustard", "Okra", "Onion", "Paddy", "Papaya", "Pineapple", "Pumpkin", "Ragi", "Radish", "Red Gram", "Sesame",
            "Sorghum", "Soybean", "Spinach", "Sugarcane", "Sweet Lime", "Tamarind", "Tea", "Tomato", "Turmeric", "Vanilla",
            "Vegetables", "Watermelon"
        )

        // Add products to the spinner
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, products)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        productSpinner.adapter = adapter

        // Handle product selection
        val confirmButton: Button = findViewById(R.id.confirmButton)
        confirmButton.setOnClickListener {
            val selectedProduct = productSpinner.selectedItem.toString()
            Toast.makeText(this, "Selected Product: $selectedProduct", Toast.LENGTH_SHORT).show()
            // You can save this selection to Firebase if needed
        }
    }
}
