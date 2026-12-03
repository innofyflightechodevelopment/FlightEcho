package com.innofy.flightecho.flight.core

class BinaryWriter(val bytes: ByteArray) {
    constructor(size: Int) : this(ByteArray(size))

    var position = 0
        private set

    fun writeInt(value: Int) {
        for (i in 0 until 4) {
            bytes[position + i] = (value ushr (i * 8)).toByte()
        }

        position += 4
    }

    fun writeLong(value: Long) {
        for (i in 0 until 8) {
            bytes[position + i] = (value ushr (i * 8)).toByte()
        }

        position += 8
    }

    fun writeFloat(value: Float) {
        writeInt(value.toBits())
    }

    fun writeDouble(value: Double) {
        writeLong(value.toBits())
    }

    fun writeString(value: String, length: Int) {
        val bytes = value.encodeToByteArray()
        val size = minOf(bytes.size, length)

        bytes.copyInto(
            destination = bytes,
            destinationOffset = position,
            startIndex = 0,
            endIndex = size
        )

        for (i in size until length) {
            bytes[position + i] = 0
        }

        position += length
    }
}