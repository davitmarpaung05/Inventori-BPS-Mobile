package com.example.inventori_bps.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.inventori_bps.ui.theme.*

data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: @Composable () -> Unit,
    val unselectedIcon: @Composable () -> Unit,
)

@Composable
fun BottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    notifCount: Int = 0,
) {
    val items = listOf(
        BottomNavItem(
            route = "dashboard",
            label = "Dashboard",
            selectedIcon = { Icon(Icons.Filled.Dashboard, contentDescription = null, modifier = Modifier.size(24.dp)) },
            unselectedIcon = { Icon(Icons.Outlined.Dashboard, contentDescription = null, modifier = Modifier.size(24.dp)) },
        ),
        BottomNavItem(
            route = "riwayat_pemakaian",
            label = "Pemakaian",
            selectedIcon = { Icon(Icons.Filled.ShoppingCart, contentDescription = null, modifier = Modifier.size(24.dp)) },
            unselectedIcon = { Icon(Icons.Outlined.ShoppingCart, contentDescription = null, modifier = Modifier.size(24.dp)) },
        ),
        BottomNavItem(
            route = "riwayat_pengadaan",
            label = "Pengadaan",
            selectedIcon = { Icon(Icons.Filled.ShoppingBag, contentDescription = null, modifier = Modifier.size(24.dp)) },
            unselectedIcon = { Icon(Icons.Outlined.ShoppingBag, contentDescription = null, modifier = Modifier.size(24.dp)) },
        ),
        BottomNavItem(
            route = "notifikasi",
            label = "Notifikasi",
            selectedIcon = { BadgedBox(badge = {
                if (notifCount > 0) Badge(containerColor = StatusRed) {
                    Text("$notifCount", color = Color.White)
                }
            }) { Icon(Icons.Filled.Notifications, contentDescription = null, modifier = Modifier.size(24.dp)) } },
            unselectedIcon = { BadgedBox(badge = {
                if (notifCount > 0) Badge(containerColor = StatusRed) {
                    Text("$notifCount", color = Color.White)
                }
            }) { Icon(Icons.Outlined.Notifications, contentDescription = null, modifier = Modifier.size(24.dp)) } },
        ),
        BottomNavItem(
            route = "profil",
            label = "Profil",
            selectedIcon = { Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(24.dp)) },
            unselectedIcon = { Icon(Icons.Outlined.Person, contentDescription = null, modifier = Modifier.size(24.dp)) },
        ),
    )

    NavigationBar(
        containerColor = SurfaceColor,
        tonalElevation = 4.dp,
    ) {
        items.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(item.route) },
                icon = { if (selected) item.selectedIcon() else item.unselectedIcon() },
                label = {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = BpsBlue,
                    selectedTextColor = BpsBlue,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary,
                    indicatorColor = BpsBlueLight,
                ),
            )
        }
    }
}
