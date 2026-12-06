package org.setu.learningmanager.models

data class StudyLocationModel(
    var id: Long = 0L,
    var title: String = "",
    var description: String = "",
    var x: Double = 0.0, // Latitude
    var y: Double = 0.0,  // Longitude
    var imageUri: String? = null
) {
    fun validate() {
        require(title.isNotBlank()) {
            "Location name is required."
        }

        require(x.isFinite() && x in -90.0..90.0) {
            "X (latitude) must be between -90 and 90."
        }

        require(y.isFinite() && y in -180.0..180.0) {
            "Y (longitude) must be between -180 and 180."
        }
    }
}