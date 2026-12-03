package com.innofy.flightecho.flight.models

import com.innofy.flightecho.flight.core.BinaryReader
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.AbstractDecoder
import kotlinx.serialization.encoding.CompositeDecoder
import kotlinx.serialization.modules.EmptySerializersModule

@OptIn(ExperimentalSerializationApi::class)
class ModelDecoder(bytes: ByteArray) : AbstractDecoder() {
    private var index = 0
    private val reader = BinaryReader(bytes)
    private var definition: SimVarDefinition? = null

    override val serializersModule = EmptySerializersModule()

    override fun decodeElementIndex(descriptor: SerialDescriptor): Int {
        if (index >= descriptor.elementsCount)
            return CompositeDecoder.DECODE_DONE

        val currentIndex = index++

        definition = descriptor
            .getElementAnnotations(currentIndex)
            .filterIsInstance<SimVarDefinition>()
            .firstOrNull()

        return currentIndex
    }

    override fun decodeEnum(enumDescriptor: SerialDescriptor): Int {
        return reader.readInt()
    }

    override fun decodeBoolean(): Boolean {
        return reader.readInt() != 0
    }

    override fun decodeByte(): Byte {
        return reader.readInt().toByte()
    }

    override fun decodeShort(): Short {
        return reader.readInt().toShort()
    }

    override fun decodeInt(): Int {
        return reader.readInt()
    }

    override fun decodeLong(): Long {
        return reader.readLong()
    }

    override fun decodeFloat(): Float {
        return reader.readFloat()
    }

    override fun decodeDouble(): Double {
        return reader.readDouble()
    }

    override fun decodeString(): String {
        val width = requireNotNull(definition) {
            "Missing SimVarDefinition annotation"
        }.stringWidth

        return reader.readString(width)

        /*return when (width) {
            8 -> data.dataString8
            32 -> data.dataString32
            64 -> data.dataString64
            128 -> data.dataString128
            256 -> data.dataString256
            260 -> data.dataString260
            else -> throw IllegalDataDefinition(
                "Invalid string width"
            )
        }*/
    }
}