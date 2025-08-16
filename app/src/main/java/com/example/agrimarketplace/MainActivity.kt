package com.example.agrimarketplace // Ensure this matches your app's package name

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize Firebase
        FirebaseApp.initializeApp(this)

        // Retrieve the FCM token
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("FCM", "Fetching FCM token failed", task.exception)
                return@addOnCompleteListener
            }

            // Get new FCM registration token
            val token = task.result
            Log.d("FCM", "FCM Token: $token") // This logs the token

            // Save the FCM token to Firestore
            val userId = FirebaseAuth.getInstance().currentUser?.uid // Get current user ID
            if (userId != null) {
                // Save the token in Firestore under the user's document
                FirebaseFirestore.getInstance().collection("users")
                    .document(userId)
                    .update("fcmToken", token)
                    .addOnSuccessListener {
                        Log.d("FCM", "FCM Token saved successfully")
                    }
                    .addOnFailureListener { e ->
                        Log.w("FCM", "Error saving FCM token", e)
                    }
            }
        }

        // Link the XML views to Kotlin code
        val signUpButton: Button = findViewById(R.id.signUpButton)
        val goToLoginButton: Button = findViewById(R.id.goToLoginButton)

        // Handle the Sign-Up button click
        signUpButton.setOnClickListener {
            val intent = Intent(this, SignUpActivity::class.java)
            startActivity(intent) // Navigate to the SignUpActivity
        }

        // Handle the Go to Login button click
        goToLoginButton.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent) // Navigate to the LoginActivity
        }
    }
}
