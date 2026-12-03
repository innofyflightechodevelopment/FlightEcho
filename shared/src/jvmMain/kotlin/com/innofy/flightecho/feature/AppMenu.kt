package com.innofy.flightecho.feature

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import flightecho.shared.generated.resources.Res
import flightecho.shared.generated.resources.menu_check_updates
import flightecho.shared.generated.resources.menu_help
import flightecho.shared.generated.resources.menu_news
import flightecho.shared.generated.resources.menu_release_notes
import flightecho.shared.generated.resources.menu_restore
import flightecho.shared.generated.resources.menu_settings
import flightecho.shared.generated.resources.menu_support

@Composable
fun AppMenu(onClick: (MenuItem) -> Unit, modifier: Modifier = Modifier) {
    MenuBar(modifier = modifier) {
        MenuItem("Support", Res.string.menu_support, onClick = onClick)
        MenuItem("News", Res.string.menu_news, onClick = onClick)
        MenuItem("Settings", Res.string.menu_settings, onClick = onClick)
        MenuItem(Res.string.menu_help) {
            MenuItem("ReleaseNotes", Res.string.menu_release_notes, onClick = onClick)
            MenuDivider()
            MenuItem("Restore", Res.string.menu_restore, onClick = onClick)
            MenuItem("CheckUpdates", Res.string.menu_check_updates, onClick = onClick)
        }
    }
}