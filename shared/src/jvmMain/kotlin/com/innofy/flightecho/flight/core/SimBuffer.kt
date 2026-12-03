package com.innofy.flightecho.flight.core

fun ByteArray.readByte(offset: Int): Byte {
    return this[offset]
}

fun ByteArray.readShort(offset: Int): Short {
    var bits = 0

    for (i in 0 until 2) {
        bits = bits or ((this[offset + i].toInt() and 0xFF) shl (i * 8))
    }

    return bits.toShort()
}

fun ByteArray.readInt(offset: Int): Int {
    var bits = 0

    for (i in 0 until 4) {
        bits = bits or ((this[offset + i].toInt() and 0xFF) shl (i * 8))
    }

    return bits
}

fun ByteArray.readLong(offset: Int): Long {
    var bits = 0L

    for (i in 0 until 8) {
        bits = bits or ((this[offset + i].toLong() and 0xFFL) shl (i * 8))
    }

    return bits
}

fun ByteArray.readFloat(offset: Int): Float {
    return Float.fromBits(readInt(offset))
}

fun ByteArray.readDouble(offset: Int): Double {
    return Double.fromBits(readLong(offset))
}

fun ByteArray.readString(offset: Int, length: Int): String {
    return decodeToString(
        startIndex = offset,
        endIndex = offset + length
    )
}

fun ByteArray.writeInt(value: Int, offset: Int) {
    for (i in 0 until 4) {
        this[offset + i] = (value ushr (i * 8)).toByte()
    }
}

fun ByteArray.writeLong(value: Long, offset: Int) {
    for (i in 0 until 8) {
        this[offset + i] = (value ushr (i * 8)).toByte()
    }
}

fun ByteArray.writeFloat(value: Float, offset: Int) {
    writeInt(value.toBits(), offset)
}

fun ByteArray.writeDouble(value: Double, offset: Int) {
    writeLong(value.toBits(), offset)
}

fun ByteArray.writeString(value: String, offset: Int, length: Int) {
    val bytes = value.encodeToByteArray()
    val size = minOf(bytes.size, length)

    bytes.copyInto(
        destination = bytes,
        destinationOffset = offset,
        startIndex = 0,
        endIndex = size
    )

    for (i in size until length) {
        bytes[offset + i] = 0
    }
}