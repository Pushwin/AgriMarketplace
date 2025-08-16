package com.example.agrimarketplace

import android.os.Bundle
import android.widget.*
import android.view.View
import androidx.appcompat.app.AlertDialog // Import the AlertDialog class
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import android.util.Log

class AddProductActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_product)

        db = FirebaseFirestore.getInstance()

        // Main Products and their Sub-Products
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

        val productSpinner: Spinner = findViewById(R.id.productSpinner)
        val productDescriptionInput: EditText = findViewById(R.id.productDescriptionInput)
        val productQuantityInput: EditText = findViewById(R.id.productQuantityInput)
        val addProductButton: Button = findViewById(R.id.addProductButton)

        // Load main products into the spinner
        val mainProducts = productMap.keys.sorted() // Sort the products alphabetically
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, mainProducts)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        productSpinner.adapter = adapter

        // Variable to hold the final selected product
        var selectedProduct: String? = null

        // Handle main product selection
        productSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val mainProduct = mainProducts[position]
                val subProducts = productMap[mainProduct]

                if (subProducts != null && subProducts.size > 1) {
                    // Show a sub-product selection dialog if there are multiple sub-products
                    showSubProductDialog(subProducts) { subProduct ->
                        selectedProduct = subProduct
                        Toast.makeText(this@AddProductActivity, "Selected: $selectedProduct", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    // Directly select the main product if no sub-products
                    selectedProduct = mainProduct
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                selectedProduct = null
            }
        }

        // Handle Add Product Button
        addProductButton.setOnClickListener {
            if (selectedProduct == null) {
                Toast.makeText(this, "Please select a product.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val description = productDescriptionInput.text.toString().trim()
            val quantity = productQuantityInput.text.toString().toIntOrNull()

            if (description.isNotEmpty() && quantity != null) {
                val sellerId = FirebaseAuth.getInstance().currentUser?.uid

                if (sellerId != null) {
                    val product = hashMapOf(
                        "name" to selectedProduct,
                        "description" to description,
                        "quantity" to quantity,
                        "sellerId" to sellerId
                    )
                    Log.d("FirestoreData", "Data to save: $product")

                    // Save product to Firestore
                    db.collection("products")
                        .add(product)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Product added successfully!", Toast.LENGTH_SHORT).show()

                            // Clear input fields
                            productDescriptionInput.text.clear()
                            productQuantityInput.text.clear()
                        }
                        .addOnFailureListener {
                            Toast.makeText(this, "Failed to add product: ${it.message}", Toast.LENGTH_SHORT).show()
                        }
                } else {
                    Toast.makeText(this, "Seller ID is null. Please log in again.", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Please fill in all fields correctly.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Function to show a dialog for sub-product selection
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
