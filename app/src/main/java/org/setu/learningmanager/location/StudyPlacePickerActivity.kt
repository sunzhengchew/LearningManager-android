package org.setu.learningmanager.location

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.setu.learningmanager.R
import android.Manifest
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.CancellationSignal
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
class StudyLocationPickerActivity : AppCompatActivity() {

    private lateinit var mapView: MapView
    private lateinit var marker: Marker
    private lateinit var selectedPoint: GeoPoint
    private lateinit var currentLocationButton: Button
    private var locationRequest: CancellationSignal? = null
    private val locationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            if (permissions.values.any { it }) {
                findCurrentLocation()
            } else {
                Toast.makeText(
                    this,
                    "Location permission denied. You can still select a point on the map.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Configuration.getInstance().userAgentValue = packageName
        setContentView(R.layout.activity_study_location_picker)

        mapView = findViewById(R.id.map)
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)

        val x = savedInstanceState?.getDouble("x")
            ?: intent.getDoubleExtra("x", 52.245954)

        val y = savedInstanceState?.getDouble("y")
            ?: intent.getDoubleExtra("y", -7.139539)

        selectedPoint = GeoPoint(x, y)

        val receiver = object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(
                point: GeoPoint
            ): Boolean {
                setSelectedPoint(point)
                return true
            }

            override fun longPressHelper(
                point: GeoPoint
            ): Boolean {
                setSelectedPoint(point)
                return true
            }
        }

        mapView.overlays.add(MapEventsOverlay(receiver))

        marker = Marker(mapView).apply {
            title = "Selected study location"
            setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_BOTTOM
            )
        }

        mapView.overlays.add(marker)
        setSelectedPoint(selectedPoint)

        mapView.controller.setZoom(18.0)
        mapView.controller.setCenter(selectedPoint)

        currentLocationButton = findViewById(R.id.currentLocationButton)

        currentLocationButton.setOnClickListener {
            val finePermission = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            val coarsePermission = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            if (finePermission || coarsePermission) {
                findCurrentLocation()
            } else {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }

        findViewById<Button>(R.id.confirmLocationButton).setOnClickListener {
                val result = Intent().apply {
                    putExtra("x", selectedPoint.latitude)
                    putExtra("y", selectedPoint.longitude)
                }

                setResult(Activity.RESULT_OK, result)
                finish()
            }
    }

    private fun setSelectedPoint(point: GeoPoint) {
        selectedPoint = point
        marker.position = point
        mapView.invalidate()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putDouble("x", selectedPoint.latitude)
        outState.putDouble("y", selectedPoint.longitude)
        super.onSaveInstanceState(outState)
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        mapView.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        mapView.onDetach()
        super.onDestroy()
    }

    override fun onStop() {
        locationRequest?.cancel()
        locationRequest = null

        currentLocationButton.isEnabled = true
        currentLocationButton.text = "Use my current location"

        super.onStop()
    }

    private fun findCurrentLocation() {
        val finePermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarsePermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!finePermission && !coarsePermission) {
            return
        }

        val locationManager =
            getSystemService(LOCATION_SERVICE) as LocationManager

        val enabledProviders = locationManager.getProviders(true)

        val provider = when {
            finePermission &&
                    enabledProviders.contains(LocationManager.GPS_PROVIDER) ->
                LocationManager.GPS_PROVIDER

            enabledProviders.contains(LocationManager.NETWORK_PROVIDER) ->
                LocationManager.NETWORK_PROVIDER

            else -> null
        }

        if (provider == null) {
            Toast.makeText(
                this,
                "Turn on Location in your device settings and try again.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        locationRequest?.cancel()

        val request = CancellationSignal()
        locationRequest = request

        currentLocationButton.isEnabled = false
        currentLocationButton.text = "Finding location…"

        try {
            LocationManagerCompat.getCurrentLocation(
                locationManager,
                provider,
                request,
                ContextCompat.getMainExecutor(this)
            ) { location ->

                // Ignore a request that has already been cancelled.
                if (locationRequest !== request) {
                    return@getCurrentLocation
                }

                locationRequest = null
                currentLocationButton.isEnabled = true
                currentLocationButton.text = "Use my current location"

                if (location != null) {
                    val point = GeoPoint(
                        location.latitude,
                        location.longitude
                    )

                    setSelectedPoint(point)

                    mapView.controller.setZoom(18.0)
                    mapView.controller.animateTo(point)
                } else {
                    Toast.makeText(
                        this,
                        "Location unavailable. Try again or select a point manually.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        } catch (_: SecurityException) {
            request.cancel()
            locationRequest = null

            currentLocationButton.isEnabled = true
            currentLocationButton.text = "Use my current location"

            Toast.makeText(
                this,
                "Location permission is unavailable. Please try again.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
