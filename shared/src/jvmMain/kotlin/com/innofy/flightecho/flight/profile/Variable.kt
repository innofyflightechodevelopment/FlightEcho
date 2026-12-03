package com.innofy.flightecho.flight.profile

import kotlinx.serialization.Serializable

@Serializable(with = VariableSerializer::class)
sealed interface VariableConfig {
    @Serializable
    data class Variable(
        val name: String,
        val tracker: Boolean = false,
        val isReadOnly: Boolean = false,
        val interpolation: InterpolationConfig? = null,
        val modifiers: List<ModifierConfig> = emptyList()
    ) : VariableConfig

    @Serializable
    data class VariableList(
        val name: String,
        val interpolation: InterpolationConfig? = null,
        val variables: List<VariableConfig> = emptyList()
    ) : VariableConfig
}

@Serializable
data class InterpolationConfig(
    val method: InterpolationMethod = InterpolationMethod.LINEAR,
    val tension: Double = 0.0,
    val continuity: Double = 0.0,
    val bias: Double = 0.0
)

@Serializable
data class ModifierConfig(
    val type: ModifierType,
    val value: Double? = null,
    val range: Double? = null
)

@Serializable
enum class InterpolationMethod {
    NONE,
    LINEAR,
    COSINE,
    SMOOTH_STEP,
    SMOOTHER_STEP,
    HERMITE,
    STEP,   // 0 ve 1 veya ani geçişler için (Nearest / Threshold)
    ROUND // 0, 1, 2, 3, 4 gibi integer kademeler için (Linear + Round)
}

@Serializable
enum class ModifierType {
    MIN,
    MAX,
    ANGLE
}