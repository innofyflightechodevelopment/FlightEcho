package com.innofy.flightecho.sim

import java.nio.ByteBuffer
import kotlin.math.min

object SimUtil {
    val SIMCONNECT_PROTOCOL_FS2020: Int = 5

    fun readString(buffer: ByteBuffer, length: Int): String {
        val data = ByteArray(length)
        buffer.get(data)
        var realLength = 0
        while (realLength < data.size && data[realLength].toInt() != 0) {
            realLength++
        }
        return String(data, 0, realLength)
    }

    fun writeString(buffer: ByteBuffer, text: String?, length: Int) {
        val bytes = (text ?: "").toByteArray()
        buffer.put(bytes, 0, min(length, bytes.size))
        if (bytes.size < length) {
            val padding = ByteArray(length - bytes.size)
            buffer.put(padding)
        }
    }
}