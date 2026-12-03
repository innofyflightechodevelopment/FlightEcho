package com.innofy.flightecho.feature.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp

@Composable
fun SpeedButton(
    enabled: Boolean = true,
    onSpeedChange: (Double) -> Unit
) {
    val speeds = doubleArrayOf(0.25, 0.5, 0.75, 1.0, 1.5, 2.0, 3.0, 4.0, 8.0, 16.0)

    var selectedSpeed by remember { mutableDoubleStateOf(1.0) }
    var expanded by remember { mutableStateOf(false) }

    Box {
        Button(
            enabled = enabled,
            onClick = { expanded = true },
            contentPadding = PaddingValues(horizontal = 0.dp)
        ) {
            Text("x$selectedSpeed")
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            speeds.forEach { speed ->
                DropdownMenuItem(
                    text = {
                        Text("x$speed")
                    },
                    onClick = {
                        selectedSpeed = speed
                        expanded = false
                        onSpeedChange(selectedSpeed)
                    }
                )
            }
        }
    }
}