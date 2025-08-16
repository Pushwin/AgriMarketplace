package com.example.agrimarketplace

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.util.Log
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth

// Adapter to bind Request data to RecyclerView
class RequestsAdapter(
    private val requestList: List<Request>, // List of requests to display
    private val onAccept: (Request) -> Unit, // Callback when Accept is clicked
    private val onReject: (Request) -> Unit // Callback when Reject is clicked
) : RecyclerView.Adapter<RequestsAdapter.RequestViewHolder>() {

    // ViewHolder to hold each request's views
    class RequestViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val productTextView: TextView = itemView.findViewById(R.id.productTextView)
        val quantityTextView: TextView = itemView.findViewById(R.id.quantityTextView)
        val priceTextView: TextView = itemView.findViewById(R.id.priceTextView)
        val descriptionTextView: TextView = itemView.findViewById(R.id.descriptionTextView)
        val statusTextView: TextView = itemView.findViewById(R.id.statusTextView)
        val acceptButton: Button = itemView.findViewById(R.id.acceptButton)
        val rejectButton: Button = itemView.findViewById(R.id.rejectButton)
        val rateBuyerButton: Button = itemView.findViewById(R.id.rateBuyerButton) // New button
    }

    // Creates new ViewHolder instance and inflates the item layout
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_request, parent, false)
        return RequestViewHolder(view)
    }

    // Binds data to the views in each item
    override fun onBindViewHolder(holder: RequestViewHolder, position: Int) {
        val request = requestList[position]

        // Set the text for each view based on the request data
        holder.productTextView.text = "Product: ${request.productName}"
        holder.quantityTextView.text = "Quantity: ${request.quantity}"
        holder.priceTextView.text = "Price: ₹${request.price}"
        holder.descriptionTextView.text = "Description: ${request.description}"
        holder.statusTextView.text = "Status: ${request.status}"

        // Log the product name before passing it
        Log.d("RequestsAdapter", "Product Name before passing: ${request.productName}")

        // Get the current user's ID
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

        // Show Accept and Reject buttons for Buyer
        if (currentUserId != null && currentUserId != request.sellerId) {
            // Buyer side: Show Accept and Reject buttons
            holder.acceptButton.visibility = View.VISIBLE
            holder.rejectButton.visibility = View.VISIBLE
            holder.rateBuyerButton.visibility = View.GONE

            // Handle the Accept button click
            holder.acceptButton.setOnClickListener {
                onAccept(request) // Call the onAccept callback
            }

            // Handle the Reject button click
            holder.rejectButton.setOnClickListener {
                onReject(request) // Call the onReject callback
            }
        } else {
            // Seller side: Show Rate Buyer button
            holder.acceptButton.visibility = View.GONE
            holder.rejectButton.visibility = View.GONE
            holder.rateBuyerButton.visibility = View.VISIBLE

            // Handle Rate Buyer button click
            holder.rateBuyerButton.setOnClickListener {
                val intent = Intent(holder.itemView.context, SubmitRatingActivity::class.java)
                intent.putExtra("buyerId", request.buyerId) // Pass buyer ID
                intent.putExtra("productName", request.productName) // Pass productName
                holder.itemView.context.startActivity(intent)
            }
        }

        // Hide Accept/Reject buttons for non-pending requests
        if (request.status != "Pending") {
            holder.acceptButton.isEnabled = false
            holder.rejectButton.isEnabled = false
        }
    }

    // Returns the size of the dataset
    override fun getItemCount(): Int = requestList.size
}
