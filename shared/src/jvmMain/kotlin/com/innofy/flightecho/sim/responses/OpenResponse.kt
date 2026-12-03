package com.innofy.flightecho.sim.responses

import com.innofy.flightecho.sim.SimUtil
import java.nio.ByteBuffer

class OpenResponse(buffer: ByteBuffer) : SimResponse(buffer) {
    var applicationName: String? = null
    var applicationVersionMajor: Int = 0
    var applicationVersionMinor: Int = 0
    var applicationBuildMajor: Int = 0
    var applicationBuildMinor: Int = 0
    var simConnectVersionMajor: Int = 0
    var simConnectVersionMinor: Int = 0
    var simConnectBuildMajor: Int = 0
    var simConnectBuildMinor: Int = 0
    var reserved1: Int = 0
    var reserved2: Int = 0

    init {
        applicationName = SimUtil.readString(buffer, 256)
        applicationVersionMajor = buffer.getInt()
        applicationVersionMinor = buffer.getInt()
        applicationBuildMajor = buffer.getInt()
        applicationBuildMinor = buffer.getInt()
        simConnectVersionMajor = buffer.getInt()
        simConnectVersionMinor = buffer.getInt()
        simConnectBuildMajor = buffer.getInt()
        simConnectBuildMinor = buffer.getInt()
        reserved1 = buffer.getInt()
        reserved2 = buffer.getInt()
    }
}