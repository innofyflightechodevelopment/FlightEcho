package com.innofy.flightecho.flight.core

import com.innofy.simcall.SimCallManager
import flightsim.simconnect.SimConnectDataType
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

object ObjectHeader : KoinComponent {
    const val SIZE = 4 + 32 + 256 + 64 + 32 // 388 byte

    private val simCallManager: SimCallManager by inject()

    fun register(definitionId: Int) {
        simCallManager.addToDataDefinition(
            definitionId,
            "IS USER SIM",
            "Bool",
            SimConnectDataType.INT32
        )
        simCallManager.addToDataDefinition(
            definitionId,
            "CATEGORY",
            "",
            SimConnectDataType.STRING32
        )
        simCallManager.addToDataDefinition(definitionId, "TITLE", "", SimConnectDataType.STRING256)
        simCallManager.addToDataDefinition(definitionId, "ATC ID", "", SimConnectDataType.STRING64)
        simCallManager.addToDataDefinition(
            definitionId,
            "ATC FLIGHT NUMBER",
            "",
            SimConnectDataType.STRING32
        )
    }

    fun decode(bytes: ByteArray): ObjectInfo {
        val reader = BinaryReader(bytes)
        val isUser = reader.readInt() != 0
        val category = reader.readString(32)
        val modelName = reader.readString(256)
        val tailNumber = reader.readString(64)
        val flightNumber = reader.readString(32)

        return ObjectInfo(
            isUser = isUser,
            category = category,
            modelName = modelName,
            tailNumber = tailNumber,
            flightNumber = flightNumber
        )
    }
}

data class ObjectInfo(
    val isUser: Boolean,
    val category: String? = null,
    val modelName: String? = null,
    val tailNumber: String? = null,
    val flightNumber: String? = null
)