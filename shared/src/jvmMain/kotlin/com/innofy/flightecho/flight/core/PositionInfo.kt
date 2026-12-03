package com.innofy.flightecho.flight.core

import com.innofy.simcall.SimCallManager
import flightsim.simconnect.SimConnectDataType
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

object PositionHeader : KoinComponent {
    const val SIZE = 8 + 8 + 8 + 8 + 8 + 8 + 4 + 4 // 56 byte

    private val simCallManager: SimCallManager by inject()

    fun register(definitionId: Int) {
        simCallManager.addToDataDefinition(
            definitionId,
            "PLANE LATITUDE",
            "Degrees",
            SimConnectDataType.FLOAT64
        )
        simCallManager.addToDataDefinition(
            definitionId,
            "PLANE LONGITUDE",
            "Degrees",
            SimConnectDataType.FLOAT64
        )
        simCallManager.addToDataDefinition(
            definitionId,
            "PLANE ALTITUDE",
            "Feet",
            SimConnectDataType.FLOAT64
        )
        simCallManager.addToDataDefinition(
            definitionId,
            "PLANE PITCH DEGREES",
            "Degrees",
            SimConnectDataType.FLOAT64
        )
        simCallManager.addToDataDefinition(
            definitionId,
            "PLANE BANK DEGREES",
            "Degrees",
            SimConnectDataType.FLOAT64
        )
        simCallManager.addToDataDefinition(
            definitionId,
            "PLANE HEADING DEGREES TRUE",
            "Degrees",
            SimConnectDataType.FLOAT64
        )
        simCallManager.addToDataDefinition(
            definitionId,
            "SIM ON GROUND",
            "Bool",
            SimConnectDataType.INT32
        )
        simCallManager.addToDataDefinition(
            definitionId,
            "AIRSPEED TRUE",
            "Knots",
            SimConnectDataType.INT32
        )
    }

    fun decode(bytes: ByteArray): PositionInfo {
        val reader = BinaryReader(bytes)
        val latitude = reader.readDouble()
        val longitude = reader.readDouble()
        val altitude = reader.readDouble()
        val pitch = reader.readDouble()
        val bank = reader.readDouble()
        val heading = reader.readDouble()
        val onGround = reader.readInt() != 0
        val airspeed = reader.readInt()

        return PositionInfo(
            latitude = latitude,
            longitude = longitude,
            altitude = altitude,
            pitch = pitch,
            bank = bank,
            heading = heading,
            onGround = onGround,
            airspeed = airspeed
        )
    }
}

data class PositionInfo(
    val latitude: Double,
    val longitude: Double,
    val altitude: Double,
    val pitch: Double,
    val bank: Double,
    val heading: Double,
    val onGround: Boolean,
    val airspeed: Int
)