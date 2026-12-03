package com.innofy.flightecho.flight.behaviors

import com.innofy.flightecho.flight.core.simScope
import com.innofy.flightecho.flight.session.SessionState
import com.innofy.simcall.CallEvent
import com.innofy.simcall.SimCallManager
import com.innofy.simcall.SimId
import flightsim.simconnect.SimConnectDataType
import flightsim.simconnect.SimConnectPeriod
import flightsim.simconnect.recv.RecvSimObjectData
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class VariableStore(private val session: SessionState) : KoinComponent,
    AutoCloseable {
    private val simCallManager: SimCallManager by inject()

    private val variables = mutableMapOf<Int, MutableMap<String, Double>>()
    private val registeredVariables = mutableSetOf<String>()
    private val boundVariables = mutableSetOf<Pair<Int, String>>()
    private val definitionIdToName = mutableMapOf<Int, String>()

    init {
        simScope.launch {
            simCallManager.events.collect { event ->
                if (event is CallEvent.SimObjectData)
                    update(event.data)
            }
        }
    }

    fun read(trackingId: Int, name: String): Double? {
        ensureBind(trackingId, name)

        return variables[trackingId]?.get(name)
    }

    fun write(trackingId: Int, name: String, value: Double) {
        ensureRegister(name)

        val simId = SimId.get(name)

        session.trackingRegistry.resolveObjectId(trackingId) { objectId ->
            println("[Variable] Writing variable '$name' = $value to objectId: $objectId (trackingId: $trackingId)")
            simCallManager.setDataOnSimObject(simId.readDefinitionId, objectId, value)
        }
    }

    override fun close() {
        boundVariables.forEach { (trackingId, name) ->
            session.trackingRegistry.resolveObjectId(trackingId) { objectId ->
                simCallManager.requestDataOnSimObject(
                    SimId.get(name),
                    objectId = objectId,
                    period = SimConnectPeriod.NEVER
                )
            }
        }

        registeredVariables.forEach { name ->
            simCallManager.clearDataDefinition(SimId.get(name).readDefinitionId)
        }

        variables.clear()
        boundVariables.clear()
        registeredVariables.clear()
        definitionIdToName.clear()
    }

    private fun ensureRegister(name: String) {
        if (registeredVariables.add(name)) {
            simCallManager.addToDataDefinition(
                SimId.get(name).readDefinitionId,
                name,
                "Number",
                SimConnectDataType.FLOAT64
            )
        }
    }

    private fun ensureBind(trackingId: Int, name: String) {
        val key = trackingId to name

        if (boundVariables.contains(key)) return

        ensureRegister(name)

        session.trackingRegistry.resolveObjectId(trackingId) { objectId ->
            simCallManager.requestDataOnSimObject(SimId.get(name), objectId = objectId)

            boundVariables.add(key)
        }
    }

    private fun update(data: RecvSimObjectData) {
        val newValue = data.dataFloat64
        val variableName = definitionIdToName[data.defineID] ?: return

        session.trackingRegistry.resolveTrackingId(data.objectID) { trackingId ->
            variables.getOrPut(trackingId) { mutableMapOf() }[variableName] = newValue
        }
    }
}