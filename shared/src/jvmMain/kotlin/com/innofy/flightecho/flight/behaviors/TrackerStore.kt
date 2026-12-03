package com.innofy.flightecho.flight.behaviors

class TrackerStore : AutoCloseable {
    private val trackers = mutableMapOf<Int, MutableMap<String, Double>>()

    fun read(trackingId: Int, name: String): Double? {
        return trackers[trackingId]?.get(name)
    }

    fun update(trackingId: Int, name: String, value: Double) {
        trackers.getOrPut(trackingId) { mutableMapOf() }[name] = value
    }

    override fun close() {
        trackers.clear()
    }
}