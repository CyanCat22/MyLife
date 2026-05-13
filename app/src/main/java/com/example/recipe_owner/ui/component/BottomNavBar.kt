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
import com.example.recipe_owner.ui.theme.Purple50
import com.example.recipe_owner.ui.theme.Purple95
import com.example.recipe_owner.ui.theme.TextSecondary

private data class BottomNavItem(val label: String, val icon: ImageVector)

private val bottomNavItems = listOf(
    BottomNavItem("首页", Icons.Default.Home),
    BottomNavItem("统计", Icons.Default.DateRange),
    BottomNavItem("日历", Icons.Default.DateRange),
    BottomNavItem("我的", Icons.Default.Person)
)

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
                    selectedIconColor = Purple50,
                    selectedTextColor = Purple50,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary,
                    indicatorColor = Purple95
                )
            )
        }
    }
}
