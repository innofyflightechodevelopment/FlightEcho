package com.innofy.flightecho.flight.models

import com.innofy.flightecho.flight.core.BinaryWriter
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.AbstractEncoder
import kotlinx.serialization.modules.EmptySerializersModule

@OptIn(ExperimentalSerializationApi::class)
class ModelEncoder(bytes: ByteArray) : AbstractEncoder() {
    private val writer = BinaryWriter(bytes)
    private var definition: SimVarDefinition? = null

    override val serializersModule = EmptySerializersModule()

    override fun encodeElement(descriptor: SerialDescriptor, index: Int): Boolean {
        definition = descriptor
            .getElementAnnotations(index)
            .filterIsInstance<SimVarDefinition>()
            .firstOrNull()

        return definition?.isReadOnly != true
    }

    override fun encodeEnum(enumDescriptor: SerialDescriptor, index: Int) {
        writer.writeInt(index)
    }

    override fun encodeBoolean(value: Boolean) {
        writer.writeInt(if (value) 1 else 0)
    }

    override fun encodeByte(value: Byte) {
        writer.writeInt(value.toInt())
    }

    override fun encodeShort(value: Short) {
        writer.writeInt(value.toInt())
    }

    override fun encodeInt(value: Int) {
        writer.writeInt(value)
    }

    override fun encodeLong(value: Long) {
        writer.writeLong(value)
    }

    override fun encodeFloat(value: Float) {
        writer.writeFloat(value)
    }

    override fun encodeDouble(value: Double) {
        writer.writeDouble(value)
    }

    override fun encodeString(value: String) {
        val width = requireNotNull(definition) {
            "Missing SimVarDefinition annotation"
        }.stringWidth

        writer.writeString(value, width)
    }
}