package com.innofy.flightecho.flight.profile

import kotlinx.serialization.Serializable

@Serializable(with = BehaviorSerializer::class)
sealed interface BehaviorConfig {
    @Serializable
    data class Behavior(
        val name: String,
        val enabled: Boolean = true,
        //val trigger: BehaviorTrigger,
        val conditions: ConditionGroup? = null,
        val execution: BehaviorExecution = BehaviorExecution(),
        val actions: List<BehaviorAction>
    ) : BehaviorConfig

    @Serializable
    data class BehaviorList(
        val name: String,
        val behaviors: List<BehaviorConfig> = emptyList()
    ) : BehaviorConfig
}

/*@Serializable
data class BehaviorConfig(
    val name: String,
    val enabled: Boolean = true,
    //val trigger: BehaviorTrigger,
    val conditions: ConditionGroup? = null,
    val execution: BehaviorExecution = BehaviorExecution(),
    val actions: List<BehaviorAction>
)*/

@Serializable
data class BehaviorExecution(
    val mode: ExecutionMode = ExecutionMode.ON_TRUE,
    val cooldown: Long = 0,
    val delay: Long = 0,
    val maxExecutions: Int = 0
)

@Serializable
enum class ExecutionMode {
    ON_TRUE,
    WHILE_TRUE,
    ON_FALSE
}

@Serializable
data class BehaviorAction(
    val type: ActionType,
    val variable: String? = null,
    val event: String? = null,
    val value: Double? = null,
    val tracker: Boolean = false
)

@Serializable
enum class ActionType {
    WRITE_VARIABLE,
    SEND_EVENT
}