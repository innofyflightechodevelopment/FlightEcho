package com.innofy.flightecho.flight.profile

import com.innofy.flightecho.flight.core.readDouble

object ProfileVariable {
    fun getVariable(profile: Profile, variableName: String, payload: ByteArray): Double {
        return payload.readDouble(getVariableOffset(profile, variableName))
    }

    fun getVariableOffset(
        profile: Profile,
        variableName: String,
        isWritable: Boolean = false
    ): Int {
        val allVariables = mutableListOf<VariableConfig.Variable>()

        // Recursive (özyinelemeli) olarak tüm değişkenleri düz bir listeye topluyoruz
        fun collect(config: VariableConfig) {
            when (config) {
                is VariableConfig.Variable -> allVariables.add(config)
                is VariableConfig.VariableList -> config.variables.forEach { collect(it) }
            }
        }

        collect(profile.variables)

        var offset = 0

        for ((name, tracker, isReadOnly) in allVariables) {
            val isValid = !isWritable || !isReadOnly && !tracker

            if (isValid) {
                if (name.equals(variableName, ignoreCase = true)) {
                    return offset
                }
                offset += 8 // Her Double (FLOAT64) değişken 8 byte yer kaplar
            }
        }

        return -1 // Değişken bulunamadıysa
    }
}