package com.innofy.flightecho.flight.models

import com.innofy.flightecho.flight.models.Model.Companion.fieldSize
import com.innofy.simcall.CallEvent
import com.innofy.simcall.SimCallManager
import com.innofy.simcall.SimId
import flightsim.simconnect.SimConnectConstants
import flightsim.simconnect.SimConnectDataType
import flightsim.simconnect.SimConnectPeriod
import flightsim.simconnect.SimObjectType
import flightsim.simconnect.recv.RecvSimObjectData
import flightsim.simconnect.wrappers.IllegalDataDefinition
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.SerialKind
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

inline val <reified T : Model<T>> T.dataSize: Int
    get() {
        val serializer = kotlinx.serialization.serializer<T>()
        var totalSize = 0

        for (index in 0 until serializer.descriptor.elementsCount) {
            val annotation = serializer.descriptor
                .getElementAnnotations(index)
                .filterIsInstance<SimVarDefinition>()
                .firstOrNull() ?: continue

            val elementDescriptor = serializer.descriptor.getElementDescriptor(index)
            val size = fieldSize(elementDescriptor.kind, annotation)

            totalSize += size
        }

        return totalSize
    }

inline val <reified T : Model<T>> T.writeDataSize: Int
    get() {
        val serializer = kotlinx.serialization.serializer<T>()
        var totalSize = 0

        for (index in 0 until serializer.descriptor.elementsCount) {
            val definition = serializer.descriptor
                .getElementAnnotations(index)
                .filterIsInstance<SimVarDefinition>()
                .firstOrNull() ?: continue

            val elementDescriptor = serializer.descriptor.getElementDescriptor(index)
            val size = fieldSize(elementDescriptor.kind, definition)

            if (definition.isReadOnly)
                continue

            totalSize += size
        }

        return totalSize
    }

abstract class Model<T : Model<T>> {
    companion object : KoinComponent {
        val simCallManager: SimCallManager by inject()

        inline fun <reified T : Model<T>> encode(data: T) = ByteArray(data.writeDataSize).also {
            kotlinx.serialization.serializer<T>().serialize(ModelEncoder(it), data)
        }

        inline fun <reified T : Model<T>> decode(data: RecvSimObjectData): T {
            return kotlinx.serialization.serializer<T>().deserialize(ModelDecoder(data.data))
        }

        inline fun <reified T : Model<T>> registerDataDefinitions() {
            val id = SimId.get<T>()
            val serializer = kotlinx.serialization.serializer<T>()
            val descriptor = serializer.descriptor

            for (index in 0 until descriptor.elementsCount) {
                val definition = descriptor
                    .getElementAnnotations(index)
                    .filterIsInstance<SimVarDefinition>()
                    .firstOrNull() ?: continue

                val elementDescriptor = descriptor.getElementDescriptor(index)
                val type = getSimConnectDataType(elementDescriptor.kind, definition)

                simCallManager.addToDataDefinition(
                    id.readDefinitionId,
                    definition.name,
                    definition.units,
                    type
                )

                if (!definition.isReadOnly)
                    simCallManager.addToDataDefinition(
                        id.writeDefinitionId,
                        definition.name,
                        definition.units,
                        type
                    )
            }
        }

        inline fun <reified T : Model<T>> requestDataOnSimObject(
            objectId: Int = SimConnectConstants.OBJECT_ID_USER,
            period: SimConnectPeriod = SimConnectPeriod.SIM_FRAME,
            flags: Int = 0,
            origin: Int = 0,
            interval: Int = 0,
            limit: Int = 0
        ) {
            simCallManager.requestDataOnSimObject(
                SimId.get<T>(),
                objectId,
                period,
                flags,
                origin,
                interval,
                limit
            )
        }

        inline fun <reified T : Model<T>> requestDataOnSimObjectType(
            radiusMeter: Int,
            type: SimObjectType
        ) {
            simCallManager.requestDataOnSimObjectType(SimId.get<T>(), radiusMeter, type)
        }

        inline fun <reified T : Model<T>> setSimObjectData(
            data: T,
            objectId: Int = SimConnectConstants.OBJECT_ID_USER
        ) {
            simCallManager.setDataOnSimObject(SimId.get<T>(), objectId, false, 1, encode(data))
        }

        suspend inline fun <reified T : Model<T>> onData(crossinline block: (Int, T) -> Unit) {
            val id = SimId.get<T>()

            simCallManager.events.collect { event ->
                if (event is CallEvent.SimObjectData) {
                    if (id.match(event.data))
                        block(event.data.objectID, decode(event.data))
                }
            }
        }

        suspend inline fun <reified T : Model<T>> onDataByType(crossinline block: (Int, T) -> Unit) {
            val id = SimId.get<T>()

            simCallManager.events.collect { event ->
                if (event is CallEvent.SimObjectDataType) {
                    if (id.match(event.data))
                        block(event.data.objectID, decode(event.data))
                }
            }
        }

        fun fieldSize(
            kind: SerialKind,
            definition: SimVarDefinition
        ): Int {
            return when (kind) {
                SerialKind.ENUM,
                PrimitiveKind.BOOLEAN,
                PrimitiveKind.BYTE,
                PrimitiveKind.SHORT,
                PrimitiveKind.INT,
                PrimitiveKind.FLOAT -> 4

                PrimitiveKind.DOUBLE,
                PrimitiveKind.LONG -> 8

                PrimitiveKind.STRING -> definition.stringWidth

                else -> throw IllegalDataDefinition(
                    "Invalid field type (${definition.name})"
                )
            }
        }

        fun getSimConnectDataType(
            kind: SerialKind,
            annotation: SimVarDefinition
        ): SimConnectDataType {
            return when (kind) {
                SerialKind.ENUM -> SimConnectDataType.INT32
                PrimitiveKind.BOOLEAN -> SimConnectDataType.INT32
                PrimitiveKind.BYTE -> SimConnectDataType.INT32
                PrimitiveKind.SHORT -> SimConnectDataType.INT32
                PrimitiveKind.INT -> SimConnectDataType.INT32
                PrimitiveKind.LONG -> SimConnectDataType.INT64
                PrimitiveKind.FLOAT -> SimConnectDataType.FLOAT32
                PrimitiveKind.DOUBLE -> SimConnectDataType.FLOAT64
                PrimitiveKind.STRING -> when (annotation.stringWidth) {
                    8 -> SimConnectDataType.STRING8
                    32 -> SimConnectDataType.STRING32
                    64 -> SimConnectDataType.STRING64
                    128 -> SimConnectDataType.STRING128
                    256 -> SimConnectDataType.STRING256
                    260 -> SimConnectDataType.STRING260
                    else -> throw IllegalDataDefinition("Invalid string length")
                }

                else -> throw IllegalDataDefinition(
                    "Invalid field type (${annotation.name})"
                )
            }
        }
    }
}