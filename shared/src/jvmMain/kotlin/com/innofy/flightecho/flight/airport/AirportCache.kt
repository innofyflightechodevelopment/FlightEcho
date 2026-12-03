package com.innofy.flightecho.flight.airport

import flightsim.simconnect.recv.FacilityAirport
import flightsim.simconnect.recv.RecvAirportList

object AirportCache {
    val airports = mutableListOf<FacilityAirport>()

    fun update(list: RecvAirportList) {
        airports.clear()
        airports.addAll(list.facilities)
    }

    fun findClosest(latitude: Double, longitude: Double): String {
        if (airports.isEmpty()) return ""

        var closestAirport = ""
        var minDistance = Double.MAX_VALUE

        for (airport in airports) {
            val dLat = airport.latitude - latitude
            if (dLat > 1.0 || dLat < -1.0) continue
            val dLon = airport.longitude - longitude
            if (dLon > 1.0 || dLon < -1.0) continue

            val distSq = dLat * dLat + dLon * dLon
            if (distSq < minDistance) {
                minDistance = distSq
                closestAirport = airport.icao
            }
        }

        return closestAirport
    }
}