package com.innofy.flightecho.flight.models

import com.innofy.flightecho.flight.core.FlightMode
import com.innofy.flightecho.flight.core.SimVariables
import kotlinx.serialization.Serializable

@Serializable
data class FlightModel(
    @SimVarDefinition(name = SimVariables.V5.SYSTEM_MODE, units = "Number")
    var mode: FlightMode = FlightMode.IDLE,

    @SimVarDefinition(name = "SIMULATION TIME", units = "Seconds", isReadOnly = true)
    var simTime: Double = 0.0,

    @SimVarDefinition(name = "SIMULATION RATE", units = "Number", isReadOnly = true)
    var simRate: Double = 0.0,

    @SimVarDefinition(name = "CAMERA STATE", units = "Enum", isReadOnly = true)
    var camera: Int = 0
) : Model<FlightModel>()