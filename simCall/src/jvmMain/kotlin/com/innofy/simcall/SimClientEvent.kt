package com.innofy.simcall

sealed class SimClientEvent(
    val id: SimId,
    val name: String
) {
    object FreezeLatLonSet :
        SimClientEvent(SimId.get("FreezeLatLongSetEvent"), "FREEZE_LATITUDE_LONGITUDE_SET")

    object FreezeAltitudeSet :
        SimClientEvent(SimId.get("FreezeAltitudeSetEvent"), "FREEZE_ALTITUDE_SET")

    object FreezeAttitudeSet :
        SimClientEvent(SimId.get("FreezeAttitudeSetEvent"), "FREEZE_ATTITUDE_SET")
}