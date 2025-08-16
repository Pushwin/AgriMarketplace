package com.example.agrimarketplace

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import android.util.Log
import com.google.firebase.firestore.SetOptions


class BuyerProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buyer_profile) // You need to create this XML layout file

        val nameEditText: EditText = findViewById(R.id.nameEditText)
        val shopNameEditText: EditText = findViewById(R.id.shopNameEditText)
        val addressEditText: EditText = findViewById(R.id.addressEditText)
        val saveButton: Button = findViewById(R.id.saveButton)

        saveButton.setOnClickListener {
            val name = nameEditText.text.toString().trim()
            val shopName = shopNameEditText.text.toString().trim()
            val address = addressEditText.text.toString().trim()

            if (name.isNotEmpty() && shopName.isNotEmpty() && address.isNotEmpty()) {
                // Get the Buyer’s user ID (from Firebase Authentication)
                val buyerId = FirebaseAuth.getInstance().currentUser?.uid

                // Save the details to Firestore
                val buyerData = hashMapOf(
                    "name" to name,
                    "shopName" to shopName,
                    "address" to address
                )

                Log.d("FirestoreData", "Data to save: $buyerData")
                // Save Buyer details in Firestore under "users" collection
                val db = FirebaseFirestore.getInstance()
                db.collection("users").document(buyerId!!).set(buyerData, SetOptions.merge())
                    .addOnSuccessListener {
                        Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                        // Redirect to the Market Price Update Activity or anywhere else
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Failed to update profile: ${it.message}", Toast.LENGTH_SHORT).show()
                    }

            } else {
                Toast.makeText(this, "Please fill in all the fields.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
