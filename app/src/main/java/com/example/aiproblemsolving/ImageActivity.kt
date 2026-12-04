
package com.example.aiproblemsolving

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.yalantis.ucrop.UCrop
import java.io.File

class ImageActivity : AppCompatActivity() {

    private var selectedImageUri: Uri? = null

    private lateinit var ivSelectedImage: ImageView
    private lateinit var tvImageResult: TextView
    private lateinit var btnSolveImage: Button

    private val imagePicker =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->

            if (uri != null) {
                openCropScreen(uri)
            }
        }

    private val cropLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == RESULT_OK) {

                val data = result.data
                val croppedUri = data?.let { UCrop.getOutput(it) }

                if (croppedUri != null) {
                    selectedImageUri = croppedUri
                    ivSelectedImage.setImageURI(croppedUri)

                    tvImageResult.text =
                        "Cropped image is ready!\n\n" +
                                "Tap Solve Image Question to continue."

                    btnSolveImage.isEnabled = true
                }

            } else if (result.resultCode == RESULT_CANCELED) {
                // User cancelled cropping.

            } else {
                val error = result.data?.let { UCrop.getError(it) }

                android.util.Log.e(
                    "ImageCrop",
                    "Crop failed",
                    error
                )

                Toast.makeText(
                    this,
                    "Crop failed: ${error?.message ?: "Unknown error"}",
                    Toast.LENGTH_LONG
                ).show()
            }

        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_image)

        val btnChooseImage =
            findViewById<Button>(R.id.btnChooseImage)

        btnSolveImage =
            findViewById(R.id.btnSolveImage)

        ivSelectedImage =
            findViewById(R.id.ivSelectedImage)

        tvImageResult =
            findViewById(R.id.tvImageResult)

        btnSolveImage.isEnabled = false

        btnChooseImage.setOnClickListener {
            imagePicker.launch("image/*")
        }

        btnSolveImage.setOnClickListener {

            if (selectedImageUri == null) {
                Toast.makeText(
                    this,
                    "Please select and crop an image first",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            tvImageResult.text =
                "Cropped Question Image\n\n" +
                        "Your cropped image is ready for analysis.\n\n" +
                        "Actual AI question recognition and solving " +
                        "will be added during Gemini integration."
        }
    }

    private fun openCropScreen(sourceUri: Uri) {

        val destinationFile = File(
            cacheDir,
            "cropped_question_${System.currentTimeMillis()}.jpg"
        )

        val destinationUri = Uri.fromFile(destinationFile)

        val options = UCrop.Options().apply {
            setToolbarTitle("Crop Your Question")
            setFreeStyleCropEnabled(true)
            setCompressionQuality(90)
        }

        val cropIntent = UCrop.of(sourceUri, destinationUri)
            .withOptions(options)
            .getIntent(this)

        cropLauncher.launch(cropIntent)
    }
}
