
package com.example.aiproblemsolving

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // XML layout load
        setContentView(R.layout.activity_settings)

        supportActionBar?.title = "Settings"

        val btnClearHistory = findViewById<Button>(R.id.btnClearHistory)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        // Clear History
        btnClearHistory.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Clear History?")
                .setMessage("Are you sure you want to delete all saved conversations?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Clear") { _, _ ->

                    HistoryManager.clearHistory(this)

                    Toast.makeText(
                        this,
                        "All history has been cleared",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                .show()
        }

        // Logout
        btnLogout.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Yes, Logout") { _, _ ->

                    FirebaseAuth.getInstance().signOut()

                    val intent = Intent(this, SigninActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK

                    startActivity(intent)
                    finish()
                }
                .show()
        }
    }
}
