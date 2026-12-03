package com.innofy.simcall

import flightsim.simconnect.FacilityListType
import flightsim.simconnect.NotificationPriority
import flightsim.simconnect.SimConnect
import flightsim.simconnect.SimConnectConstants
import flightsim.simconnect.SimConnectDataType
import flightsim.simconnect.SimConnectPeriod
import flightsim.simconnect.SimObjectType
import flightsim.simconnect.data.InitPosition
import flightsim.simconnect.recv.AssignedObjectHandler
import flightsim.simconnect.recv.DispatcherTask
import flightsim.simconnect.recv.EventFrameHandler
import flightsim.simconnect.recv.EventHandler
import flightsim.simconnect.recv.ExceptionHandler
import flightsim.simconnect.recv.FacilitiesListHandler
import flightsim.simconnect.recv.OpenHandler
import flightsim.simconnect.recv.QuitHandler
import flightsim.simconnect.recv.RecvAirportList
import flightsim.simconnect.recv.RecvAssignedObjectID
import flightsim.simconnect.recv.RecvEvent
import flightsim.simconnect.recv.RecvEventFrame
import flightsim.simconnect.recv.RecvException
import flightsim.simconnect.recv.RecvNDBList
import flightsim.simconnect.recv.RecvOpen
import flightsim.simconnect.recv.RecvQuit
import flightsim.simconnect.recv.RecvSimObjectData
import flightsim.simconnect.recv.RecvSimObjectDataByType
import flightsim.simconnect.recv.RecvSystemState
import flightsim.simconnect.recv.RecvVORList
import flightsim.simconnect.recv.RecvWaypointList
import flightsim.simconnect.recv.SimObjectDataHandler
import flightsim.simconnect.recv.SimObjectDataTypeHandler
import flightsim.simconnect.recv.SystemStateHandler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Duration.Companion.seconds

class SimCallManager(val appName: String) :
    OpenHandler,
    QuitHandler,
    ExceptionHandler,
    EventFrameHandler,
    EventHandler,
    SystemStateHandler,
    SimObjectDataHandler,
    SimObjectDataTypeHandler,
    AssignedObjectHandler,
    FacilitiesListHandler {
    private var simConnect: SimConnect? = null
    private var dispatcherTask: DispatcherTask? = null

    private var mainJob: Job? = null
    private var callJob: Job? = null

    val isOpen: Boolean get() = simConnect?.isClosed == false

    private val _events = MutableSharedFlow<CallEvent>(extraBufferCapacity = 256)

    val events = _events.asSharedFlow()

    private val mappedEvents = ConcurrentHashMap.newKeySet<Int>()
    private val pendingRequests = mutableMapOf<Int, String>()

    private var connected = false

    private fun checkMsfsRunning(): Boolean {
        return SimulatorInfo.findRunningSimulators().isNotEmpty()
    }

    private fun tryOpen(): Boolean {
        if (connected)
            return true

        try {
            println("tryOpen")

            simConnect = SimConnect(appName, 0)

            dispatcherTask = DispatcherTask(simConnect)
            dispatcherTask?.addHandlers(this@SimCallManager)

            connected = true

            return true
        } catch (e: Exception) {
            println("Filed to open SimConnect")
        }

        tryClose()

        return false
    }

    private fun tryClose() {
        if (!connected)
            return

        try {
            dispatcherTask?.removeHandlers(this)
            dispatcherTask = null

            simConnect?.close()
            simConnect = null

            _events.tryEmit(CallEvent.Closed)

            println("tryClose")
        } catch (e: Exception) {
        }

        connected = false
    }

    fun run() {
        mainJob = simConnectScope.launch {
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
                    println("SimConnect I/O Error: ${e.message}")
                } catch (e: Exception) {
                    println("SimConnect Error: ${e.message}")
                }
            }

            tryClose()
        }

        callJob = simCallScope.launch {
            while (isActive) {
                try {
                    if (connected) {
                        simConnect?.callDispatch(dispatcherTask)
                    }
                } catch (e: Exception) {
                    println("Dispatch Error: ${e.message}")

                    tryClose()
                }
            }
        }
    }

    fun run2() {
        simConnect = SimConnect("FlightEcho V5", 0)

        dispatcherTask = DispatcherTask(simConnect)
        dispatcherTask?.addHandlers(this@SimCallManager)

        callJob = simCallScope.launch {
            try {
                while (isActive) {
                    simConnect?.callDispatch(dispatcherTask)

                    yield()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                println("SimConnect I/O Error: ${e.message}")
            } catch (e: Exception) {
                println("SimConnect Error: ${e.message}")
            } finally {
                println("SimConnect listener stopped")
            }
        }
    }

    fun stop() {
        callJob?.cancel()
        callJob = null

        mainJob?.cancel()
        mainJob = null
    }

    fun subscribeToSystemEvent(event: SimSystemEvent) {
        simConnect?.subscribeToSystemEvent(event.id.eventId, event.name)
        trackRequest("Subscribe to System Event: ${event.name}")
    }

    fun requestSystemState(state: SimSystemState) {
        simConnect?.requestSystemState(state.id.getRequestId(0), state.name)
        trackRequest("Request System State: ${state.name}")
    }

    fun addToDataDefinition(
        definitionId: Int,
        name: String,
        unit: String,
        dataType: SimConnectDataType
    ) {
        simConnect?.addToDataDefinition(definitionId, name, unit, dataType)
        trackRequest("Add to Data Definition: $name (id: $definitionId)")
    }

    fun clearDataDefinition(definitionId: Int) {
        simConnect?.clearDataDefinition(definitionId)
        trackRequest("Clear Data Definition: $definitionId")
    }

    fun requestDataOnSimObject(
        id: SimId,
        objectId: Int = SimConnectConstants.OBJECT_ID_USER,
        period: SimConnectPeriod = SimConnectPeriod.SIM_FRAME,
        flags: Int = 0,
        origin: Int = 0,
        interval: Int = 0,
        limit: Int = 0
    ) {
        simConnect?.requestDataOnSimObject(
            id.getRequestId(objectId),
            id.readDefinitionId,
            objectId,
            period,
            flags,
            origin,
            interval,
            limit
        )
        trackRequest("Request Data on Sim Object (objectId: $objectId, defId: ${id.readDefinitionId}), period: $period")
    }

    fun requestDataOnSimObjectType(id: SimId, radiusMeter: Int, type: SimObjectType) {
        simConnect?.requestDataOnSimObjectType(
            id.readDefinitionId,
            id.readDefinitionId,
            radiusMeter,
            type
        )
        trackRequest("Request Data on Sim Object Type (type: $type, radius: $radiusMeter)")
    }

    fun setDataOnSimObject(
        id: SimId,
        objectId: Int = SimConnectConstants.OBJECT_ID_USER,
        tagged: Boolean,
        arrayCount: Int,
        bytes: ByteArray
    ) {
        simConnect?.setDataOnSimObject(id.writeDefinitionId, objectId, tagged, arrayCount, bytes)
        trackRequest("Set Data on Sim Object (objectId: $objectId, defId: ${id.writeDefinitionId})")
    }

    fun setDataOnSimObject(
        id: SimId,
        objectId: Int = SimConnectConstants.OBJECT_ID_USER,
        vararg values: Double
    ) {
        simConnect?.setDataOnSimObject(id.writeDefinitionId, objectId, *values)
        trackRequest("Set Data on Sim Object (objectId: $objectId, defId: ${id.writeDefinitionId})")
    }

    fun setDataOnSimObject(
        definitionId: Int,
        objectId: Int = SimConnectConstants.OBJECT_ID_USER,
        vararg values: Double
    ) {
        simConnect?.setDataOnSimObject(definitionId, objectId, *values)
        trackRequest("Set Data on Sim Object (objectId: $objectId, defId: $definitionId)")
    }

    fun mapClientEventToSimEvent(id: SimId, eventName: String) {
        if (mappedEvents.add(id.eventId)) {
            simConnect?.mapClientEventToSimEvent(id.eventId, eventName)
            trackRequest("Map Client Event: $eventName (eventId: ${id.eventId})")
        }
    }

    fun mapClientEventToSimEvent(event: SimClientEvent) {
        if (mappedEvents.add(event.id.eventId)) {
            simConnect?.mapClientEventToSimEvent(event.id.eventId, event.name)
            trackRequest("Map Client Event: ${event.name} (eventId: ${event.id.eventId})")
        }
    }

    fun removeClientEvent(id: SimId, groupId: Int) {
        if (mappedEvents.remove(id.eventId)) {
            simConnect?.removeClientEvent(groupId, id.eventId)
            trackRequest("Remove Client Event (eventId: ${id.eventId}), (groupId: $groupId)")
        }
    }

    fun transmitClientEvent(
        id: SimId,
        data: Int,
        objectId: Int = SimConnectConstants.OBJECT_ID_USER,
        groupId: Int = NotificationPriority.HIGHEST.ordinal,
        flags: Int = SimConnectConstants.EVENT_FLAG_GROUPID_IS_PRIORITY
    ) {
        simConnect?.transmitClientEvent(objectId, id.eventId, data, groupId, flags)
        trackRequest("Transmit Client Event (eventId: ${id.eventId}), (objectId: $objectId)")
    }

    fun transmitClientEvent(
        event: SimClientEvent,
        data: Int,
        objectId: Int = SimConnectConstants.OBJECT_ID_USER,
        groupId: Int = NotificationPriority.HIGHEST.ordinal,
        flags: Int = SimConnectConstants.EVENT_FLAG_GROUPID_IS_PRIORITY
    ) {
        simConnect?.transmitClientEvent(objectId, event.id.eventId, data, groupId, flags)
        trackRequest("Transmit Client Event (eventId: ${event.id.eventId}), (objectId: $objectId)")
    }

    fun aICreateNonATCAircraft(
        id: SimId,
        trackingId: Int,
        title: String,
        tailNumber: String,
        initPos: InitPosition
    ) {
        simConnect?.aICreateNonATCAircraft(title, tailNumber, initPos, id.getRequestId(trackingId))
        trackRequest("AI Create Non-ATC Aircraft: $title (tail: $tailNumber)")
    }

    fun aIRemoveObject(id: SimId, trackingId: Int, objectId: Int) {
        simConnect?.aIRemoveObject(objectId, id.getRequestId(trackingId))
        trackRequest("AI Remove Object (objectId: $objectId)")
    }

    fun requestFacilitiesList(id: SimId, type: FacilityListType) {
        simConnect?.requestFacilitiesList(type, id.eventId)

        trackRequest("Request Facility List (type: $type)")
    }

    override fun handleOpen(
        connect: SimConnect,
        open: RecvOpen
    ) {
        println("Open")

        mappedEvents.clear()

        _events.tryEmit(CallEvent.Open(open))
    }

    override fun handleQuit(
        connect: SimConnect,
        quit: RecvQuit
    ) {
        _events.tryEmit(CallEvent.Quit(quit))
    }

    override fun handleException(
        connect: SimConnect,
        exception: RecvException
    ) {
        val sendId = exception.sendID
        val index = exception.index
        val errorType = exception.exception

        val requestName = pendingRequests.remove(sendId) ?: "Unknown Request"

        println("⚠️ SimConnect Exception: [$errorType] in request '$requestName' (SendID: $sendId, Parameter Index: $index)")

        _events.tryEmit(CallEvent.Exception(exception))
    }

    override fun handleEvent(
        connect: SimConnect,
        event: RecvEvent
    ) {
        _events.tryEmit(CallEvent.Event(event))
    }

    override fun handleEventFrame(
        connect: SimConnect,
        frame: RecvEventFrame
    ) {
        _events.tryEmit(CallEvent.EventFrame(frame))
    }

    override fun handleSystemState(
        connect: SimConnect,
        state: RecvSystemState
    ) {
        _events.tryEmit(CallEvent.SystemState(state))
    }

    override fun handleSimObject(
        connect: SimConnect,
        data: RecvSimObjectData
    ) {
        _events.tryEmit(CallEvent.SimObjectData(data))
    }

    override fun handleSimObjectType(
        connect: SimConnect,
        data: RecvSimObjectDataByType
    ) {
        _events.tryEmit(CallEvent.SimObjectDataType(data))
    }

    override fun handleAssignedObject(
        connect: SimConnect,
        data: RecvAssignedObjectID
    ) {
        _events.tryEmit(CallEvent.AssignedObjectId(data))
    }

    override fun handleAirportList(
        connect: SimConnect,
        list: RecvAirportList
    ) {
        _events.tryEmit(CallEvent.AirportList(list))
    }

    override fun handleWaypointList(
        connect: SimConnect,
        list: RecvWaypointList
    ) {
    }

    override fun handleVORList(
        connect: SimConnect,
        list: RecvVORList
    ) {
    }

    override fun handleNDBList(
        connect: SimConnect,
        list: RecvNDBList
    ) {
    }

    private fun trackRequest(description: String) {
        simConnect?.let {
            val sendId = it.lastSentPacketID
            pendingRequests[sendId] = description
        }
    }
}
