package com.innofy.flightecho.flight.core

import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path

object SimConfig {
    fun readIniSection(
        file: Path,
        sectionName: String
    ): Map<String, String> {
        val result = mutableMapOf<String, String>()
        var currentSection = ""

        Files.readAllLines(file, StandardCharsets.UTF_8).forEach { line ->
            val value = line.trim()

            if (value.isEmpty() || value.startsWith(";") || value.startsWith("#")) {
                return@forEach
            }

            if (value.startsWith("[") && value.endsWith("]")) {
                currentSection = value.substring(1, value.length - 1).trim()
                return@forEach
            }

            if (currentSection.equals(sectionName, ignoreCase = true)) {
                val separator = value.indexOf("=")

                if (separator > 0) {
                    val key = value.substring(0, separator).trim()
                    val content = value.substring(separator + 1).trim()

                    result[key] = content
                        .removeSurrounding("\"")
                        .removeSurrounding("'")
                }
            }
        }

        return result
    }
}