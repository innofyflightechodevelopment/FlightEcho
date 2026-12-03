package com.innofy.flightecho.flight.frame

import com.innofy.flightecho.flight.core.BinaryReader
import com.innofy.simcall.SimCallManager
import flightsim.simconnect.SimConnectDataType
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

object FrameHeader : KoinComponent {
    const val SIZE = 8 + 8 + 8 + 8 + 8 // 40 byte

    private val simCallManager: SimCallManager by inject()

    fun register(definitionId: Int) {
        simCallManager.addToDataDefinition(
            definitionId,
            "SIMULATION TIME",
            "Seconds",
            SimConnectDataType.FLOAT64
        )
        simCallManager.addToDataDefinition(
            definitionId,
            "SIMULATION RATE",
            "Number",
            SimConnectDataType.FLOAT64
        )
        simCallManager.addToDataDefinition(
            definitionId,
            "ZULU TIME",
            "Seconds",
            SimConnectDataType.FLOAT64
        )
        simCallManager.addToDataDefinition(
            definitionId,
            "ZULU DAY OF YEAR",
            "Number",
            SimConnectDataType.FLOAT64
        )
        simCallManager.addToDataDefinition(
            definitionId,
            "ZULU YEAR",
            "Number",
            SimConnectDataType.FLOAT64
        )
    }

    fun decode(bytes: ByteArray): FrameInfo {
        val reader = BinaryReader(bytes)
        val simTime = reader.readDouble()
        val simRate = reader.readDouble()
        val zuluTime = reader.readDouble()
        val zuluDayOfYear = reader.readDouble()
        val zuluYear = reader.readDouble()

        return FrameInfo(
            simTime = simTime.seconds,
            simRate = simRate,
            zuluTime = zuluTime.seconds,
            zuluDayOfYear = zuluDayOfYear,
            zuluYear = zuluYear
        )
    }
}

data class FrameInfo(
    val simTime: Duration = Duration.ZERO,
    val simRate: Double = 0.0,
    val zuluTime: Duration = Duration.ZERO,
    val zuluDayOfYear: Double = 0.0,
    val zuluYear: Double = 0.0
)