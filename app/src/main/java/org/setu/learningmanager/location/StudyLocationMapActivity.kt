package org.setu.learningmanager.location

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.setu.learningmanager.AppData
import org.setu.learningmanager.R
import android.content.Intent
import android.widget.ImageButton
import android.widget.TextView
import org.setu.learningmanager.models.StudyLocationModel
import androidx.activity.result.contract.ActivityResultContracts
import android.widget.ImageView
import androidx.core.net.toUri
import androidx.appcompat.app.AlertDialog
import android.view.View
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
class StudyLocationMapActivity : AppCompatActivity() {

    private lateinit var mapView: MapView
    private lateinit var mapTitleText: TextView
    private lateinit var mapDescText: TextView
    private lateinit var editMapPlaceButton: Button
    private var selectedLocationId: Long? = null
    private lateinit var mapImageView: ImageView
    private lateinit var deleteMapPlaceButton: Button

    private val editLocation =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            loadMarkers()

            val selected = selectedLocationId?.let {
                AppData.store.findOneLocation(it)
            }

            if (selected != null) {
                displayLocation(selected)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AppData.initialize(this)
        Configuration.getInstance().userAgentValue = packageName

        setContentView(R.layout.activity_study_location_map)

        mapImageView = findViewById(R.id.mapImageView)

        supportActionBar?.apply {
            title = "All Study Place"
            setDisplayHomeAsUpEnabled(true)
        }

        mapTitleText = findViewById(R.id.mapTitleText)
        mapDescText = findViewById(R.id.mapDescText)

        editMapPlaceButton = findViewById(R.id.editMapPlaceButton)

        editMapPlaceButton.setOnClickListener {
            val id = selectedLocationId ?: return@setOnClickListener

            val intent = Intent(
                this,
                StudyLocationAddEditActivity::class.java
            )

            intent.putExtra("id", id)
            editLocation.launch(intent)
        }

        deleteMapPlaceButton = findViewById(R.id.deleteMapPlaceButton)

        deleteMapPlaceButton.setOnClickListener {
            confirmDeleteLocation()
        }

        findViewById<ImageButton>(R.id.addStudyLocationButton)
            .setOnClickListener {
                startActivity(
                    Intent(this, StudyLocationAddEditActivity::class.java)
                )
            }

        mapView = findViewById(R.id.studyMap)
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)
        mapView.controller.setZoom(16.0)

        val firstLocation = AppData.store.findAllLocation().firstOrNull()

        val start = if (firstLocation != null) {
            GeoPoint(firstLocation.x, firstLocation.y)
        } else {
            GeoPoint(52.245954, -7.139539)
        }

        mapView.controller.setCenter(start)
    }

    private fun loadMarkers() {
        mapView.overlays.removeAll { it is Marker }

        val locations = AppData.store.findAllLocation()
        val hasLocations = locations.isNotEmpty()

        mapView.isInvisible = !hasLocations
        findViewById<View>(R.id.mapDetails).isVisible = hasLocations
        findViewById<TextView>(R.id.mapEmptyText).isVisible = !hasLocations

        locations.forEach { location ->
            val marker = Marker(mapView).apply {
                position = GeoPoint(location.x, location.y)
                title = location.title
                snippet = location.description

                setAnchor(
                    Marker.ANCHOR_CENTER,
                    Marker.ANCHOR_BOTTOM
                )
                setOnMarkerClickListener { _, _ ->
                    displayLocation(location)
                    true
                }
            }

            mapView.overlays.add(marker)
        }

        mapView.invalidate()
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
        loadMarkers()
    }

    override fun onPause() {
        mapView.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        mapView.onDetach()
        super.onDestroy()
    }

    private fun displayLocation(location: StudyLocationModel) {
        mapTitleText.text = location.title
        mapDescText.text = location.description

        selectedLocationId = location.id

        //enable the buttons
        editMapPlaceButton.isEnabled = true
        deleteMapPlaceButton.isEnabled = true

        mapImageView.setImageResource(
            android.R.drawable.ic_menu_gallery
        )

        location.imageUri?.let {
            mapImageView.setImageURI(it.toUri())
        }
    }

    //delete confirmation window
    @SuppressLint("SetTextI18n")
    private fun confirmDeleteLocation() {
        val id = selectedLocationId ?: return
        val location = AppData.store.findOneLocation(id) ?: return

        AlertDialog.Builder(this)
            .setTitle("Delete study location")
            .setMessage("Delete \"${location.title}\"?")
            .setPositiveButton("Delete") { _, _ ->
                if (AppData.store.deleteLocation(id)) {
                    selectedLocationId = null

                    mapTitleText.text = "Select a study location"
                    mapDescText.text = ""
                    mapImageView.setImageResource(
                        android.R.drawable.ic_menu_gallery
                    )

                    editMapPlaceButton.isEnabled = false
                    deleteMapPlaceButton.isEnabled = false

                    loadMarkers()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}