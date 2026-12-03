package com.innofy.simcall

import com.innofy.simcall.requests.HelloRequest
import com.innofy.simcall.requests.SimRequest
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

class SimCallManager2 {
    private val address = InetSocketAddress("127.0.0.1", 500)
    private var socket: SocketChannel? = null
    private val readBuffer = ByteBuffer.allocateDirect(65536)
    private val writeBuffer = ByteBuffer.allocateDirect(65536)

    private var mainJob: Job? = null
    private var dispatchJob: Job? = null

    private var connected = false
    private var currentIndex = 1
    private var packetsSent = 0
    private var bytesSent = 0
    private var packetsReceived = 0
    private var bytesReceived = 0

    fun run() {
        readBuffer.order(ByteOrder.LITTLE_ENDIAN)
        writeBuffer.order(ByteOrder.LITTLE_ENDIAN)

        mainJob = simCallMainScope.launch {
            while (isActive) {
                try {
                    if (SimulatorInfo.findRunningSimulators().isNotEmpty()) {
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

        dispatchJob = simCallDispatchScope.launch {
            var bytesRead = 0

            while (isActive) {
                if (connected) {
                    /*callDispatch()

                    yield()*/

                    readBuffer.limit(4)
                    readBuffer.position(0)

                    bytesRead = socket!!.read(readBuffer)

                    println("bytesRead: $bytesRead")

                    if (bytesRead >= 0) {
                        if (bytesRead != 4)
                            throw RuntimeException("Invalid read: $bytesRead")

                        val size = readBuffer.getInt(0)

                        println("size: $size")

                        readBuffer.position(4)
                        readBuffer.limit(size)

                        while (bytesRead < size)
                            bytesRead += socket!!.read(readBuffer)

                        readBuffer.position(0)

                        //val response = SimResponse.parse(readBuffer)

                        println()
                    }
                }
            }
        }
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