package com.example.agrimarketplace

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class BuyerDashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buyer_dashboard)

        // Handle button clicks for navigating to different activities
        val updateProfileButton: Button = findViewById(R.id.updateProfileButton)
        updateProfileButton.setOnClickListener {
            val intent = Intent(this, BuyerProfileActivity::class.java)
            startActivity(intent) // Navigate to BuyerProfileActivity
        }

        val updateMarketPriceButton: Button = findViewById(R.id.updateMarketPriceButton)
        updateMarketPriceButton.setOnClickListener {
            val intent = Intent(this, UpdateMarketPricesActivity::class.java)
            startActivity(intent) // Navigate to UpdateMarketPricesActivity
        }

        val viewRequestsButton: Button = findViewById(R.id.viewRequestsButton)
        viewRequestsButton.setOnClickListener {
            val intent = Intent(this, BuyerRequestsActivity::class.java)
            startActivity(intent) // Navigate to BuyerRequestsActivity
        }

        // Remove or comment out this entire block
// Fetch buyer's requests from Firestore
// val buyerId = FirebaseAuth.getInstance().currentUser?.uid

// if (buyerId != null) {
//     fetchBuyerRequests(buyerId)
// } else {
//     Toast.makeText(this, "No buyer found, please login", Toast.LENGTH_SHORT).show()
// }

    }

    private fun fetchBuyerRequests(buyerId: String) {
        val db = FirebaseFirestore.getInstance()

        // Fetch requests where buyerId matches
        db.collection("requests").whereEqualTo("buyerId", buyerId).get()
            .addOnSuccessListener { snapshot ->
                val requests = snapshot.documents.mapNotNull { doc ->
                    val product = doc.getString("product")
                    val status = doc.getString("status")
                    if (product != null && status != null) {
                        Request(product, status) // Create Request object
                    } else {
                        null
                    }
                }

                // Display requests in RecyclerView
                setupRequestsRecyclerView(requests)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error fetching requests: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun setupRequestsRecyclerView(requests: List<Request>) {
        val requestsRecyclerView: RecyclerView = findViewById(R.id.requestsRecyclerView)
        requestsRecyclerView.layoutManager = LinearLayoutManager(this)

        // Pass the onAccept and onReject callback functions to the adapter
        val requestsAdapter = RequestsAdapter(
            requestList = requests,
            onAccept = { request ->
                // Handle accept action, for example:
                updateRequestStatus(request, "Accepted")
            },
            onReject = { request ->
                // Handle reject action, for example:
                updateRequestStatus(request, "Rejected")
            }
        )
        requestsRecyclerView.adapter = requestsAdapter
    }

    private fun updateRequestStatus(request: Request, status: String) {
        val db = FirebaseFirestore.getInstance()
        db.collection("requests").document(request.requestId)
            .update("status", status)
            .addOnSuccessListener {
                // Update status successfully
                Toast.makeText(this, "Request $status", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                // Handle failure
                Toast.makeText(this, "Error updating request: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
