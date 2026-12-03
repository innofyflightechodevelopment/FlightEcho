package com.innofy.flightecho.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.innofy.flightecho.feature.navigator.AppNavigator
import flightecho.shared.generated.resources.Res
import flightecho.shared.generated.resources.settings_general
import flightecho.shared.generated.resources.settings_profiles
import flightecho.shared.generated.resources.settings_traffic
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

enum class SettingsCategory(val titleRes: StringResource, val content: @Composable () -> Unit) {
    GENERAL(Res.string.settings_general, { GeneralSettings() }),
    TRAFFIC(Res.string.settings_traffic, { TrafficSettings() }),
    PROFILES(Res.string.settings_profiles, { TrafficSettings() })
}

@Composable
fun SettingsScreen(initialCategory: SettingsCategory = SettingsCategory.GENERAL) {
    var selectedCategory by remember {
        mutableStateOf(initialCategory)
    }

    Row(
        modifier = Modifier.fillMaxSize()
    ) {
        SettingsMenu(selectedCategory) { category ->
            selectedCategory = category
        }

        VerticalDivider()

        Box(
            modifier = Modifier
                .wrapContentSize()
                .padding(24.dp)
        ) {
            selectedCategory.content()
        }
    }
}

@Composable
fun SettingsMenu(selectedCategory: SettingsCategory, onSelect: (SettingsCategory) -> Unit) {
    Column(
        modifier = Modifier
            .width(IntrinsicSize.Max)
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(0.dp)
    ) {
        IconButton(
            onClick = {
                AppNavigator.navigateBack()
            }
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back"
            )
        }

        SettingsCategory.entries.forEach { category ->
            SettingsMenuItem(
                category.titleRes,
                selectedCategory == category
            ) {
                onSelect(category)
            }
        }
    }
}

@Composable
fun SettingsMenuItem(
    titleRes: StringResource,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clickable(onClick = onClick),
        color = if (selected)
            MaterialTheme.colorScheme.primaryContainer
        else
            Color.Transparent,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = stringResource(titleRes),
            modifier = Modifier.padding(12.dp)
        )
    }
}