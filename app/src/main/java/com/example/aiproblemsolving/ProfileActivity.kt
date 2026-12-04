
package com.example.aiproblemsolving

import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage

class ProfileActivity : AppCompatActivity() {

    private lateinit var imgProfile: ImageView
    private lateinit var tvProfileName: TextView
    private lateinit var tvProfileEmail: TextView
    private lateinit var btnUploadPhoto: MaterialButton

    private val currentUser
        get() = FirebaseAuth.getInstance().currentUser

    private val prefs by lazy {
        val uid = currentUser?.uid ?: "guest"
        getSharedPreferences("profile_data_$uid", MODE_PRIVATE)
    }

    private var selectedImageUri: Uri? = null

    private val imagePicker =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                selectedImageUri = uri
                imgProfile.setImageURI(uri)
                btnUploadPhoto.isEnabled = true
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        imgProfile = findViewById(R.id.imgProfile)
        tvProfileName = findViewById(R.id.tvProfileName)
        tvProfileEmail = findViewById(R.id.tvProfileEmail)
        btnUploadPhoto = findViewById(R.id.btnUploadPhoto)

        val btnEditProfile = findViewById<Button>(R.id.btnEditProfile)
        val btnSettings = findViewById<Button>(R.id.btnSettings)
        val btnAbout = findViewById<Button>(R.id.btnAbout)

        if (currentUser == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadProfile()
        loadUploadedPhoto()

        imgProfile.setOnClickListener {
            imagePicker.launch("image/*")
        }

        btnUploadPhoto.setOnClickListener {
            uploadProfilePhoto()
        }

        btnEditProfile.setOnClickListener {
            showEditProfileDialog()
        }

        btnSettings.setOnClickListener {
            showSettingsDialog()
        }

        btnAbout.setOnClickListener {
            showAboutDialog()
        }
    }

    private fun loadProfile() {
        val user = currentUser ?: return

        tvProfileName.text = prefs.getString(
            "name",
            user.displayName ?: "Your Name"
        )

        tvProfileEmail.text = user.email ?: "your.email@example.com"
    }

    private fun loadUploadedPhoto() {
        val user = currentUser ?: return

        val photoUrl = prefs.getString("photo_url", null)

        if (!photoUrl.isNullOrEmpty()) {
            Glide.with(this)
                .load(photoUrl)
                .placeholder(android.R.drawable.ic_menu_myplaces)
                .error(android.R.drawable.ic_menu_myplaces)
                .into(imgProfile)
        }

        FirebaseDatabase.getInstance().reference
            .child("users")
            .child(user.uid)
            .child("profileImageUrl")
            .get()
            .addOnSuccessListener { snapshot ->

                val url = snapshot.getValue(String::class.java)

                if (!url.isNullOrEmpty()) {
                    prefs.edit()
                        .putString("photo_url", url)
                        .apply()

                    Glide.with(this)
                        .load(url)
                        .placeholder(android.R.drawable.ic_menu_myplaces)
                        .into(imgProfile)
                }
            }
    }

    private fun uploadProfilePhoto() {
        val uri = selectedImageUri

        if (uri == null) {
            Toast.makeText(
                this,
                "Please select a photo first",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val user = currentUser

        if (user == null) {
            Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show()
            return
        }

        btnUploadPhoto.isEnabled = false
        btnUploadPhoto.text = "Uploading..."

        val storageRef = FirebaseStorage.getInstance().reference
            .child("profile_photos")
            .child(user.uid)
            .child("profile.jpg")

        storageRef.putFile(uri)
            .continueWithTask { task ->
                if (!task.isSuccessful) {
                    throw task.exception ?: Exception("Upload failed")
                }
                storageRef.downloadUrl
            }
            .addOnSuccessListener { downloadUri ->

                val imageUrl = downloadUri.toString()

                FirebaseDatabase.getInstance().reference
                    .child("users")
                    .child(user.uid)
                    .child("profileImageUrl")
                    .setValue(imageUrl)
                    .addOnSuccessListener {

                        prefs.edit()
                            .putString("photo_url", imageUrl)
                            .apply()

                        Glide.with(this)
                            .load(imageUrl)
                            .into(imgProfile)

                        selectedImageUri = null
                        btnUploadPhoto.text = "Upload Photo"
                        btnUploadPhoto.isEnabled = true

                        Toast.makeText(
                            this,
                            "Profile photo uploaded successfully",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    .addOnFailureListener { error ->
                        btnUploadPhoto.text = "Upload Photo"
                        btnUploadPhoto.isEnabled = true

                        Toast.makeText(
                            this,
                            "Profile update failed: ${error.localizedMessage}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }
            .addOnFailureListener { error ->

                btnUploadPhoto.text = "Upload Photo"
                btnUploadPhoto.isEnabled = true

                Toast.makeText(
                    this,
                    "Upload failed: ${error.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun showEditProfileDialog() {
        val container = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(48, 8, 48, 0)
        }

        val nameInput = EditText(this).apply {
            hint = "Enter your name"
            setText(tvProfileName.text.toString())
        }

        container.addView(nameInput)

        AlertDialog.Builder(this)
            .setTitle("Edit Profile")
            .setView(container)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save") { _, _ ->

                val name = nameInput.text.toString().trim()

                if (name.isEmpty()) {
                    Toast.makeText(
                        this,
                        "Please enter your name",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {

                    prefs.edit()
                        .putString("name", name)
                        .apply()

                    loadProfile()

                    currentUser?.updateProfile(
                        com.google.firebase.auth.UserProfileChangeRequest.Builder()
                            .setDisplayName(name)
                            .build()
                    )

                    Toast.makeText(
                        this,
                        "Profile updated",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .show()
    }

    private fun showSettingsDialog() {
        AlertDialog.Builder(this)
            .setTitle("App Settings")
            .setMessage(
                "AI Problem Solver\n\n" +
                        "Your profile details are saved separately for each account."
            )
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showAboutDialog() {
        AlertDialog.Builder(this)
            .setTitle("About AI Problem Solver")
            .setMessage(
                "AI Problem Solver\n\n" +
                        "Your smart learning companion.\n\n" +
                        "Designed to help users explore questions, study concepts and learn coding step by step."
            )
            .setPositiveButton("OK", null)
            .show()
    }
}
