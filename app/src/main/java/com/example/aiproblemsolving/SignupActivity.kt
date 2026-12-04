
package com.example.aiproblemsolving

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.database.FirebaseDatabase

class SignupActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        auth = FirebaseAuth.getInstance()

        val etName = findViewById<EditText>(R.id.etName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPassword)

        val btnSignup = findViewById<Button>(R.id.btnSignup)
        val tvGoLogin = findViewById<TextView>(R.id.tvGoLogin)

        btnSignup.setOnClickListener {

            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()
            val confirmPassword = etConfirmPassword.text.toString()

            if (name.isEmpty() || email.isEmpty() ||
                password.isEmpty() || confirmPassword.isEmpty()
            ) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                etPassword.error = "Minimum 6 characters required"
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                etConfirmPassword.error = "Passwords do not match"
                return@setOnClickListener
            }

            btnSignup.isEnabled = false

            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener { task ->

                    if (task.isSuccessful) {

                        val user = auth.currentUser

                        if (user == null) {
                            btnSignup.isEnabled = true
                            Toast.makeText(
                                this,
                                "Account created, but user not found",
                                Toast.LENGTH_LONG
                            ).show()
                            return@addOnCompleteListener
                        }

                        val uid = user.uid

                        val profile = UserProfileChangeRequest.Builder()
                            .setDisplayName(name)
                            .build()

                        user.updateProfile(profile)
                            .addOnCompleteListener { profileTask ->

                                if (profileTask.isSuccessful) {

                                    // Save separate profile for this Firebase user
                                    val prefs = getSharedPreferences(
                                        "profile_data_$uid",
                                        MODE_PRIVATE
                                    )

                                    prefs.edit()
                                        .putString("name", name)
                                        .putString("email", email)
                                        .apply()

                                    // Save profile in Firebase Database
                                    val userData = hashMapOf(
                                        "uid" to uid,
                                        "name" to name,
                                        "email" to email
                                    )

                                    FirebaseDatabase.getInstance().reference
                                        .child("users")
                                        .child(uid)
                                        .updateChildren(userData as Map<String, Any>)
                                        .addOnFailureListener {
                                            Toast.makeText(
                                                this,
                                                "Profile saved locally. Database sync failed.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }

                                    Toast.makeText(
                                        this,
                                        "Account created successfully",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    val intent = Intent(
                                        this,
                                        MainActivity::class.java
                                    )

                                    intent.flags =
                                        Intent.FLAG_ACTIVITY_NEW_TASK or
                                                Intent.FLAG_ACTIVITY_CLEAR_TASK

                                    startActivity(intent)
                                    finish()

                                } else {

                                    // Profile update failed, but account exists
                                    btnSignup.isEnabled = true

                                    Toast.makeText(
                                        this,
                                        "Account created, but name update failed: ${profileTask.exception?.localizedMessage}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }

                    } else {

                        btnSignup.isEnabled = true

                        Toast.makeText(
                            this,
                            task.exception?.localizedMessage ?: "Signup failed",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }

        tvGoLogin.setOnClickListener {
            finish()
        }
    }
}