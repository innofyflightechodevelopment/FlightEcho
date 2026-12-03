package com.innofy.flightecho.feature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun MenuBar(
    modifier: Modifier = Modifier,
    content: MenuScope.() -> Unit
) {
    val scope = MenuScope().apply(content)

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        scope.items.forEach { item ->
            var expanded by remember { mutableStateOf(false) }

            Box {
                TextButton(
                    contentPadding = PaddingValues(
                        horizontal = 12.dp,
                        vertical = 6.dp
                    ),
                    onClick = {
                        item.onClick(item)

                        if (item.items.isNotEmpty())
                            expanded = !expanded
                    }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        item.icon?.let {
                            Icon(
                                imageVector = it,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Text(
                            text = if (item.titleRes != null) stringResource(item.titleRes) else item.title,
                            color = if (expanded)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                if (item.items.isNotEmpty()) {
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        item.items.forEach { item ->
                            if (item.divider) {
                                HorizontalDivider()
                            } else {
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = if (item.titleRes != null) stringResource(item.titleRes) else item.title,
                                                modifier = Modifier.weight(1f)
                                            )

                                            item.shortcut?.let {
                                                Text(
                                                    text = it,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                        }
                                    },
                                    leadingIcon = item.icon?.let {
                                        {
                                            Icon(
                                                imageVector = it,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    },
                                    enabled = item.enabled,
                                    onClick = {
                                        expanded = false

                                        item.onClick(item)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

class MenuScope {
    internal val items = mutableListOf<MenuItem>()

    fun MenuItem(
        title: String,
        enabled: Boolean = true,
        icon: ImageVector? = null,
        shortcut: String? = null,
        onClick: (MenuItem) -> Unit = {},
        content: MenuScope.() -> Unit = {}
    ) {
        MenuItem("", title, enabled, icon, shortcut, onClick, content)
    }

    fun MenuItem(
        titleRes: StringResource,
        enabled: Boolean = true,
        icon: ImageVector? = null,
        shortcut: String? = null,
        onClick: (MenuItem) -> Unit = {},
        content: MenuScope.() -> Unit = {}
    ) {
        MenuItem("", titleRes, enabled, icon, shortcut, onClick, content)
    }

    fun MenuItem(
        id: String,
        title: String,
        enabled: Boolean = true,
        icon: ImageVector? = null,
        shortcut: String? = null,
        onClick: (MenuItem) -> Unit = {},
        content: MenuScope.() -> Unit = {}
    ) {
        val scope = MenuScope().apply(content)

        items.add(
            MenuItem(id, title, null, scope.items, enabled, icon, shortcut, false, onClick)
        )
    }

    fun MenuItem(
        id: String,
        titleRes: StringResource,
        enabled: Boolean = true,
        icon: ImageVector? = null,
        shortcut: String? = null,
        onClick: (MenuItem) -> Unit = {},
        content: MenuScope.() -> Unit = {}
    ) {
        val scope = MenuScope().apply(content)

        items.add(
            MenuItem(id, "", titleRes, scope.items, enabled, icon, shortcut, false, onClick)
        )
    }

    fun MenuDivider() {
        items.add(
            MenuItem("", "", divider = true)
        )
    }
}

data class MenuItem(
    val id: String,
    val title: String,
    val titleRes: StringResource? = null,
    val items: List<MenuItem> = emptyList(),
    val enabled: Boolean = true,
    val icon: ImageVector? = null,
    val shortcut: String? = null,
    val divider: Boolean = false,
    val onClick: (MenuItem) -> Unit = {}
)