package com.innofy.flightecho.sim.requests

import com.innofy.flightecho.sim.SimUtil
import java.nio.ByteBuffer

class HelloRequest(val appName: String) : SimRequest(-0xfffffff) {
    val majorVersion: Int = 11
    val minorVersion: Int = 0
    val majorBuildVersion: Int = 62651
    val minorBuildVersion: Int = 3

    val magicFsx: Int =
        'F'.code.toByte().toInt() shl 24 or ('S'.code.toByte().toInt() shl 16) or ('X'.code.toByte()
            .toInt() shl 8) or 0

    val magic2020: Int = 0x4b4b00

    override fun writeRequest(buffer: ByteBuffer) {
        SimUtil.writeString(buffer, appName, 256)
        buffer.putInt(0) //unknown
        buffer.putInt(magic2020) //magic
        buffer.putInt(majorVersion)
        buffer.putInt(minorVersion)
        buffer.putInt(majorBuildVersion)
        buffer.putInt(minorBuildVersion)
    }
}