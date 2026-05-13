package com.example.recipe_owner.ui.component

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class BottomNavItem(val label: String, val icon: ImageVector)

private val bottomNavItems = listOf(
    BottomNavItem("首页", Icons.Default.Home),
    BottomNavItem("统计", Icons.Default.DateRange),
    BottomNavItem("日历", Icons.Default.DateRange),
    BottomNavItem("我的", Icons.Default.Person)
)

private val Green50 = Color(0xFFE8F5E9)
private val Green500 = Color(0xFF4CAF50)
private val TextSecondary = Color(0xFF757575)

@Composable
fun BottomNavBar(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    NavigationBar(
        containerColor = Color.White.copy(alpha = 0.95f),
        tonalElevation = 8.dp
    ) {
        bottomNavItems.forEachIndexed { index, item ->
            NavigationBarItem(
                selected = selectedTab == index,
                onClick = { onTabSelected(index) },
                icon = {
                    Icon(item.icon, contentDescription = item.label, modifier = Modifier.size(22.dp))
                },
                label = { Text(item.label, fontSize = 11.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Green500,
                    selectedTextColor = Green500,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary,
                    indicatorColor = Green50
                )
            )
        }
    }
}
