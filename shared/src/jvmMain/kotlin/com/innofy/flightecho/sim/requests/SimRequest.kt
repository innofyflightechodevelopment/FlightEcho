package com.innofy.flightecho.sim.requests

import com.innofy.flightecho.sim.SimUtil
import java.nio.ByteBuffer

abstract class SimRequest(val typeId: Int, val version: Int = SimUtil.SIMCONNECT_PROTOCOL_FS2020) {
    protected var size: Int = -1
    protected var identifier: Int = 0

    abstract fun writeRequest(buffer: ByteBuffer)

    fun write(buffer: ByteBuffer) {
        buffer.position(4)
        buffer.putInt(version)
        buffer.putInt(typeId)
        buffer.putInt(identifier)
        writeRequest(buffer)
        size = buffer.position()
        buffer.putInt(0, size)
    }
}