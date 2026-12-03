package com.innofy.flightecho.sim.responses

import java.nio.ByteBuffer

abstract class SimResponse(buffer: ByteBuffer) {
    protected var size = 0
    protected var version = 0
    protected var typeId = 0

    init {
        size = buffer.getInt()
        version = buffer.getInt()
        typeId = buffer.getInt()
    }

    companion object {
        fun parse(buffer: ByteBuffer): SimResponse {
            val typeId = buffer.getInt(8)

            return when (typeId) {
                0x02 -> OpenResponse(buffer)
                else -> UnknownResponse(buffer)
            }
        }
    }
}