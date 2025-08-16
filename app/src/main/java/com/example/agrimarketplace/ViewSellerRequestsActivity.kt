package com.example.agrimarketplace

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ViewSellerRequestsActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private val requestList = mutableListOf<Request>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_seller_requests)

        // Link RecyclerView from the layout
        recyclerView = findViewById(R.id.requestsRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Create and set adapter
        val adapter = RequestsAdapter(
            requestList,
            onAccept = { request -> updateRequestStatus(request, "Accepted") },
            onReject = { request -> updateRequestStatus(request, "Rejected") }
        )
        recyclerView.adapter = adapter

        // Fetch requests data from Firestore
        fetchRequests(adapter)
    }

    private fun fetchRequests(adapter: RequestsAdapter) {
        val sellerId = FirebaseAuth.getInstance().currentUser?.uid
        if (sellerId == null) {
            Toast.makeText(this, "User not logged in. Please log in.", Toast.LENGTH_SHORT).show()
            Log.e("ViewSellerRequests", "Seller ID is null. User must log in.")
            return
        }

        FirebaseFirestore.getInstance().collection("requests")
            .whereEqualTo("sellerId", sellerId) // Fetch requests for this seller
            .get()
            .addOnSuccessListener { querySnapshot ->
                Log.d("ViewSellerRequests", "Query snapshot size: ${querySnapshot.size()}")

                if (querySnapshot.isEmpty) {
                    Toast.makeText(this, "No requests found.", Toast.LENGTH_SHORT).show()
                    Log.w("ViewSellerRequests", "No requests found for sellerId: $sellerId")
                    return@addOnSuccessListener
                }

                // Clear and populate the request list
                requestList.clear()
                querySnapshot.documents.forEach { doc ->
                    val request = doc.toObject(Request::class.java)?.apply {
                        requestId = doc.id // Assign the document ID
                    }
                    if (request != null) {
                        Log.d("ViewSellerRequests", "Fetched request: $request")
                        requestList.add(request)
                    } else {
                        Log.w("ViewSellerRequests", "Invalid request document: ${doc.id}")
                    }
                }

                Log.d("FetchedRequests", "Requests: $requestList")

                // Notify the adapter of data changes
                adapter.notifyDataSetChanged()
                Log.d("ViewSellerRequests", "Requests loaded successfully: ${requestList.size}")
            }
            .addOnFailureListener { e ->
                Log.e("ViewSellerRequests", "Error fetching requests: ${e.message}")
                Toast.makeText(this, "Error fetching requests: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }


    private fun updateRequestStatus(request: Request, status: String) {
        FirebaseFirestore.getInstance().collection("requests").document(request.requestId)
            .update("status", status)
            .addOnSuccessListener {
                Toast.makeText(this, "Request $status successfully", Toast.LENGTH_SHORT).show()
                request.status = status
                recyclerView.adapter?.notifyDataSetChanged() // Notify the adapter after status update
                Log.d("ViewSellerRequests", "Request ${request.requestId} updated to $status")
            }
            .addOnFailureListener { e ->
                Log.e("ViewSellerRequests", "Error updating request: ${e.message}")
                Toast.makeText(this, "Error updating request: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
