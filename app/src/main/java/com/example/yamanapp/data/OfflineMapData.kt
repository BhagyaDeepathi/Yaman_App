package com.example.yamanapp.data

import kotlin.math.*

data class MapLocation(
    val id: Int,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val type: LocationType,
    val description: String = "",
    val elevation: Int = 0 // in meters
)

enum class LocationType {
    MOUNTAIN,
    WATERFALL,
    TEMPLE,
    CITY,
    CAMPSITE,
    VIEWPOINT
}

data class MapRegion(
    val name: String,
    val centerLat: Double,
    val centerLng: Double,
    val zoomLevel: Int,
    val locations: List<MapLocation>
)

// Offline map data for Sri Lanka
object OfflineMapData {
    
    // Sri Lanka bounds
    const val SRI_LANKA_NORTH = 9.8
    const val SRI_LANKA_SOUTH = 5.9
    const val SRI_LANKA_EAST = 81.9
    const val SRI_LANKA_WEST = 79.5
    
    // Center of Sri Lanka
    const val SRI_LANKA_CENTER_LAT = 7.8731
    const val SRI_LANKA_CENTER_LNG = 80.7718
    
    fun getAllLocations(): List<MapLocation> {
        return listOf(
            // Mountains and Peaks
            MapLocation(1, "Adam's Peak", 6.8094, 80.4994, LocationType.MOUNTAIN, "Sacred mountain with sunrise views", 2243),
            MapLocation(2, "Knuckles Mountain Range", 7.4500, 80.7833, LocationType.MOUNTAIN, "UNESCO World Heritage site", 1906),
            MapLocation(3, "Horton Plains", 6.8000, 80.8000, LocationType.MOUNTAIN, "World's End cliff views", 2100),
            MapLocation(4, "Ella Rock", 6.8667, 81.0500, LocationType.MOUNTAIN, "Popular hiking destination", 1041),
            MapLocation(5, "Sigiriya Rock", 7.9570, 80.7603, LocationType.MOUNTAIN, "Ancient rock fortress", 370),
            
            // Waterfalls
            MapLocation(6, "Bambarakanda Falls", 6.7167, 80.8167, LocationType.WATERFALL, "Tallest waterfall in Sri Lanka", 263),
            MapLocation(7, "Sekumpul Falls", 6.8500, 81.0000, LocationType.WATERFALL, "Multi-tier waterfall", 80),
            MapLocation(8, "Diyaluma Falls", 6.7200, 81.0300, LocationType.WATERFALL, "Second highest waterfall", 220),
            MapLocation(9, "Ravana Falls", 6.9167, 81.0500, LocationType.WATERFALL, "Ella area waterfall", 25),
            
            // Cultural Sites
            MapLocation(10, "Dambulla Cave Temple", 7.8567, 80.6489, LocationType.TEMPLE, "Ancient Buddhist cave temple", 347),
            MapLocation(11, "Polonnaruwa", 7.9403, 81.0188, LocationType.TEMPLE, "Ancient capital city ruins", 58),
            MapLocation(12, "Anuradhapura", 8.3114, 80.4037, LocationType.TEMPLE, "Sacred Buddhist city", 81),
            
            // Cities
            MapLocation(13, "Colombo", 6.9271, 79.8612, LocationType.CITY, "Commercial capital", 1),
            MapLocation(14, "Kandy", 7.2906, 80.6337, LocationType.CITY, "Cultural capital", 465),
            MapLocation(15, "Nuwara Eliya", 6.9497, 80.7891, LocationType.CITY, "Hill country town", 1868),
            MapLocation(16, "Ella", 6.8667, 81.0500, LocationType.CITY, "Mountain town", 1041),
            MapLocation(17, "Galle", 6.0535, 80.2210, LocationType.CITY, "Historic fort city", 4),
            
            // Camping and Viewpoints
            MapLocation(18, "Yala National Park", 6.3667, 81.5167, LocationType.CAMPSITE, "Wildlife safari camping", 30),
            MapLocation(19, "Little Adam's Peak", 6.8500, 81.0167, LocationType.VIEWPOINT, "Easy hiking viewpoint", 1141),
            MapLocation(20, "Nine Arch Bridge", 6.8833, 81.0500, LocationType.VIEWPOINT, "Famous railway bridge", 945)
        )
    }
    
    fun getLocationById(id: Int): MapLocation? {
        return getAllLocations().find { it.id == id }
    }
    
    fun getLocationsByType(type: LocationType): List<MapLocation> {
        return getAllLocations().filter { it.type == type }
    }
    
    fun getLocationsByRegion(centerLat: Double, centerLng: Double, radiusKm: Double): List<MapLocation> {
        return getAllLocations().filter { location ->
            calculateDistance(centerLat, centerLng, location.latitude, location.longitude) <= radiusKm
        }
    }
    
    // Calculate distance between two points using Haversine formula
    fun calculateDistance(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val earthRadius = 6371.0 // Earth's radius in kilometers
        
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        
        val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLng / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        
        return earthRadius * c
    }
    
    // Convert lat/lng to screen coordinates for a given map bounds
    fun latLngToScreen(
        lat: Double, 
        lng: Double, 
        mapWidth: Float, 
        mapHeight: Float,
        northBound: Double = SRI_LANKA_NORTH,
        southBound: Double = SRI_LANKA_SOUTH,
        eastBound: Double = SRI_LANKA_EAST,
        westBound: Double = SRI_LANKA_WEST
    ): Pair<Float, Float> {
        val x = ((lng - westBound) / (eastBound - westBound) * mapWidth).toFloat()
        val y = ((northBound - lat) / (northBound - southBound) * mapHeight).toFloat()
        return Pair(x, y)
    }
    
    // Get nearby locations for a specific destination
    fun getNearbyLocations(destinationId: Int, radiusKm: Double = 50.0): List<MapLocation> {
        val destination = getLocationById(destinationId) ?: return emptyList()
        return getLocationsByRegion(destination.latitude, destination.longitude, radiusKm)
            .filter { it.id != destinationId }
    }
    
    // Get map region for a specific location
    fun getMapRegionForLocation(locationId: Int): MapRegion? {
        val location = getLocationById(locationId) ?: return null
        val nearbyLocations = getNearbyLocations(locationId, 30.0)
        
        return MapRegion(
            name = "${location.name} Area",
            centerLat = location.latitude,
            centerLng = location.longitude,
            zoomLevel = 10,
            locations = listOf(location) + nearbyLocations
        )
    }
}
