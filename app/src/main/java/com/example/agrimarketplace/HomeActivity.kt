package com.example.agrimarketplace

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class HomeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // Link buttons to Kotlin code
        val buyerButton: Button = findViewById(R.id.buyerButton)
        val sellerButton: Button = findViewById(R.id.sellerButton)

        // Buyer button click event
        buyerButton.setOnClickListener {
            val intent = Intent(this, ProductListActivity::class.java) // Navigate to product listing
            startActivity(intent)
        }

        // Seller button click event
        sellerButton.setOnClickListener {
            val intent = Intent(this, AddProductActivity::class.java) // Navigate to add product page
            startActivity(intent)
        }
    }
}
