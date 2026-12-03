package com.innofy.flightecho.flight.core

import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

class TrackingRegistry : AutoCloseable {
    private val objectToTrackingMap = ConcurrentHashMap<Int, Int>()
    private val trackingToObjectMap = ConcurrentHashMap<Int, Int>()
    private val nextTrackingId = AtomicInteger(1)

    fun getOrCreateTrackingId(objectId: Int): Int {
        return objectToTrackingMap.computeIfAbsent(objectId) {
            val generated = nextTrackingId.getAndIncrement()
            trackingToObjectMap[generated] = objectId
            generated
        }
    }

    fun resolveTrackingId(objectId: Int, callback: (Int) -> Unit) {
        objectToTrackingMap[objectId]?.let(callback)
    }

    fun getObjectId(trackingId: Int): Int? {
        return trackingToObjectMap[trackingId]
    }

    fun resolveObjectId(trackingId: Int, callback: (Int) -> Unit) {
        getObjectId(trackingId)?.let(callback)
    }

    fun bindObject(trackingId: Int, objectId: Int) {
        trackingToObjectMap[trackingId] = objectId
        objectToTrackingMap[objectId] = trackingId
    }

    fun unbind(trackingId: Int) {
        val objectId = trackingToObjectMap.remove(trackingId)

        if (objectId != null) {
            objectToTrackingMap.remove(objectId)
        }
    }

    override fun close() {
        objectToTrackingMap.clear()
        trackingToObjectMap.clear()
        nextTrackingId.set(1)
    }
}