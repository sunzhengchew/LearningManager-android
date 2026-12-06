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

class StudyLocationPickerActivity : AppCompatActivity() {

    private lateinit var mapView: MapView
    private lateinit var marker: Marker
    private lateinit var selectedPoint: GeoPoint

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
}
