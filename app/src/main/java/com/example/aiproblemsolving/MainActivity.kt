
package com.example.aiproblemsolving

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

class MainActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.e("APP_CHECK_TEST", "MAIN ACTIVITY STARTED")

        FirebaseApp.initializeApp(this)

        Firebase.appCheck.installAppCheckProviderFactory(
            DebugAppCheckProviderFactory.getInstance()
        )

        Log.e("APP_CHECK_TEST", "APP CHECK PROVIDER INSTALLED")

        FirebaseAppCheck.getInstance()
            .getAppCheckToken(false)
            .addOnSuccessListener {
                Log.e("APP_CHECK_TEST", "TOKEN GENERATED SUCCESSFULLY")
            }
            .addOnFailureListener { error ->
                Log.e(
                    "APP_CHECK_TEST",
                    "TOKEN ERROR: ${error.message}",
                    error
                )
            }

        setContentView(R.layout.activity_main)

        Toast.makeText(
            this,
            "AI Problem Solver Started",
            Toast.LENGTH_SHORT
        ).show()

        val prefs = getSharedPreferences("profile_data", MODE_PRIVATE)

        val name = prefs.getString("name", "Learner")

        findViewById<TextView>(R.id.tvGreeting).text = "Hello $name"


        drawerLayout = findViewById(R.id.drawerLayout)
        navigationView = findViewById(R.id.navigationView)

        val btnMenu = findViewById<ImageButton>(R.id.btnMenu)
        val btnAskAi = findViewById<Button>(R.id.btnAskAi)
        val btnStudy = findViewById<Button>(R.id.btnStudy)
        val btnCoding = findViewById<Button>(R.id.btnCoding)
        val btnImage = findViewById<Button>(R.id.btnImage)

        btnMenu.setOnClickListener {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START)
            } else {
                drawerLayout.openDrawer(GravityCompat.START)
            }
        }

        btnAskAi.setOnClickListener {
            startActivity(Intent(this, ChatActivity::class.java))
        }

        btnStudy.setOnClickListener {
            startActivity(Intent(this, StudyActivity::class.java))
        }

        btnCoding.setOnClickListener {
            startActivity(Intent(this, CodingActivity::class.java))
        }

        btnImage.setOnClickListener {
            startActivity(Intent(this, ImageActivity::class.java))
        }

        navigationView.setNavigationItemSelectedListener { item ->

            when (item.itemId) {

                R.id.nav_home -> {
                    drawerLayout.closeDrawers()
                }

                R.id.nav_ai -> {
                    drawerLayout.closeDrawers()
                    startActivity(Intent(this, ChatActivity::class.java))
                }

                R.id.nav_history -> {
                    drawerLayout.closeDrawers()
                    startActivity(Intent(this, HistoryActivity::class.java))
                }

                R.id.nav_profile -> {
                    drawerLayout.closeDrawers()
                    startActivity(Intent(this, ProfileActivity::class.java))
                }

                R.id.nav_settings -> {
                    drawerLayout.closeDrawers()
                    startActivity(Intent(this, SettingsActivity::class.java))
                }

                R.id.nav_about -> {
                    drawerLayout.closeDrawers()
                    startActivity(Intent(this, AboutActivity::class.java))
                }
            }

            true
        }

        navigationView.setCheckedItem(R.id.nav_home)
    }
}
