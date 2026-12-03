package com.innofy.simcall

import flightsim.simconnect.recv.RecvAirportList
import flightsim.simconnect.recv.RecvAssignedObjectID
import flightsim.simconnect.recv.RecvEvent
import flightsim.simconnect.recv.RecvEventFrame
import flightsim.simconnect.recv.RecvException
import flightsim.simconnect.recv.RecvOpen
import flightsim.simconnect.recv.RecvQuit
import flightsim.simconnect.recv.RecvSimObjectData
import flightsim.simconnect.recv.RecvSimObjectDataByType
import flightsim.simconnect.recv.RecvSystemState

sealed interface CallEvent {
    data class Open(val open: RecvOpen) : CallEvent
    data class Quit(val quit: RecvQuit) : CallEvent
    object Closed : CallEvent
    data class Exception(val exception: RecvException) : CallEvent
    data class Event(val event: RecvEvent) : CallEvent
    data class EventFrame(val frame: RecvEventFrame) : CallEvent
    data class SystemState(val state: RecvSystemState) : CallEvent
    data class SimObjectData(val data: RecvSimObjectData) : CallEvent
    data class SimObjectDataType(val data: RecvSimObjectDataByType) : CallEvent

    data class AssignedObjectId(val data: RecvAssignedObjectID) : CallEvent
    data class AirportList(val list: RecvAirportList) : CallEvent
}