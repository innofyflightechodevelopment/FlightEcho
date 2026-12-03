package com.innofy.flightecho.flight.profile

import kotlinx.serialization.Serializable

@Serializable
data class BehaviorTrigger(
    val type: TriggerType,
    val variable: String? = null,
    val event: String? = null
)

@Serializable
enum class TriggerType {
    VARIABLE,
    EVENT,
    CONTINUOUS
}