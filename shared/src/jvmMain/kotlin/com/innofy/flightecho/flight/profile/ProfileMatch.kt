package com.innofy.flightecho.flight.profile

import com.innofy.flightecho.flight.core.AircraftConfig
import com.innofy.flightecho.flight.sim.SimulatorManager
import flightsim.simconnect.SimObjectType
import kotlinx.serialization.Serializable

@Serializable
data class ProfileMatch(
    val user: Boolean = false,
    val radiusMeter: Int = 0,
    val categories: List<SimObjectType> = emptyList(),
    val titles: List<String> = emptyList(),
    val cfgTitles: List<String> = emptyList()
) {
    fun matches(
        isUser: Boolean,
        category: SimObjectType? = null,
        title: String? = null,
        cfgTitle: String? = null,
        aircraftLoadedPath: String? = null
    ): Boolean {
        if (user != isUser) {
            return false
        }

        if (categories.isNotEmpty()) {
            if (category == null || category !in categories) {
                return false
            }
        }

        val hasTitles = titles.isNotEmpty()
        val hasCfgTitles = cfgTitles.isNotEmpty()

        if (hasTitles || hasCfgTitles) {
            var matched = false

            if (hasTitles && title != null) {
                matched = titles.any { it.equals(title, ignoreCase = true) }
            }

            if (!matched && hasCfgTitles && cfgTitle != null) {
                matched = cfgTitles.any { it.equals(cfgTitle, ignoreCase = true) }
            }

            if (!matched && hasCfgTitles && aircraftLoadedPath != null) {
                val sim = SimulatorManager.first()
                val aircraftCfg = AircraftConfig.findAircraftCfg(sim, aircraftLoadedPath)
                if (aircraftCfg != null) {
                    val fileTitles = AircraftConfig.getAircraftTitles(aircraftCfg)
                    matched = cfgTitles.any { profileCfg ->
                        fileTitles.any { it.equals(profileCfg, ignoreCase = true) }
                    }
                }
            }

            if (!matched) {
                return false
            }
        }

        return true
    }
}
