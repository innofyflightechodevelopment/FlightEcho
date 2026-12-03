package com.innofy.flightecho.flight.core

enum class SimulatorVersion {
    MSFS_2020,
    MSFS_2024
}

data class SimulatorProcessInfo(
    val version: SimulatorVersion,
    val pid: Long
)

object SimulatorInfo {
    fun findRunningSimulators(): List<SimulatorProcessInfo> {
        return ProcessHandle.allProcesses()
            .toList()
            .mapNotNull { process ->
                val name = process.info().command()
                    .orElse("")
                    .substringAfterLast('\\')
                    .substringAfterLast('/')

                val version = when {
                    name.equals("FlightSimulator.exe", ignoreCase = true) ->
                        SimulatorVersion.MSFS_2020

                    name.equals("FlightSimulator2024.exe", ignoreCase = true) ->
                        SimulatorVersion.MSFS_2024

                    else -> null
                }

                version?.let {
                    SimulatorProcessInfo(it, process.pid())
                }
            }
    }
}