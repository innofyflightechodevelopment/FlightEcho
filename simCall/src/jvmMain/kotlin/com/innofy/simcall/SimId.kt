package com.innofy.simcall

import flightsim.simconnect.recv.RecvAssignedObjectID
import flightsim.simconnect.recv.RecvEvent
import flightsim.simconnect.recv.RecvSimObjectData
import flightsim.simconnect.recv.RecvSimObjectDataByType
import flightsim.simconnect.recv.RecvSystemState
import java.util.concurrent.atomic.AtomicInteger

class SimId private constructor(
    private val id: Int
) {
    val readDefinitionId get() = id * 2 - 1
    val writeDefinitionId get() = id * 2
    val eventId get() = id

    fun getRequestId(key: Int): Int {
        return (key shl 16) or (id and 0xFFFF)
    }

    fun matchRequestId(requestId: Int): Boolean {
        return extractBaseId(requestId) == id
    }

    fun match(simObject: RecvSimObjectData): Boolean {
        return readDefinitionId == simObject.defineID ||
                writeDefinitionId == simObject.defineID ||
                matchRequestId(simObject.requestID)
    }

    fun match(simObjectByType: RecvSimObjectDataByType): Boolean {
        return readDefinitionId == simObjectByType.defineID ||
                writeDefinitionId == simObjectByType.defineID ||
                matchRequestId(simObjectByType.requestID)
    }

    fun match(event: RecvEvent): Boolean {
        return eventId == event.eventID
    }

    fun match(state: RecvSystemState): Boolean {
        return matchRequestId(state.requestID)
    }

    fun match(assignedObj: RecvAssignedObjectID): Boolean {
        return matchRequestId(assignedObj.requestID)
    }

    companion object {
        private val namedIds = mutableMapOf<String, SimId>()
        private val anonymousIds = mutableListOf<SimId>()

        private val nextId = AtomicInteger(1)

        fun get(name: String): SimId {
            return namedIds.getOrPut(name) {
                create()
            }
        }

        inline fun <reified T> get(): SimId {
            return get(T::class.qualifiedName ?: T::class.simpleName!!)
        }

        fun extractBaseId(requestId: Int): Int {
            return requestId and 0xFFFF
        }

        fun extractKey(requestId: Int): Int {
            return requestId ushr 16
        }

        fun createAnonymous(): SimId {
            return create().also {
                anonymousIds.add(it)
            }
        }

        private fun create() = SimId(nextId.getAndIncrement())
    }
}