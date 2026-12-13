package com.example.ourspace.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Drafts
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.rounded.Drafts
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ourspace.data.model.UserRole

sealed class OurSpaceRoute(val route: String) {
    data object TodayNote : OurSpaceRoute("today_note")
    data object History : OurSpaceRoute("history")
    data object DailySongs : OurSpaceRoute("daily_songs")
    data object SendNote : OurSpaceRoute("send_note")
}

data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val showBadge: Boolean = false
)

fun getBottomNavItemsForRole(
    role: UserRole,
    hasUnreadTodayNote: Boolean,
    hasTodayTracks: Boolean
): List<BottomNavItem> {
    return when (role) {
        UserRole.SAHO -> listOf(
            BottomNavItem(
                route = OurSpaceRoute.TodayNote.route,
                label = "Carta de hoy",
                selectedIcon = Icons.Rounded.Mail,
                unselectedIcon = Icons.Outlined.MailOutline,
                showBadge = hasUnreadTodayNote
            ),
            BottomNavItem(
                route = OurSpaceRoute.History.route,
                label = "Historial",
                selectedIcon = Icons.Rounded.History,
                unselectedIcon = Icons.Outlined.History
            ),
            BottomNavItem(
                route = OurSpaceRoute.DailySongs.route,
                label = "Canciones",
                selectedIcon = Icons.Rounded.MusicNote,
                unselectedIcon = Icons.Outlined.MusicNote,
                showBadge = hasTodayTracks
            )
        )

        UserRole.DAVID -> listOf(
            BottomNavItem(
                route = OurSpaceRoute.TodayNote.route,
                label = "Carta de hoy",
                selectedIcon = Icons.Rounded.Drafts,
                unselectedIcon = Icons.Outlined.Drafts
            ),
            BottomNavItem(
                route = OurSpaceRoute.History.route,
                label = "Historial",
                selectedIcon = Icons.Rounded.History,
                unselectedIcon = Icons.Outlined.History
            ),
            BottomNavItem(
                route = OurSpaceRoute.SendNote.route,
                label = "Enviar",
                selectedIcon = Icons.Rounded.EditNote,
                unselectedIcon = Icons.Outlined.EditNote
            )
        )

        UserRole.UNAUTHORIZED -> emptyList()
    }
}