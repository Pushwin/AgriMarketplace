package com.example.agrimarketplace

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import android.util.Log

class UpdateMarketPricesActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_update_market_prices)

        val productSpinner: Spinner = findViewById(R.id.productSpinner)
        val priceInput: EditText = findViewById(R.id.priceInput)
        val updateButton: Button = findViewById(R.id.updatePriceButton)

        // Main products and their sub-products
        val productMap = hashMapOf(
            "Apple" to listOf("Apple (Akane)", "Apple (Ambrosia)", "Apple (Arkansas Black)"),
            "Areca Nut" to listOf("Areca Nut (New)", "Areca Nut (double chol)", "Areca Nut (old)","Areca Nut (ulligadde)", "Areca Nut (phatora)"),
            "Ash Gourd" to listOf("Ash Gourd (Fresh)", "Ash Gourd (Dry)"),
            "Aloe Vera" to listOf("Aloe Vera (Fresh)", "Aloe Vera (Processed)"),
            "Banana" to listOf("Banana (Cavendish)", "Banana (Red)", "Banana (Plantain)"),
            "Barley" to listOf("Barley (Raw)", "Barley (Processed)"),
            "Beans" to listOf("Beans (Green)", "Beans (Red)", "Beans (Black)"),
            "Betel Leaf" to listOf("Betel Leaf (Fresh)", "Betel Leaf (Dry)"),
            "Black Pepper" to listOf("Black Pepper (Fresh)", "Black Pepper (Ground)"),
            "Brinjal" to listOf("Brinjal (Small)", "Brinjal (Large)"),
            "Cabbage" to listOf("Cabbage (Green)", "Cabbage (Purple)"),
            "Carrot" to listOf("Carrot (Orange)", "Carrot (Purple)"),
            "Cardamom" to listOf("Cardamom (Green)", "Cardamom (Black)"),
            "Cashew Nuts" to listOf("Cashew Nuts (Raw)", "Cashew Nuts (Roasted)"),
            "Cauliflower" to listOf("Cauliflower (Fresh)", "Cauliflower (Frozen)"),
            "Chickpeas" to listOf("Chickpeas (Green)", "Chickpeas (Dry)"),
            "Chili" to listOf("Chili (Green)", "Chili (Red)"),
            "Coconut" to listOf("Coconut (Dry)", "Coconut (Dry Balls)", "Coconut (Copra)"),
            "Coffee" to listOf("Coffee (Beans)", "Coffee (Ground)"),
            "Cotton" to listOf("Cotton (Raw)", "Cotton (Processed)"),
            "Cocco" to listOf("Cocco (fresh)", "Cocco (dried)"),
            "Cucumber" to listOf("Cucumber (Fresh)", "Cucumber (Pickled)"),
            "Drumstick" to listOf("Drumstick (Fresh)", "Drumstick (Dried)"),
            "Garlic" to listOf("Garlic (Fresh)", "Garlic (Dried)"),
            "Ginger" to listOf("Ginger (Fresh)", "Ginger (Dried)"),
            "Groundnut" to listOf("Groundnut (Raw)", "Groundnut (Roasted)"),
            "Guava" to listOf("Guava (Raw)", "Guava (Processed)"),
            "Jackfruit" to listOf("Jackfruit (Raw)", "Jackfruit (Dried)"),
            "Jowar" to listOf("Jowar (Raw)", "Jowar (Processed)"),
            "Lemon" to listOf("Lemon (Fresh)", "Lemon (Dried)"),
            "Maize" to listOf("Maize (Fresh)", "Maize (Dry)"),
            "Mango" to listOf("Mango (Fresh)", "Mango (Dried)"),
            "Mustard" to listOf("Mustard (Seeds)", "Mustard (Ground)"),
            "Okra" to listOf("Okra (Fresh)", "Okra (Frozen)"),
            "Onion" to listOf("Onion (Red)", "Onion (White)"),
            "Paddy" to listOf("Paddy (Raw)", "Paddy (Processed)"),
            "Papaya" to listOf("Papaya (Fresh)", "Papaya (Dried)"),
            "Pineapple" to listOf("Pineapple (Fresh)", "Pineapple (Canned)"),
            "Pumpkin" to listOf("Pumpkin (Fresh)", "Pumpkin (Dried)"),
            "Ragi" to listOf("Ragi (Raw)", "Ragi (Processed)"),
            "Radish" to listOf("Radish (Fresh)", "Radish (Dried)"),
            "Rubber" to listOf("Rubber (new)", "Rubber (lot)"),
            "Red Gram" to listOf("Red Gram (Raw)", "Red Gram (Processed)"),
            "Sesame" to listOf("Sesame (Seeds)", "Sesame (Ground)"),
            "Sorghum" to listOf("Sorghum (Raw)", "Sorghum (Processed)"),
            "Soybean" to listOf("Soybean (Raw)", "Soybean (Processed)"),
            "Spinach" to listOf("Spinach (Fresh)", "Spinach (Frozen)"),
            "Sugarcane" to listOf("Sugarcane (Fresh)", "Sugarcane (Processed)"),
            "Sweet Lime" to listOf("Sweet Lime (Fresh)", "Sweet Lime (Dried)"),
            "Tamarind" to listOf("Tamarind (Fresh)", "Tamarind (Processed)"),
            "Tea" to listOf("Tea (Black)", "Tea (Green)"),
            "Tomato" to listOf("Tomato (Fresh)", "Tomato (Canned)"),
            "Turmeric" to listOf("Turmeric (Raw)", "Turmeric (Ground)"),
            "Vanilla" to listOf("Vanilla (Fresh)", "Vanilla (Dried)"),
            "Vegetables" to listOf("Vegetables (Mixed)", "Vegetables (Single)"),
            "Watermelon" to listOf("Watermelon (Fresh)", "Watermelon (Dried)")
        )

        // Spinner setup with main products in alphabetical order
        val mainProducts = productMap.keys.sorted() // Ensures alphabetical order
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, mainProducts)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        productSpinner.adapter = adapter

        var selectedProduct: String? = null

        // Handle product selection
        productSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                val mainProduct = mainProducts[position]
                val subProducts = productMap[mainProduct]

                if (!subProducts.isNullOrEmpty()) {
                    // Show sub-product dialog if available
                    showSubProductDialog(subProducts) { subProduct ->
                        selectedProduct = subProduct
                        Toast.makeText(
                            this@UpdateMarketPricesActivity,
                            "Selected Sub-Product: $selectedProduct",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    // No sub-products, select the main product
                    selectedProduct = mainProduct
                    Toast.makeText(
                        this@UpdateMarketPricesActivity,
                        "Selected Product: $selectedProduct",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                selectedProduct = null
            }
        }

        updateButton.setOnClickListener {
            val price = priceInput.text.toString().toDoubleOrNull()
            val buyerId = FirebaseAuth.getInstance().currentUser?.uid

            if (selectedProduct.isNullOrEmpty() || price == null || buyerId == null) {
                Toast.makeText(this, "Please fill in all fields.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val db = FirebaseFirestore.getInstance()

            // Fetch buyer details and update market prices
            db.collection("users").document(buyerId).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        val buyerName = document.getString("name") ?: "Unknown Buyer"
                        val shopName = document.getString("shopName") ?: "Unknown Shop"
                        val address = document.getString("address") ?: "Unknown Address"

                        // Check if the product already exists
                        db.collection("marketPrices")
                            .whereEqualTo("buyerId", buyerId)
                            .whereEqualTo("productName", selectedProduct)
                            .get()
                            .addOnSuccessListener { querySnapshot ->
                                if (!querySnapshot.isEmpty) {
                                    // Update existing record
                                    val docId = querySnapshot.documents[0].id
                                    db.collection("marketPrices").document(docId)
                                        .update(
                                            mapOf(
                                                "price" to price,
                                                "buyerName" to buyerName,
                                                "shopName" to shopName,
                                                "address" to address,
                                                "timestamp" to System.currentTimeMillis()
                                            )
                                        )
                                        .addOnSuccessListener {
                                            Toast.makeText(
                                                this,
                                                "Market price updated successfully!",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                        .addOnFailureListener { e ->
                                            Toast.makeText(
                                                this,
                                                "Failed to update price: ${e.message}",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                } else {
                                    // Add new record
                                    val marketPriceData = hashMapOf(
                                        "productName" to selectedProduct,
                                        "price" to price,
                                        "buyerName" to buyerName,
                                        "shopName" to shopName,
                                        "address" to address,
                                        "buyerId" to buyerId,
                                        "timestamp" to System.currentTimeMillis()
                                    )

                                    Log.d("FirestoreData", "Data to save: $marketPriceData")

                                    db.collection("marketPrices").add(marketPriceData)
                                        .addOnSuccessListener {
                                            Toast.makeText(
                                                this,
                                                "Market price added successfully!",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                        .addOnFailureListener { e ->
                                            Toast.makeText(
                                                this,
                                                "Error: ${e.message}",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                }
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(
                                    this,
                                    "Error checking existing price: ${e.message}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    } else {
                        Toast.makeText(this, "Buyer details not found.", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Error fetching buyer details: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    // Function to show sub-product selection dialog
    private fun showSubProductDialog(subProducts: List<String>, callback: (String) -> Unit) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Select Sub-Product")

        val subProductArray = subProducts.toTypedArray()
        builder.setItems(subProductArray) { _, which ->
            callback(subProductArray[which])
        }

        builder.show()
    }
}
