package com.innofy.flightecho.flight.profile

sealed class ActiveProfile {
    object Identifying : ActiveProfile()
    object NotFoundAircraft : ActiveProfile()
    object UnsupportedAircraft : ActiveProfile()

    data class Active(
        val aircraftLoadedPath: String,
        val profile: Profile,
    ) : ActiveProfile()

    val isActive get() = this is Active
    val name: String
        get() {
            if (this is Identifying)
                return "Identifying..."

            if (this is Active)
                return "${profile.name} v${profile.version}"

            return "Unknown"
        }

    fun match(aircraftLoadedPath: String): Boolean {
        return this is Active && this.aircraftLoadedPath == aircraftLoadedPath
    }
}

/*data class ActiveProfile(
    val aircraftCfg: Path,
    val aircraftLoadedPath: String,
    val title: String,
    val profile: Profile
) {
    fun match(aircraftLoadedPath: String) = this.aircraftLoadedPath == aircraftLoadedPath
}*/