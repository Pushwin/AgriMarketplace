package com.example.agrimarketplace

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class RatingsReviewsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: RatingsReviewsAdapter
    private val ratingsReviewsList = mutableListOf<RatingReview>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ratings_reviews)

        recyclerView = findViewById(R.id.ratingsReviewsRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = RatingsReviewsAdapter(ratingsReviewsList)
        recyclerView.adapter = adapter

        // Get product name and buyer ID from intent
        val productName = intent.getStringExtra("productName")
        val buyerId = intent.getStringExtra("buyerId")

        if (productName == null || buyerId == null) {
            Toast.makeText(this, "Invalid data passed.", Toast.LENGTH_SHORT).show()
            return
        }

        Log.d("RatingsReviewsActivity", "Product Name: $productName, Buyer ID: $buyerId")

        // Fetch reviews for the selected product and buyer
        fetchRatingsAndReviews(productName, buyerId)
    }

    private fun fetchRatingsAndReviews(productName: String, buyerId: String) {
        val db = FirebaseFirestore.getInstance()

        db.collection("ratingsAndReviews")
            .whereEqualTo("productName", productName) // Filter by product name
            .whereEqualTo("buyerId", buyerId) // Filter by buyer ID
            .get()
            .addOnSuccessListener { querySnapshot ->
                ratingsReviewsList.clear()

                for (document in querySnapshot) {
                    val rating = document.getDouble("rating") ?: 0.0
                    val review = document.getString("review") ?: "No Review"
                    val sellerId = document.getString("sellerId") ?: "Unknown Seller ID"

                    ratingsReviewsList.add(RatingReview(rating, review, sellerId))
                }

                if (ratingsReviewsList.isEmpty()) {
                    Toast.makeText(this, "No reviews available for this buyer and product.", Toast.LENGTH_SHORT).show()
                }

                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener { exception ->
                Log.e("RatingsReviewsActivity", "Error fetching ratings and reviews: ${exception.message}")
                Toast.makeText(this, "Failed to load ratings and reviews.", Toast.LENGTH_SHORT).show()
            }
    }
}
