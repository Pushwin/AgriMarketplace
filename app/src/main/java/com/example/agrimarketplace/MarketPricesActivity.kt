package com.example.agrimarketplace

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MarketPricesActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var buyersRecyclerView: RecyclerView
    private lateinit var pricesRecyclerView: RecyclerView
    private lateinit var searchEditText: EditText
    private lateinit var searchButton: Button
    private lateinit var clearSearchButton: Button

    private var productList: List<MarketPrice> = listOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_market_prices)

        // Retrieve data from Intent
        val selectedProductName = intent.getStringExtra("selectedProductName") ?: ""
        val selectedProductDescription = intent.getStringExtra("selectedProductDescription") ?: ""
        val selectedProductQuantity = intent.getIntExtra("selectedProductQuantity", 0)

        // Initialize Firebase Firestore
        db = FirebaseFirestore.getInstance()

        // Initialize UI components
        pricesRecyclerView = findViewById(R.id.pricesRecyclerView)
        buyersRecyclerView = findViewById(R.id.buyersRecyclerView)
        searchEditText = findViewById(R.id.searchEditText)
        searchButton = findViewById(R.id.searchButton)
        clearSearchButton = findViewById(R.id.clearSearchButton)

        // Set up RecyclerView for buyers
        buyersRecyclerView.layoutManager = LinearLayoutManager(this)

        // Set up RecyclerView for prices
        pricesRecyclerView.layoutManager = LinearLayoutManager(this)

        // Fetch initial data
        fetchMarketPrices(selectedProductName, selectedProductDescription, selectedProductQuantity)
        fetchBuyers()

        // Set up search button functionality
        searchButton.setOnClickListener {
            val searchQuery = searchEditText.text.toString().trim()
            if (searchQuery.isNotEmpty()) {
                filterProductsBySearch(searchQuery, selectedProductName, selectedProductDescription, selectedProductQuantity)
            } else {
                Toast.makeText(this, "Please enter a product name to search.", Toast.LENGTH_SHORT).show()
            }
        }

        // Set up clear search button functionality
        clearSearchButton.setOnClickListener {
            searchEditText.text.clear() // Clear the search bar text
            fetchMarketPrices(selectedProductName, selectedProductDescription, selectedProductQuantity) // Reload all products
        }
    }

    // Function to fetch market prices and populate RecyclerView
    private fun fetchMarketPrices(
        selectedProductName: String,
        selectedProductDescription: String,
        selectedProductQuantity: Int
    ) {
        db.collection("marketPrices")
            .get()
            .addOnSuccessListener { querySnapshot ->
                val products = mutableListOf<MarketPrice>()

                querySnapshot.documents.forEach { doc ->
                    val productName = doc.getString("productName") ?: "Unknown Product"
                    val price = doc.getDouble("price") ?: 0.0
                    val buyerName = doc.getString("buyerName") ?: "Not Specified"
                    val shopName = doc.getString("shopName") ?: "Unknown Shop"
                    val address = doc.getString("address") ?: "No Address"

                    val product = MarketPrice(
                        productName = productName,
                        price = price,
                        buyerName = buyerName,
                        shopName = shopName,
                        address = address
                    )
                    products.add(product)
                }

                productList = products

                if (products.isNotEmpty()) {
                    val buyerId = FirebaseAuth.getInstance().currentUser?.uid // Get the current user ID as the buyerId
                    displayMarketPrices(products, selectedProductName, selectedProductDescription, selectedProductQuantity, buyerId ?: "Unknown Buyer")
                } else {
                    Toast.makeText(this, "No market prices available.", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error fetching market prices: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // Function to filter products by search query
    private fun filterProductsBySearch(
        query: String,
        selectedProductName: String,
        selectedProductDescription: String,
        selectedProductQuantity: Int
    ) {
        val filteredProducts = productList.filter {
            it.productName.contains(query, ignoreCase = true)
        }

        // Check if any products were found
        if (filteredProducts.isEmpty()) {
            Toast.makeText(this, "No products found for '$query'", Toast.LENGTH_SHORT).show()
        }

        // Display the filtered products
        val buyerId = FirebaseAuth.getInstance().currentUser?.uid // Get the current user ID as the buyerId
        displayMarketPrices(filteredProducts, selectedProductName, selectedProductDescription, selectedProductQuantity, buyerId ?: "Unknown Buyer")
    }

    // Function to fetch buyers and populate RecyclerView
    private fun fetchBuyers() {
        db.collection("users")
            .get()
            .addOnSuccessListener { querySnapshot ->
                val buyers = querySnapshot.documents.mapNotNull { doc ->
                    val name = doc.getString("name") ?: "Unknown"
                    val shopName = doc.getString("shopName") ?: "Unknown Shop"
                    val shopLocation = doc.getString("address") ?: "No Address"
                    val price = doc.getDouble("price") ?: 0.0
                    val ratings = doc.getDouble("ratings")?.toFloat() ?: 0f

                    Buyer(name = name, shopName = shopName, shopLocation = shopLocation, price = price, ratings = ratings)
                }

                if (buyers.isNotEmpty()) {
                    val buyerAdapter = BuyerAdapter(buyers) { buyer ->
                        Toast.makeText(this, "Request sent to ${buyer.name}", Toast.LENGTH_SHORT).show()
                    }
                    buyersRecyclerView.adapter = buyerAdapter
                } else {
                    Toast.makeText(this, "No buyers found.", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error fetching buyers: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // Function to display market prices in RecyclerView
    private fun displayMarketPrices(
        products: List<MarketPrice>,
        selectedProductName: String,
        selectedProductDescription: String,
        selectedProductQuantity: Int,
        buyerId: String // Added buyerId parameter
    ) {
        val adapter = MarketPriceAdapter(
            products,
            selectedProductName,
            selectedProductDescription,
            selectedProductQuantity,
            buyerId // Pass the buyerId to the adapter
        )
        pricesRecyclerView.adapter = adapter
    }

    // Handle back button behavior
    override fun onBackPressed() {
        if (searchEditText.text.isNotEmpty()) {
            searchEditText.text.clear() // Clear the search bar
            fetchMarketPrices("", "", 0) // Reload all products
        } else {
            super.onBackPressed() // Close the activity
        }
    }
}
