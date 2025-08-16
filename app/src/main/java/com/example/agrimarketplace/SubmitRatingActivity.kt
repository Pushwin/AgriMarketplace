package com.example.agrimarketplace

import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SubmitRatingActivity : AppCompatActivity() {

    private lateinit var ratingBar: RatingBar
    private lateinit var reviewEditText: EditText
    private lateinit var submitButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_submit_rating)

        ratingBar = findViewById(R.id.ratingBar)
        reviewEditText = findViewById(R.id.reviewEditText)
        submitButton = findViewById(R.id.submitButton)

        // Get buyerId and productName from intent
        val buyerId = intent.getStringExtra("buyerId")
        val productName = intent.getStringExtra("productName")
        val sellerId = FirebaseAuth.getInstance().currentUser?.uid

        Log.d("SubmitRatingActivity", "Buyer ID received: $buyerId, Product Name: $productName")

        submitButton.setOnClickListener {
            val rating = ratingBar.rating
            val review = reviewEditText.text.toString().trim()

            if (rating > 0 && review.isNotEmpty() && buyerId != null && sellerId != null && productName != null) {
                val reviewData = hashMapOf(
                    "buyerId" to buyerId,
                    "sellerId" to sellerId,
                    "rating" to rating,
                    "review" to review,
                    "productName" to productName // Ensure productName is included
                )

                // Save review data to Firestore
                FirebaseFirestore.getInstance().collection("ratingsAndReviews")
                    .add(reviewData)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Review submitted!", Toast.LENGTH_SHORT).show()
                        finish() // Close the activity after submitting the review
                    }
                    .addOnFailureListener { e ->
                        Log.e("SubmitRatingActivity", "Error submitting review: ${e.message}")
                        Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            } else {
                Toast.makeText(this, "Please provide a rating and review.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
