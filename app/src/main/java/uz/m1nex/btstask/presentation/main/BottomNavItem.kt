package uz.m1nex.btstask.presentation.main

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.ui.graphics.vector.ImageVector
import uz.m1nex.btstask.core.navigation.*

data class BottomNavItem(
    val title: String,
    val icon: ImageVector,
    val route: Any
)

val bottomNavItems = listOf(
    BottomNavItem(title = "Home", icon = Icons.Default.Home, route = OrderListTab),
    BottomNavItem(title = "New Order", icon = Icons.Default.AddCircle, route = NewOrderTab),
    BottomNavItem(title = "Chat", icon = Icons.Default.Send, route = ChatTab),
    BottomNavItem(title = "Profile", icon = Icons.Default.Person, route = ProfileTab)
)