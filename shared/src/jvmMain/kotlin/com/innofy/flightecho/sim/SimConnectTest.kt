package com.innofy.flightecho.sim

import com.innofy.flightecho.flight.core.SimulatorInfo
import com.innofy.flightecho.flight.core.simCallTestScope
import com.innofy.flightecho.flight.core.simConnectTestScope
import com.innofy.flightecho.sim.requests.HelloRequest
import com.innofy.flightecho.sim.requests.SimRequest
import com.innofy.flightecho.sim.responses.SimResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.InetSocketAddress
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.SocketChannel
import kotlin.time.Duration.Companion.seconds

class SimConnectTest {
    private val address = InetSocketAddress("127.0.0.1", 500)
    private val protocol = 4
    private var socket: SocketChannel? = null
    private val readBuffer = ByteBuffer.allocateDirect(65536)
    private val writeBuffer = ByteBuffer.allocateDirect(65536)

    private var mainJob: Job? = null
    private var callJob: Job? = null

    private var connected = false
    private var currentIndex = 1
    private var packetsSent = 0
    private var bytesSent = 0
    private var packetsReceived = 0
    private var bytesReceived = 0

    fun run() {
        readBuffer.order(ByteOrder.LITTLE_ENDIAN)
        writeBuffer.order(ByteOrder.LITTLE_ENDIAN)

        mainJob = simConnectTestScope.launch {
            while (isActive) {
                try {
                    if (checkMsfsRunning()) {
                        if (!tryOpen())
                            tryClose()
                    }

                    delay(10.seconds)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: IOException) {
                    println("SimConnectTest I/O Error: ${e.message}")
                } catch (e: Exception) {
                    println("SimConnectTest Error: ${e.message}")
                }
            }

            tryClose()
        }

        callJob = simCallTestScope.launch {
            var bytesRead = 0

            while (isActive) {
                if (connected) {
                    /*callDispatch()

                    yield()*/

                    readBuffer.limit(4)
                    readBuffer.position(0)

                    bytesRead = socket!!.read(readBuffer)

                    if (bytesRead >= 0) {
                        println("bytesRead: $bytesRead")

                        if (bytesRead != 4)
                            throw RuntimeException("Die Länge des Pakets konnte nicht gelesen werden: $bytesRead")

                        val size = readBuffer.getInt(0)
                        readBuffer.position(4)
                        readBuffer.limit(size)

                        while (bytesRead < size)
                            bytesRead += socket!!.read(readBuffer)

                        readBuffer.position(0)

                        val response = SimResponse.parse(readBuffer)

                        println()
                    }
                }
            }
        }
    }

    private fun checkMsfsRunning(): Boolean {
        return SimulatorInfo.findRunningSimulators().isNotEmpty()
    }

    private fun tryOpen(): Boolean {
        if (connected)
            return true

        try {
            socket = SocketChannel.open(address)

            open()

            connected = true

            return true
        } catch (e: Exception) {
            println("Filed to open SimConnectTest")
        }

        tryClose()

        return false
    }

    private fun tryClose() {
        if (!connected)
            return

        try {
            socket?.close()
            socket = null
        } catch (e: Exception) {
        }

        connected = false
    }

    private fun write(request: SimRequest) {
        synchronized(writeBuffer) {
            writeBuffer.clear()
            request.write(writeBuffer)
            writeBuffer.flip()
            socket!!.write(writeBuffer)
        }
    }

    private fun open() {
        write(HelloRequest("FlightEcho V5 Test"))
    }
}