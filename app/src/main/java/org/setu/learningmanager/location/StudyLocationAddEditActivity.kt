package org.setu.learningmanager.location

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import org.setu.learningmanager.AppData
import org.setu.learningmanager.R
import org.setu.learningmanager.models.StudyLocationModel

class StudyLocationAddEditActivity : AppCompatActivity() {

    private lateinit var titleInput: EditText
    private lateinit var descriptionInput: EditText
    private lateinit var xInput: EditText
    private lateinit var yInput: EditText
    private lateinit var imagePreview: ImageView
    private var selectedImageUri: Uri? = null
    private var editingId: Long? = null
    private val imagePicker =
        registerForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri: Uri? ->
            if (uri != null) {
                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: SecurityException) {
                }

                selectedImageUri = uri
                imagePreview.setImageURI(uri)
            }
        }

    private val mapPicker =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                val data = result.data
                    ?: return@registerForActivityResult

                xInput.setText(
                    data.getDoubleExtra("x", 0.0).toString()
                )

                yInput.setText(
                    data.getDoubleExtra("y", 0.0).toString()
                )
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AppData.initialize(this)
        setContentView(R.layout.activity_study_location_add_edit)

        supportActionBar?.apply {
            title = "New Study Place"
            setDisplayHomeAsUpEnabled(true)
        }

        titleInput = findViewById(R.id.locationTitleInput)
        descriptionInput = findViewById(R.id.locationDescriptionInput)
        xInput = findViewById(R.id.locationXInput)
        yInput = findViewById(R.id.locationYInput)
        imagePreview = findViewById(R.id.markImage)
        findViewById<Button>(R.id.chooseImageButton)
            .setOnClickListener {
                imagePicker.launch(arrayOf("image/*"))
            }

        editingId = intent.getLongExtra("id", -1L)
            .takeIf { it != -1L }

        // Android restores entered text after recreation.
        if (editingId != null) {
            findViewById<TextView>(R.id.locationFormTitle)
                .text = "Edit Study Location"

            if (savedInstanceState == null) {
                loadLocation(editingId!!)
            }
        }

        findViewById<Button>(R.id.chooseStudyLocationButton)
            .setOnClickListener {
                openMapPicker()
            }

        findViewById<Button>(R.id.saveStudyLocationButton)
            .setOnClickListener {
                saveLocation()
            }

        findViewById<Button>(R.id.cancelStudyLocationButton)
            .setOnClickListener {
                finish()
            }
    }

    private fun openMapPicker() {
        val intent = Intent(
            this,
            StudyLocationPickerActivity::class.java
        )

        val x = xInput.text.toString().toDoubleOrNull()
        val y = yInput.text.toString().toDoubleOrNull()

        if (
            x != null && y != null &&
            x.isFinite() && y.isFinite() &&
            x in -90.0..90.0 &&
            y in -180.0..180.0
        ) {
            intent.putExtra("x", x)
            intent.putExtra("y", y)
        }

        mapPicker.launch(intent)
    }

    private fun loadLocation(id: Long) {
        val location = AppData.store.findOneLocation(id)

        if (location == null) {
            Toast.makeText(
                this,
                "Location not found",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        titleInput.setText(location.title)
        descriptionInput.setText(location.description)
        xInput.setText(location.x.toString())
        yInput.setText(location.y.toString())
        //restores the URI variable
        selectedImageUri = location.imageUri?.let { Uri.parse(it) }
        //update the preview
        if (selectedImageUri != null) {
            imagePreview.setImageURI(selectedImageUri)
        } else {
            imagePreview.setImageResource(android.R.drawable.ic_menu_gallery)
        }
    }

    private fun saveLocation() {
        val title = titleInput.text.toString().trim()
        val description = descriptionInput.text.toString().trim()
        val x = xInput.text.toString().toDoubleOrNull()
        val y = yInput.text.toString().toDoubleOrNull()


        if (title.isBlank()) {
            titleInput.error = "Location name is required"
            return
        }

        if (x == null || !x.isFinite() || x !in -90.0..90.0) {
            xInput.error = "Enter X between -90 and 90"
            return
        }

        if (y == null || !y.isFinite() || y !in -180.0..180.0) {
            yInput.error = "Enter Y between -180 and 180"
            return
        }

        val location = StudyLocationModel(
            id = editingId ?: 0L,
            title = title,
            description = description,
            x = x,
            y = y,
            imageUri = selectedImageUri?.toString()

        )

        if (editingId == null) {
            AppData.store.createLocation(location)
        } else {
            val updated = AppData.store.updateLocation(location)

            if (!updated) {
                Toast.makeText(
                    this,
                    "Location not found",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }
        }

        setResult(RESULT_OK)
        finish()
    }
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}