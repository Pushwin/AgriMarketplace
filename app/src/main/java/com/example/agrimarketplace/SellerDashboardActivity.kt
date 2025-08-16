package com.example.agrimarketplace

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SellerDashboardActivity : AppCompatActivity() {

    private lateinit var marketPricesRecyclerView: RecyclerView
    private lateinit var searchEditText: EditText
    private lateinit var searchButton: Button
    private lateinit var clearSearchButton: Button
    private val db = FirebaseFirestore.getInstance()
    private var productList: List<MarketPrice> = listOf()

    // Variables to hold product details
    private lateinit var selectedProductName: String
    private lateinit var selectedProductDescription: String
    private var selectedProductQuantity: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_seller_dashboard)

        // Get product details from intent
        selectedProductName = intent.getStringExtra("product_name") ?: ""
        selectedProductDescription = intent.getStringExtra("product_description") ?: ""
        selectedProductQuantity = intent.getIntExtra("product_quantity", 0)

        // Initialize RecyclerView
        marketPricesRecyclerView = findViewById(R.id.marketPricesRecyclerView)
        marketPricesRecyclerView.layoutManager = LinearLayoutManager(this)

        // Initialize search components
        searchEditText = findViewById(R.id.searchEditText)
        searchButton = findViewById(R.id.searchButton)
        clearSearchButton = findViewById(R.id.clearSearchButton)

        // Fetch and display market prices
        fetchMarketPricesForSeller()

        // Search functionality
        searchButton.setOnClickListener {
            val searchQuery = searchEditText.text.toString().trim()
            if (searchQuery.isNotEmpty()) {
                filterProductsBySearch(searchQuery)
            } else {
                Toast.makeText(this, "Please enter a product name to search.", Toast.LENGTH_SHORT).show()
            }
        }

        clearSearchButton.setOnClickListener {
            searchEditText.text.clear()
            fetchMarketPricesForSeller()
        }

        // Navigation buttons
        findViewById<Button>(R.id.addProductButton).setOnClickListener {
            startActivity(Intent(this, AddProductActivity::class.java))
        }

        findViewById<Button>(R.id.viewProductsButton).setOnClickListener {
            startActivity(Intent(this, ProductListActivity::class.java))
        }

        findViewById<Button>(R.id.viewRequestsButton).setOnClickListener {
            startActivity(Intent(this, ViewSellerRequestsActivity::class.java))
        }
    }

    private fun fetchMarketPricesForSeller() {
        val productNameFilter = intent.getStringExtra("product_name")

        db.collection("marketPrices")
            .get()
            .addOnSuccessListener { querySnapshot ->
                val products = querySnapshot.documents.mapNotNull { doc ->
                    val productName = doc.getString("productName") ?: return@mapNotNull null
                    val price = doc.getDouble("price") ?: 0.0
                    val buyerName = doc.getString("buyerName") ?: "Unknown Buyer"
                    val shopName = doc.getString("shopName") ?: "Unknown Shop"
                    val address = doc.getString("address") ?: "Unknown Address"
                    val averageRating = doc.getDouble("averageRating") ?: 0.0
                    val buyerId = doc.getString("buyerId") ?: ""

                    if (productNameFilter != null && productName != productNameFilter) return@mapNotNull null

                    MarketPrice(
                        productName = productName,
                        price = price,
                        buyerName = buyerName,
                        shopName = shopName,
                        address = address,
                        buyerId = buyerId,
                        averageRating = averageRating,
                        sellerId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
                    )
                }

                if (products.isNotEmpty()) {
                    productList = products
                    val sellerId = FirebaseAuth.getInstance().currentUser?.uid ?: "Unknown Seller"
                    displayMarketPrices(products, sellerId)
                } else {
                    Toast.makeText(this, "No buyers available for this product.", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error fetching market prices: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun filterProductsBySearch(query: String) {
        val filteredProducts = productList.filter {
            it.productName.contains(query, ignoreCase = true)
        }

        if (filteredProducts.isEmpty()) {
            Toast.makeText(this, "No products found for '$query'", Toast.LENGTH_SHORT).show()
        }

        val sellerId = FirebaseAuth.getInstance().currentUser?.uid ?: "Unknown Seller"
        displayMarketPrices(filteredProducts, sellerId)
    }

    private fun displayMarketPrices(products: List<MarketPrice>, sellerId: String) {
        val adapter = MarketPriceAdapter(
            products,
            selectedProductName,
            selectedProductDescription,
            selectedProductQuantity,
            sellerId
        )
        marketPricesRecyclerView.adapter = adapter
    }
}
