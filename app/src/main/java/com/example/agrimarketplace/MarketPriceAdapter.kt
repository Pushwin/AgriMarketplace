package com.example.agrimarketplace

import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class MarketPriceAdapter(
    private val marketPrices: List<MarketPrice>,
    private val selectedProductName: String,
    private val selectedProductDescription: String,
    private val selectedProductQuantity: Int,
    private val sellerId: String
) : RecyclerView.Adapter<MarketPriceAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val productName: TextView = itemView.findViewById(R.id.productName)
        val price: TextView = itemView.findViewById(R.id.price)
        val buyerName: TextView = itemView.findViewById(R.id.buyerName)
        val shopName: TextView = itemView.findViewById(R.id.shopName)
        val address: TextView = itemView.findViewById(R.id.address)
        val buyerRatingBar: RatingBar = itemView.findViewById(R.id.buyerRatingBar)
        val requestButton: Button = itemView.findViewById(R.id.requestButton)
        val reviewsButton: Button = itemView.findViewById(R.id.reviewsButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_market_price, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val marketPrice = marketPrices[position]

        holder.productName.text = marketPrice.productName
        holder.price.text = "₹${marketPrice.price}"
        holder.buyerName.text = marketPrice.buyerName
        holder.shopName.text = marketPrice.shopName
        holder.address.text = marketPrice.address

        // Fetch average rating
        FirebaseFirestore.getInstance().collection("ratingsAndReviews")
            .whereEqualTo("buyerId", marketPrice.buyerId)
            .whereEqualTo("productName", marketPrice.productName)
            .get()
            .addOnSuccessListener { snapshot ->
                val ratings = snapshot.documents.mapNotNull { it.getDouble("rating") }
                val averageRating = if (ratings.isNotEmpty()) ratings.average() else 0.0
                holder.buyerRatingBar.rating = averageRating.toFloat()
            }
            .addOnFailureListener {
                holder.buyerRatingBar.rating = 0.0f
            }

        // Navigate to RatingsReviewsActivity
        holder.reviewsButton.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, RatingsReviewsActivity::class.java)
            intent.putExtra("productName", marketPrice.productName)
            intent.putExtra("buyerId", marketPrice.buyerId)// Pass productName to the activity
            Log.d("MarketPriceAdapter", "Navigating to reviews for product: ${marketPrice.productName}")
            context.startActivity(intent)
        }

        // Handle request button click
        holder.requestButton.setOnClickListener {
            val buyerId = marketPrice.buyerId
            if (buyerId.isNotEmpty() && sellerId.isNotEmpty()) {
                val requestData = hashMapOf(
                    "buyerId" to buyerId,
                    "price" to marketPrice.price,
                    "productName" to selectedProductName,
                    "description" to selectedProductDescription,
                    "quantity" to selectedProductQuantity,
                    "sellerId" to sellerId,
                    "status" to "Pending"
                )
                FirebaseFirestore.getInstance().collection("requests")
                    .add(requestData)
                    .addOnSuccessListener {
                        Toast.makeText(holder.itemView.context, "Request sent successfully!", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(holder.itemView.context, "Failed to send request: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            } else {
                Toast.makeText(holder.itemView.context, "Invalid buyer or seller ID.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun getItemCount(): Int = marketPrices.size
}
