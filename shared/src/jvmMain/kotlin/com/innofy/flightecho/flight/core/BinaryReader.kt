package com.innofy.flightecho.flight.core

class BinaryReader(val bytes: ByteArray) {
    val size get() = bytes.size
    val remaining get() = size - position
    val hasRemaining get() = remaining > 0

    var position = 0
        private set

    fun reset() {
        position = 0
    }

    fun readInt(): Int {
        return bytes.readInt(position.also { position += 4 })
    }

    fun readLong(): Long {
        return bytes.readLong(position.also { position += 8 })
    }

    fun readFloat(): Float {
        return Float.fromBits(readInt())
    }

    fun readDouble(): Double {
        return Double.fromBits(readLong())
    }

    fun readString(length: Int): String {
        val offset = position.also { position += length }

        return bytes.decodeToString(
            startIndex = offset,
            endIndex = offset + length
        ).substringBefore('\u0000').trim()
    }
}