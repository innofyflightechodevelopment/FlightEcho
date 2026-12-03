package com.innofy.flightecho.flight.systems

import com.innofy.flightecho.flight.frame.FrameInterpolator
import com.innofy.flightecho.flight.frame.FrameStore
import com.innofy.flightecho.flight.profile.Profile
import com.innofy.flightecho.flight.profile.ProfileManager
import com.innofy.flightecho.flight.session.SessionState
import com.innofy.flightecho.flight.session.session
import com.innofy.flightecho.settings.SettingsManager
import kotlinx.coroutines.launch

class FrameBroadcast(
    val flightEngine: FlightEngine,
    val frameStore: FrameStore,
    val aiSpawner: AiSpawner,
    val behaviorEngine: BehaviorEngine,
    val settingsManager: SettingsManager
) : IFlightSystem {
    private val registeredProfiles = mutableMapOf<String, Profile>()

    private val session by session<SessionState.Play>(
        scope = systemScope,
        onStart = {
        },
        onStop = {
            unregisterProfiles()
        }
    )

    init {
        systemScope.launch {
            flightEngine.telemetry.collect { telemetry ->
                update(telemetry)
            }
        }
    }

    private fun update(telemetry: Telemetry) {
        if (session.isActive && flightEngine.mode.value.isPlaying) {
            frameStore.update(telemetry.flightTime)

            frameStore.processFrame(telemetry.flightTime) { group ->
                ProfileManager.findProfileById(group.profileId) { profile ->
                    registerProfile(profile)

                    val interpolatedFrame =
                        FrameInterpolator.interpolate(
                            session,
                            profile,
                            group.trackingId,
                            telemetry.flightTime,
                            group.frames
                        )

                    if (profile.match.user != false) {
                        behaviorEngine.evaluate(
                            profile,
                            group.trackingId
                        )

                        profile.setSimObjectData(interpolatedFrame)
                    } else {
                        aiSpawner.spawn(
                            profile = profile,
                            trackingId = group.trackingId,
                            objectInfo = group.objectInfo,
                            positionInfo = group.positionInfo
                        )

                        session.trackingRegistry.resolveObjectId(group.trackingId) { objectId ->
                            behaviorEngine.evaluate(profile, group.trackingId)

                            profile.setSimObjectData(
                                objectId = objectId,
                                payload = interpolatedFrame
                            )
                        }
                    }
                }
            }
        }
    }

    private fun registerProfile(profile: Profile) {
        if (registeredProfiles.containsKey(profile.id)) return

        profile.registerDataDefinitions()

        registeredProfiles[profile.id] = profile
    }

    private fun unregisterProfiles() {
        registeredProfiles.values.forEach { profile ->
            profile.clearDataDefinitions()
        }

        registeredProfiles.clear()
    }
}