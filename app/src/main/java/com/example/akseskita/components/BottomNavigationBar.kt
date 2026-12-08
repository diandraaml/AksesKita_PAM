package com.example.akseskita.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.akseskita.navigation.Screen
import com.example.akseskita.ui.theme.AkBorder
import com.example.akseskita.ui.theme.AkPrimary
import com.example.akseskita.ui.theme.AkPrimaryLight
import com.example.akseskita.ui.theme.AkSurface
import com.example.akseskita.ui.theme.AkTextSecondary
import com.example.akseskita.ui.theme.AksesKitaTheme

data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Home.route, "Beranda", Icons.Outlined.Home),
    BottomNavItem(Screen.PlaceList.route, "Jelajahi", Icons.Outlined.Explore),
    BottomNavItem(Screen.CommunityList.route, "Komunitas", Icons.Outlined.Groups),
    BottomNavItem(Screen.Profile.route, "Profil", Icons.Outlined.Person)
)

@Composable
fun BottomNavigationBar(
    currentRoute: String?,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.background(AkSurface)) {
        HorizontalDivider(thickness = 1.dp, color = AkBorder)
        NavigationBar(containerColor = AkSurface, tonalElevation = 0.dp) {
            bottomNavItems.forEach { item ->
                NavigationBarItem(
                    selected = currentRoute == item.route,
                    onClick = { onItemClick(item.route) },
                    icon = { Icon(item.icon, contentDescription = null) },
                    label = { Text(item.label) },
                    alwaysShowLabel = true,
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AkPrimary,
                        selectedTextColor = AkPrimary,
                        indicatorColor = AkPrimaryLight,
                        unselectedIconColor = AkTextSecondary,
                        unselectedTextColor = AkTextSecondary
                    )
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BottomNavigationBarPreview() {
    AksesKitaTheme {
        BottomNavigationBar(currentRoute = Screen.Home.route, onItemClick = {})
    }
}
