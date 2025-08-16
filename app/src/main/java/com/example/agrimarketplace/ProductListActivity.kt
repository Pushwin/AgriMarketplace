package com.example.agrimarketplace

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ProductListActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: ProductAdapter
    private val productList: MutableList<Product> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_list)

        db = FirebaseFirestore.getInstance()

        val productListView: ListView = findViewById(R.id.productListView)
        val viewCartButton: Button = findViewById(R.id.viewCartButton)
        val emptyTextView: TextView = findViewById(R.id.emptyTextView)

        // Initialize the adapter with "Search Buyers" handling
        adapter = ProductAdapter(
            this,
            productList,
            onSearchBuyersClick = { product -> openSellerDashboardForProduct(product) }
        )
        productListView.adapter = adapter

        // Load seller's products from Firestore
        loadProductsFromFirestore(emptyTextView)

        // Navigate to the CartActivity
        viewCartButton.setOnClickListener {
            val intent = Intent(this, CartActivity::class.java)
            startActivity(intent)
        }

        // Handle long press to delete a product
        productListView.setOnItemLongClickListener { _, _, position, _ ->
            val product = productList[position]
            showDeleteConfirmationDialog(product, position)
            true
        }
    }

    private fun loadProductsFromFirestore(emptyTextView: TextView) {
        val sellerId = FirebaseAuth.getInstance().currentUser?.uid
        if (sellerId != null) {
            db.collection("products")
                .whereEqualTo("sellerId", sellerId)
                .get()
                .addOnSuccessListener { result ->
                    if (result.isEmpty) {
                        emptyTextView.visibility = View.VISIBLE
                    } else {
                        emptyTextView.visibility = View.GONE
                        productList.clear()
                        for (document in result) {
                            val product = Product(
                                id = document.id,
                                name = document.getString("name") ?: "Unknown Product",
                                description = document.getString("description") ?: "No description",
                                quantity = (document.getLong("quantity") ?: 0L).toInt(),
                                sellerId = sellerId,
                                buyerName = "Unknown Buyer",
                                shopName = "Unknown Shop",
                                address = "No Address",
                                price = 0.0
                            )
                            productList.add(product)
                        }
                        updateProductListUI()
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to load products: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        } else {
            Toast.makeText(this, "Seller ID is null. Please log in.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateProductListUI() {
        adapter.notifyDataSetChanged()
    }

    private fun showDeleteConfirmationDialog(product: Product, position: Int) {
        AlertDialog.Builder(this)
            .setTitle("Delete Product")
            .setMessage("Are you sure you want to delete ${product.name}?")
            .setPositiveButton("Yes") { _, _ -> deleteProduct(product, position) }
            .setNegativeButton("No", null)
            .show()
    }

    private fun deleteProduct(product: Product, position: Int) {
        db.collection("products").document(product.id)
            .delete()
            .addOnSuccessListener {
                productList.removeAt(position)
                updateProductListUI()
                Toast.makeText(this, "${product.name} deleted successfully.", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to delete ${product.name}.", Toast.LENGTH_SHORT).show()
            }
    }

    // Open SellerDashboardActivity filtered by product name
    private fun openSellerDashboardForProduct(product: Product) {
        val intent = Intent(this, SellerDashboardActivity::class.java)
        intent.putExtra("product_name", product.name) // Pass product name
        intent.putExtra("product_description", product.description) // Pass description
        intent.putExtra("product_quantity", product.quantity) // Pass quantity
        startActivity(intent)
    }

    // Custom Adapter for ListView
    private inner class ProductAdapter(
        context: Context,
        private val products: MutableList<Product>,
        private val onSearchBuyersClick: (Product) -> Unit // Lambda for "Search Buyers" click
    ) : ArrayAdapter<Product>(context, 0, products) {

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            var view = convertView
            if (view == null) {
                view = layoutInflater.inflate(R.layout.item_product, parent, false)
            }

            val product = products[position]

            val productNameTextView: TextView = view!!.findViewById(R.id.productName)
            val productDescriptionTextView: TextView = view.findViewById(R.id.productDescription)
            val searchBuyersButton: Button = view.findViewById(R.id.searchBuyersButton)

            productNameTextView.text = product.name
            productDescriptionTextView.text = product.description

            // Handle "Search Buyers" button click
            searchBuyersButton.setOnClickListener { onSearchBuyersClick(product) }

            return view
        }
    }
}
