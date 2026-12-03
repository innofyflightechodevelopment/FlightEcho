package com.innofy.flightecho.flight.profile

import com.innofy.flightecho.watcher.watchDirectory
import flightsim.simconnect.SimObjectType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import kotlin.time.Duration.Companion.milliseconds

object ProfileManager {
    val profilesDir: Path = Paths.get("profiles")

    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _profiles = MutableStateFlow<Map<String, Profile>>(emptyMap())
    val profilesFlow = _profiles.asStateFlow()
    val profiles get() = profilesFlow.value

    private val _activeProfile = MutableStateFlow<ActiveProfile>(ActiveProfile.Identifying)
    val activeProfileFlow = _activeProfile.asStateFlow()
    val activeProfile get() = activeProfileFlow.value

    val ai get() = profiles.values.filter { it.enabled && !it.match.user }

    init {
        reloadProfiles()

        watchDirectory(path = profilesDir, scope = scope, debounce = 500.milliseconds) {
            println("[ProfileManager] Profile directory change detected. Reloading profiles...")
            reloadProfiles()
        }
    }

    fun update(activeProfile: ActiveProfile) {
        _activeProfile.update { activeProfile }
    }

    fun detect(
        isUser: Boolean,
        category: SimObjectType? = null,
        title: String? = null,
        cfgTitle: String? = null,
        aircraftLoadedPath: String? = null
    ): List<Profile> {
        return profiles.values.filter {
            it.match.matches(
                isUser,
                category,
                title,
                cfgTitle,
                aircraftLoadedPath
            )
        }
    }

    fun findProfileById(id: String?, block: (Profile) -> Unit = {}): Profile? {
        return profiles.values.firstOrNull { profile ->
            id == "${profile.name}_${profile.version}"
        }?.also(block)
    }

    fun reloadProfiles(): Map<String, Profile> {
        if (!Files.exists(profilesDir)) {
            _profiles.value = emptyMap()
            return emptyMap()
        }

        val loadedMap = runCatching {
            Files.walk(profilesDir).use { stream ->
                stream
                    .filter { Files.isRegularFile(it) }
                    .filter { it.fileName.toString().startsWith("profile.json", ignoreCase = true) }
                    .map { filePath ->
                        runCatching { Profile.decode(filePath) }.getOrNull()
                    }
                    .filter { it != null }
                    .map { it!! }
                    .toList()
                    .associateBy { it.id }
            }
        }.getOrDefault(emptyMap())

        _profiles.value = loadedMap

        return loadedMap
    }
}
