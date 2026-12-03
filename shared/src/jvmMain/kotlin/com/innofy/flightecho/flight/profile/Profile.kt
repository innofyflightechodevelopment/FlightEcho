package com.innofy.flightecho.flight.profile

import com.innofy.simcall.CallEvent
import com.innofy.simcall.SimCallManager
import com.innofy.simcall.SimId
import flightsim.simconnect.SimConnectConstants
import flightsim.simconnect.SimConnectDataType
import flightsim.simconnect.SimConnectPeriod
import flightsim.simconnect.SimObjectType
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.json.Json
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

@Serializable
data class Profile(
    val name: String,
    val version: String,
    val enabled: Boolean,
    val match: ProfileMatch = ProfileMatch(),
    val variables: VariableConfig,
    val behaviors: List<BehaviorConfig>
) {
    @Transient
    val id = "${name}_${version}"

    @Transient
    val simId = SimId.get(name)

    @Transient
    val readDataSize = calculateSize()

    @Transient
    val writeDataSize = calculateSize(true)

    fun registerDataDefinitions() {
        registerDataDefinitions(this)
    }

    fun clearDataDefinitions() {
        clearDataDefinitions(this)
    }

    fun requestDataOnSimObject(
        objectId: Int = SimConnectConstants.OBJECT_ID_USER,
        period: SimConnectPeriod = SimConnectPeriod.SIM_FRAME,
        flags: Int = 0,
        origin: Int = 0,
        interval: Int = 0,
        limit: Int = 0
    ) {
        requestDataOnSimObject(this, objectId, period, flags, origin, interval, limit)
    }

    fun requestDataOnSimObjectType(
        radiusMeter: Int,
        type: SimObjectType
    ) {
        requestDataOnSimObjectType(this, radiusMeter, type)
    }

    fun setSimObjectData(
        payload: ByteArray,
        objectId: Int = SimConnectConstants.OBJECT_ID_USER
    ) {
        setSimObjectData(this, payload, objectId)
    }

    suspend fun onData(block: (Profile, Int, ByteArray) -> Unit) {
        onData(this, block)
    }

    suspend fun onDataByType(block: (Profile, Int, ByteArray) -> Unit) {
        onDataByType(this, block)
    }

    fun calculateSize(isWritable: Boolean = false): Int {
        val stack = ArrayDeque<VariableConfig>()
        stack.add(variables)

        var count = 0

        while (stack.isNotEmpty()) {
            when (val config = stack.removeLast()) {
                is VariableConfig.Variable -> {
                    if (isWritable && !config.isReadOnly && !config.tracker)
                        count += 8
                    else if (!isWritable)
                        count += 8
                }

                is VariableConfig.VariableList -> {
                    config.variables.forEach {
                        stack.add(it)
                    }
                }
            }
        }

        return count
    }

    companion object : KoinComponent {
        val JSON = Json {
            prettyPrint = true
            ignoreUnknownKeys = true
            isLenient = true
        }

        val profiles: Map<String, Profile> = loadProfiles()
        val simCallManager: SimCallManager by inject()

        fun decode(file: File): Profile {
            return JSON.decodeFromString<Profile>(file.readText())
        }

        fun decode(path: Path): Profile {
            return JSON.decodeFromString<Profile>(Files.readString(path))
        }

        fun loadProfiles(): Map<String, Profile> {
            return Files.walk(Paths.get("profiles")).use { stream ->
                stream
                    .filter {
                        Files.isRegularFile(it)
                    }
                    .filter {
                        it.fileName.toString()
                            .startsWith("profile.json", ignoreCase = true)
                    }
                    .map { filePath ->
                        runCatching {
                            decode(filePath)
                        }.getOrNull()

                    }
                    .filter { it != null }
                    .map { it!! }
                    .toList()
                    .associateBy { it.name }
            }
        }

        /*fun detectProfile(
            communityPath: Path,
            aircraftLoadedPath: String
        ): ActiveProfile {
            val aircraftCfg = AircraftConfig.findAircraftCfg(
                communityPath,
                aircraftLoadedPath
            ) ?: return NotFoundAircraft

            val title = AircraftConfig.getAircraftTitle(
                aircraftCfg
            ) ?: return NotFoundAircraft

            // 5. Profile eşleştir
            val profile = findProfileByTitle(
                title
            ) ?: return UnsupportedAircraft

            return Active(
                aircraftCfg = aircraftCfg,
                aircraftLoadedPath = aircraftLoadedPath,
                title = title,
                profile = profile
            )
        }

        fun findProfileByTitle(title: String, block: (Profile) -> Unit = {}): Profile? {
            return profiles.values.firstOrNull { profile ->
                profile.titles.any {
                    it.equals(title, ignoreCase = true)
                }
            }?.also(block)
        }

        fun findProfileByName(name: String, block: (Profile) -> Unit = {}): Profile? {
            return profiles[name]?.also(block)
        }

        fun findProfileById(id: String, block: (Profile) -> Unit = {}): Profile? {
            return profiles.values.firstOrNull { profile ->
                id == "${profile.name}_${profile.version}"
            }?.also(block)
        }*/

        fun registerDataDefinitions(profile: Profile) {
            registerDataDefinitions(profile.simId, profile.variables)
        }

        fun clearDataDefinitions(profile: Profile) {
            simCallManager.clearDataDefinition(profile.simId.readDefinitionId)
            simCallManager.clearDataDefinition(profile.simId.writeDefinitionId)
        }

        fun registerDataDefinitions(id: SimId, variable: VariableConfig) {
            when (variable) {
                is VariableConfig.VariableList -> {
                    variable.variables.forEach {
                        registerDataDefinitions(id, it)
                    }
                }

                is VariableConfig.Variable -> {
                    simCallManager.addToDataDefinition(
                        id.readDefinitionId,
                        variable.name,
                        "Number",
                        SimConnectDataType.FLOAT64
                    )

                    if (!variable.isReadOnly && !variable.tracker) {
                        simCallManager.addToDataDefinition(
                            id.writeDefinitionId,
                            variable.name,
                            "Number",
                            SimConnectDataType.FLOAT64
                        )
                    }
                }

                /*is VariableConfig.Tracker -> {
                    simCallManager.addToDataDefinition(
                        id.readDefinitionId,
                        variable.name,
                        "Number",
                        SimConnectDataType.FLOAT64
                    )

                    simCallManager.addToDataDefinition(
                        id.writeDefinitionId,
                        "L:${variable.alias}",
                        "Number",
                        SimConnectDataType.FLOAT64
                    )
                }*/
            }
        }

        fun requestDataOnSimObject(
            profile: Profile,
            objectId: Int = SimConnectConstants.OBJECT_ID_USER,
            period: SimConnectPeriod = SimConnectPeriod.SIM_FRAME,
            flags: Int = 0,
            origin: Int = 0,
            interval: Int = 0,
            limit: Int = 0
        ) {
            simCallManager.requestDataOnSimObject(
                profile.simId,
                objectId,
                period,
                flags,
                origin,
                interval,
                limit
            )
        }

        fun requestDataOnSimObjectType(
            profile: Profile,
            radiusMeter: Int,
            type: SimObjectType
        ) {
            simCallManager.requestDataOnSimObjectType(profile.simId, radiusMeter, type)
        }

        fun setSimObjectData(
            profile: Profile,
            payload: ByteArray,
            objectId: Int = SimConnectConstants.OBJECT_ID_USER
        ) {
            simCallManager.setDataOnSimObject(profile.simId, objectId, false, 1, payload)
        }

        suspend fun onData(
            profile: Profile,
            block: (Profile, Int, ByteArray) -> Unit
        ) {
            simCallManager.events.collect { event ->
                if (event is CallEvent.SimObjectData) {
                    if (profile.simId.match(event.data))
                        block(profile, event.data.objectID, event.data.data)
                }
            }
        }

        suspend fun onDataByType(
            profile: Profile,
            block: (Profile, Int, ByteArray) -> Unit
        ) {
            simCallManager.events.collect { event ->
                if (event is CallEvent.SimObjectDataType) {
                    if (profile.simId.match(event.data))
                        block(profile, event.data.objectID, event.data.data)
                }
            }
        }

    }
}