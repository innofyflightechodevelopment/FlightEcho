package com.innofy.flightecho.flight.core

import com.innofy.flightecho.flight.sim.SimulatorInstallInfo
import java.io.File
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

object AircraftConfig {
    fun findTitle(sim: SimulatorInstallInfo, aircraftLoadedPath: String): String? {
        val aircraftCfg = findAircraftCfg(
            sim,
            aircraftLoadedPath
        ) ?: return null

        return getAircraftTitle(
            aircraftCfg
        )
    }

    fun findAircraftCfg(sim: SimulatorInstallInfo, aircraftPath: String): Path? {
        val relativePath = Paths.get(
            aircraftPath.replace('\\', File.separatorChar)
        ).normalize()

        if (relativePath.isAbsolute) return null

        // 1. Önce Community klasöründe ara
        sim.communityPath?.toPath()?.let { community ->
            if (Files.isDirectory(community)) {
                findInBasePath(community, relativePath)?.let { return it }
            }
        }

        // 2. Sonrasında Official içerik klasöründe ara (OneStore veya Steam)
        sim.officialContent?.toPath()?.let { official ->
            if (Files.isDirectory(official)) {
                findInBasePath(official, relativePath)?.let { return it }
            }
        }

        return null
    }

    fun getAircraftTitle(
        aircraftCfg: Path
    ): String? {
        val flightSim = SimConfig.readIniSection(
            aircraftCfg,
            "FLTSIM.0"
        )

        return flightSim["title"]
    }

    fun getAircraftTitles(aircraftCfg: Path): List<String> {
        val titles = mutableListOf<String>()
        var currentSection = ""

        try {
            Files.readAllLines(aircraftCfg, StandardCharsets.UTF_8).forEach { line ->
                val value = line.trim()
                if (value.startsWith("[") && value.endsWith("]")) {
                    currentSection = value.substring(1, value.length - 1).trim()
                }
                if (currentSection.startsWith("FLTSIM.", ignoreCase = true)) {
                    val separator = value.indexOf("=")
                    if (separator > 0) {
                        val key = value.substring(0, separator).trim()
                        if (key.equals("title", ignoreCase = true)) {
                            val content = value.substring(separator + 1).trim()
                                .removeSurrounding("\"")
                                .removeSurrounding("'")
                            titles.add(content)
                        }
                    }
                }
            }
        } catch (_: Exception) {}

        return titles
    }

    private fun findInBasePath(basePath: Path, relativePath: Path): Path? {
        return Files.list(basePath).use { stream ->
            stream
                .filter { Files.isDirectory(it) }
                .sorted(compareBy { it.toString() })
                .map { it.resolve(relativePath) }
                .filter { Files.isRegularFile(it) }
                .findFirst()
                .orElse(null)
        }
    }
}
