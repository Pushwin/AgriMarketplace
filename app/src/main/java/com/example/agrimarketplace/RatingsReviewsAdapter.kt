package com.example.agrimarketplace

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.agrimarketplace.RatingsReviewsAdapter


// Data class for reviews
data class RatingReview(
    val rating: Double,
    val review: String,
    val sellerId: String
)

// Adapter class for displaying ratings and reviews
class RatingsReviewsAdapter(
    private val ratingsReviewsList: List<RatingReview>
) : RecyclerView.Adapter<RatingsReviewsAdapter.ViewHolder>() {

    // ViewHolder for each item in the RecyclerView
    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ratingBar: RatingBar = itemView.findViewById(R.id.ratingBar)
        val reviewTextView: TextView = itemView.findViewById(R.id.reviewTextView)
        val sellerIdTextView: TextView = itemView.findViewById(R.id.sellerIdTextView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_rating_review, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val ratingReview = ratingsReviewsList[position]
        holder.ratingBar.rating = ratingReview.rating.toFloat()
        holder.reviewTextView.text = "Review: ${ratingReview.review}"
        holder.sellerIdTextView.text = "Seller ID: ${ratingReview.sellerId}"
    }

    override fun getItemCount(): Int = ratingsReviewsList.size
}
