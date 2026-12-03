package com.innofy.flightecho.flight.profile

import kotlinx.serialization.Serializable

@Serializable
data class ConditionGroup(
    val operator: LogicalOperator = LogicalOperator.AND,
    val rules: List<ConditionRule>
)

@Serializable
data class ConditionRule(
    val variable: String,
    val comparison: ComparisonOperator,
    val value: Double,
    val tracker: Boolean = false
)

@Serializable
enum class LogicalOperator {
    AND,
    OR
}

@Serializable
enum class ComparisonOperator {
    EQUAL,
    NOT_EQUAL,
    GREATER_THAN,
    GREATER_THAN_OR_EQUAL,
    LESS_THAN,
    LESS_THAN_OR_EQUAL
}