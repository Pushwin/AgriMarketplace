package com.example.agrimarketplace

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class BuyerRequestsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buyer_requests)

        val recyclerView: RecyclerView = findViewById(R.id.requestsRecyclerView)
        val buyerId = FirebaseAuth.getInstance().currentUser?.uid

        // Log the buyerId for debugging
        Log.d("BuyerRequestsActivity", "Buyer ID: $buyerId")

        if (buyerId == null) {
            Toast.makeText(this, "User not authenticated.", Toast.LENGTH_SHORT).show()
            Log.e("BuyerRequestsActivity", "Buyer ID is null. Query aborted.")
            return
        }

        // Fetch buyer requests from Firestore
        fetchBuyerRequests(buyerId, recyclerView)
    }

    /**
     * Fetches requests from Firestore where buyerId matches the logged-in user.
     */
    private fun fetchBuyerRequests(buyerId: String, recyclerView: RecyclerView) {
        FirebaseFirestore.getInstance().collection("requests")
            .whereEqualTo("buyerId", buyerId)
            .get()
            .addOnSuccessListener { querySnapshot ->
                Log.d("BuyerRequestsActivity", "Query snapshot size: ${querySnapshot.size()}")

                if (querySnapshot.isEmpty) {
                    Toast.makeText(this, "No requests found.", Toast.LENGTH_SHORT).show()
                    Log.w("BuyerRequestsActivity", "No documents matching buyerId: $buyerId")
                } else {
                    // Log the documents' data for debugging
                    querySnapshot.documents.forEach { doc ->
                        Log.d("BuyerRequestsActivity", "Document ID: ${doc.id}, Data: ${doc.data}")
                    }

                    // Convert documents to Request objects
                    val requests = querySnapshot.documents.mapNotNull { doc ->
                        val request = doc.toObject(Request::class.java)?.apply {
                            requestId = doc.id // Assign Firestore document ID to the request
                        }
                        request
                    }

                    Log.d("BuyerRequestsActivity", "Requests for Adapter: $requests")

                    // Set up the RecyclerView with the RequestsAdapter
                    setupRequestsRecyclerView(requests, recyclerView)
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error fetching requests: ${e.message}", Toast.LENGTH_SHORT).show()
                Log.e("BuyerRequestsActivity", "Error fetching requests", e)
            }
    }

    /**
     * Sets up the RecyclerView with a RequestsAdapter to display buyer requests.
     */
    private fun setupRequestsRecyclerView(requests: List<Request>, recyclerView: RecyclerView) {
        val adapter = RequestsAdapter(
            requestList = requests,
            onAccept = { request ->
                Log.d("Adapter", "Accepted: $request")
                updateRequestStatus(request, "Accepted") // Implement acceptance logic
            },
            onReject = { request ->
                Log.d("Adapter", "Rejected: $request")
                updateRequestStatus(request, "Rejected") // Implement rejection logic
            }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    /**
     * Updates the status of a specific request in Firestore.
     */
    private fun updateRequestStatus(request: Request, status: String) {
        FirebaseFirestore.getInstance().collection("requests").document(request.requestId)
            .update("status", status)
            .addOnSuccessListener {
                Toast.makeText(this, "Request $status successfully", Toast.LENGTH_SHORT).show()
                Log.d("BuyerRequestsActivity", "Request ${request.requestId} updated to $status")
            }
            .addOnFailureListener { e ->
                Log.e("BuyerRequestsActivity", "Error updating request: ${e.message}")
                Toast.makeText(this, "Error updating request: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
