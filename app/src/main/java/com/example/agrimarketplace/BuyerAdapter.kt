package com.example.agrimarketplace

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.agrimarketplace.R

// Adapter for displaying buyer details in the RecyclerView
class BuyerAdapter(
    private val buyerList: List<Buyer>,
    private val onSendRequest: (Buyer) -> Unit // Callback for Send Request button click
) : RecyclerView.Adapter<BuyerAdapter.BuyerViewHolder>() {

    // ViewHolder for buyer item views
    class BuyerViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val buyerName: TextView = itemView.findViewById(R.id.buyerNameTextView)
        val price: TextView = itemView.findViewById(R.id.priceTextView)
        val location: TextView = itemView.findViewById(R.id.locationTextView)
        val ratings: RatingBar = itemView.findViewById(R.id.ratingBar)
        val sendRequestButton: Button = itemView.findViewById(R.id.sendRequestButton)
    }

    // Creates a new view holder for buyer items
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BuyerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.buyer_item, parent, false)
        return BuyerViewHolder(view)
    }

    // Binds buyer data to the views
    override fun onBindViewHolder(holder: BuyerViewHolder, position: Int) {
        val buyer = buyerList[position]

        // Set the buyer's information to the respective views
        holder.buyerName.text = buyer.name // Display buyer's name
        holder.price.text = "Price: ₹${buyer.price}" // Display the price
        holder.location.text = "Location: ${buyer.shopLocation}" // Display shop location
        holder.ratings.rating = buyer.ratings // Set ratings in RatingBar

        // Handle Send Request button click
        holder.sendRequestButton.setOnClickListener {
            onSendRequest(buyer) // Trigger the callback when the button is clicked
        }
    }

    // Returns the total number of buyers
    override fun getItemCount(): Int = buyerList.size
}
