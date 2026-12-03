package com.innofy.flightecho.flight.systems

import com.innofy.flightecho.flight.behaviors.EventManager
import com.innofy.flightecho.flight.behaviors.TrackerStore
import com.innofy.flightecho.flight.behaviors.VariableStore
import com.innofy.flightecho.flight.profile.ActionType
import com.innofy.flightecho.flight.profile.BehaviorAction
import com.innofy.flightecho.flight.profile.BehaviorConfig
import com.innofy.flightecho.flight.profile.ComparisonOperator
import com.innofy.flightecho.flight.profile.ConditionGroup
import com.innofy.flightecho.flight.profile.ConditionRule
import com.innofy.flightecho.flight.profile.ExecutionMode
import com.innofy.flightecho.flight.profile.LogicalOperator
import com.innofy.flightecho.flight.profile.Profile
import com.innofy.flightecho.flight.session.SessionState
import com.innofy.flightecho.flight.session.session
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

data class BehaviorState(
    var lastResult: Boolean = false,
    var lastExecutionTime: Long = 0,
    var executionCount: Int = 0,
    var initialized: Boolean = false
)

class BehaviorEngine : IFlightSystem {
    private val objectStates = mutableMapOf<Int, MutableMap<String, BehaviorState>>()

    private val eventManager get() = session.registry.getOrPut<EventManager> { EventManager(session) }

    private val variableStore
        get() = session.registry.getOrPut<VariableStore> {
            VariableStore(
                session
            )
        }

    private val trackerStore get() = session.registry.getOrPut<TrackerStore> { TrackerStore() }

    private val session by session<SessionState.Play>(
        scope = systemScope,
        onStart = {
        },
        onStop = {
            objectStates.clear()
        }
    )

    fun evaluate(
        profile: Profile,
        trackingId: Int
    ) {
        val states = objectStates.getOrPut(trackingId) { mutableMapOf() }

        profile.behaviors.forEach { behavior ->
            evaluate(behavior, trackingId, states)
        }
    }

    private fun evaluate(
        behavior: BehaviorConfig,
        trackingId: Int,
        states: MutableMap<String, BehaviorState>
    ) {
        if (behavior is BehaviorConfig.BehaviorList) {
            behavior.behaviors.forEach { evaluate(it, trackingId, states) }
        }

        if (behavior is BehaviorConfig.Behavior) {
            evaluate(behavior, trackingId, states)
        }
    }

    private fun evaluate(
        behavior: BehaviorConfig.Behavior,
        trackingId: Int,
        states: MutableMap<String, BehaviorState>
    ) {
        if (!behavior.enabled) return

        val state = states.getOrPut(behavior.name) {
            BehaviorState()
        }

        val result =
            behavior.conditions?.let { evaluateConditions(it, trackingId) } ?: true

        if (!state.initialized) {
            state.lastResult = result
            state.initialized = true

            if (behavior.execution.mode == ExecutionMode.WHILE_TRUE && result) {
                execute(behavior, trackingId, state)
            }

            return
        }

        val previousResult = state.lastResult
        state.lastResult = result

        val shouldExecute = when (behavior.execution.mode) {
            ExecutionMode.ON_TRUE -> !previousResult && result
            ExecutionMode.WHILE_TRUE -> result
            ExecutionMode.ON_FALSE -> previousResult && !result
        }

        if (!shouldExecute) return

        execute(behavior, trackingId, state)
    }

    private fun execute(
        behavior: BehaviorConfig.Behavior,
        trackingId: Int,
        state: BehaviorState
    ) {
        if (behavior.execution.maxExecutions > 0 && state.executionCount >= behavior.execution.maxExecutions) return

        val now = System.currentTimeMillis()
        if (behavior.execution.cooldown > 0 && now - state.lastExecutionTime < behavior.execution.cooldown) return

        if (behavior.execution.delay > 0) {
            systemScope.launch {
                delay(behavior.execution.delay.milliseconds)

                behavior.actions.forEach { action ->
                    executeAction(action, trackingId)
                }
            }
        } else {
            behavior.actions.forEach { action ->
                executeAction(action, trackingId)
            }
        }

        state.lastExecutionTime = now
        state.executionCount++
    }

    private fun evaluateConditions(
        conditions: ConditionGroup,
        trackingId: Int
    ): Boolean {
        return when (conditions.operator) {
            LogicalOperator.AND -> conditions.rules.all { evaluateRule(it, trackingId) }
            LogicalOperator.OR -> conditions.rules.any { evaluateRule(it, trackingId) }
        }
    }

    private fun evaluateRule(rule: ConditionRule, trackingId: Int): Boolean {
        val currentValue = if (rule.tracker) {
            trackerStore.read(trackingId, rule.variable)
        } else {
            variableStore.read(trackingId, rule.variable)
        } ?: return false

        return when (rule.comparison) {
            ComparisonOperator.EQUAL -> currentValue == rule.value
            ComparisonOperator.NOT_EQUAL -> currentValue != rule.value
            ComparisonOperator.GREATER_THAN -> currentValue > rule.value
            ComparisonOperator.GREATER_THAN_OR_EQUAL -> currentValue >= rule.value
            ComparisonOperator.LESS_THAN -> currentValue < rule.value
            ComparisonOperator.LESS_THAN_OR_EQUAL -> currentValue <= rule.value
        }
    }

    private fun executeAction(action: BehaviorAction, trackingId: Int) {
        val rawValue = when {
            action.variable != null && action.tracker -> trackerStore.read(
                trackingId,
                action.variable
            )

            action.variable != null && !action.tracker -> variableStore.read(
                trackingId,
                action.variable
            )

            else -> null
        }

        val finalValue: Double? = when {
            rawValue != null && action.value != null -> rawValue * action.value
            rawValue != null -> rawValue
            else -> action.value
        }

        when (action.type) {
            ActionType.SEND_EVENT -> {
                if (action.event != null && finalValue != null) {
                    eventManager.transmitClientEvent(
                        trackingId,
                        action.event,
                        finalValue.toInt()
                    )
                }
            }

            ActionType.WRITE_VARIABLE -> {
                if (action.variable != null && finalValue != null) {
                    if (action.tracker) {
                        trackerStore.update(trackingId, action.variable, finalValue)
                    } else {
                        variableStore.write(
                            trackingId,
                            action.variable,
                            finalValue
                        )
                    }
                }
            }
        }
    }
}