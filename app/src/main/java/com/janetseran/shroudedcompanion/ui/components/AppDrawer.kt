package com.janetseran.shroudedcompanion.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.janetseran.shroudedcompanion.ui.viewmodel.AppScreen

data class DrawerMenuItem(
    val screen: AppScreen,
    val title: String,
    val icon: ImageVector
)

val drawerMenuItems = listOf(
    DrawerMenuItem(AppScreen.CHARACTERS, "Characters", Icons.Default.People),
    DrawerMenuItem(AppScreen.EXPORT, "Export", Icons.Default.FileUpload),
    DrawerMenuItem(AppScreen.GM_TOOLS, "GM Tools", Icons.Default.Build),
    DrawerMenuItem(AppScreen.SETTINGS, "Settings", Icons.Default.Settings)
)

@Composable
fun AppDrawer(
    currentScreen: AppScreen,
    onSelectScreen: (AppScreen) -> Unit,
    onCloseDrawer: () -> Unit
) {
    ModalDrawerSheet {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(24.dp)
        ) {
            Column {
                Text(
                    text = "Shrouded Companion",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "TTRPG Character Manager",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }
        }

        HorizontalDivider()
        Spacer(modifier = Modifier.height(12.dp))

        drawerMenuItems.forEach { item ->
            val selected = (currentScreen == item.screen ||
                    (currentScreen == AppScreen.CREATE_CHARACTER && item.screen == AppScreen.CHARACTERS) ||
                    (currentScreen == AppScreen.CHARACTER_DETAIL && item.screen == AppScreen.CHARACTERS))

            NavigationDrawerItem(
                label = { Text(item.title) },
                icon = { Icon(item.icon, contentDescription = item.title) },
                selected = selected,
                onClick = {
                    onSelectScreen(item.screen)
                    onCloseDrawer()
                },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
        }
    }
}
