package com.innofy.flightecho.flight.models

import kotlinx.serialization.SerialInfo

@SerialInfo
@Target(AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.RUNTIME)
annotation class SimVarDefinition(
    val name: String,
    val units: String = "",
    val isReadOnly: Boolean = false,
    val stringWidth: Int = 256
)