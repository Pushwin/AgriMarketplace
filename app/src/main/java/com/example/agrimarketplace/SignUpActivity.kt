package com.example.agrimarketplace

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SignUpActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up)

        // Initialize Firebase Auth and Firestore
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val emailEditText: EditText = findViewById(R.id.emailEditText)
        val passwordEditText: EditText = findViewById(R.id.passwordEditText)
        val buyerRadioButton: RadioButton = findViewById(R.id.buyerRadioButton)
        val sellerRadioButton: RadioButton = findViewById(R.id.sellerRadioButton)
        val signUpButton: Button = findViewById(R.id.signUpButton)
        val loginButton: Button = findViewById(R.id.loginButton)

        signUpButton.setOnClickListener {
            val email = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()
            val userType = when {
                buyerRadioButton.isChecked -> "buyer"
                sellerRadioButton.isChecked -> "seller"
                else -> null
            }

            // Input validation
            if (email.isEmpty()) {
                Toast.makeText(this, "Email must not be empty.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Please enter a valid email address.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                Toast.makeText(this, "Password must not be empty.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (password.length < 6) {
                Toast.makeText(this, "Password must be at least 6 characters long.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (userType == null) {
                Toast.makeText(this, "Please select a user role.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Sign up using Firebase Authentication
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val userId = auth.currentUser?.uid
                        if (userId != null) {
                            // Save user data to Firestore
                            val userData = hashMapOf(
                                "email" to email,
                                "userType" to userType,
                                "userId" to userId
                            )
                            db.collection("users").document(userId)
                                .set(userData)
                                .addOnSuccessListener {
                                    Log.d("SignUpActivity", "User data saved successfully to Firestore")
                                    Toast.makeText(this, "Sign-up successful!", Toast.LENGTH_SHORT).show()
                                    // Navigate to LoginActivity
                                    val intent = Intent(this, LoginActivity::class.java)
                                    startActivity(intent)
                                    finish()
                                }
                                .addOnFailureListener { e ->
                                    Log.e("SignUpActivity", "Error saving user data: ${e.message}")
                                    Toast.makeText(this, "Error saving user data: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                        } else {
                            Toast.makeText(this, "User ID is null. Please try again.", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Log.e("SignUpActivity", "Sign-up failed: ${task.exception?.message}")
                        Toast.makeText(this, "Sign-up failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                    }
                }
        }

        loginButton.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }
    }
}
