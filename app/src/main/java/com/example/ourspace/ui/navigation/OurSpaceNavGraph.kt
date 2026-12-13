package com.example.ourspace.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ourspace.data.model.UserRole
import com.example.ourspace.data.model.UserSession
import com.example.ourspace.ui.components.UpdateAvailableDialog
import com.example.ourspace.ui.MainUiState
import com.example.ourspace.ui.MainViewModel
import com.example.ourspace.ui.screens.home.DailySongsScreen
import com.example.ourspace.ui.screens.home.HistoryScreen
import com.example.ourspace.ui.screens.home.SendNoteScreen
import com.example.ourspace.ui.screens.home.TodayNoteScreen
import com.example.ourspace.ui.screens.login.LoginScreen
import com.example.ourspace.ui.theme.BlancoHumo
import com.example.ourspace.ui.theme.BordeAmatista
import com.example.ourspace.ui.theme.DoradoChampan
import com.example.ourspace.ui.theme.DoradoChampanOscuro
import com.example.ourspace.ui.theme.GrisLavanda
import com.example.ourspace.ui.theme.LavandaPastel
import com.example.ourspace.ui.theme.MoradoAmatista
import com.example.ourspace.ui.theme.NegroObsidiana
import com.example.ourspace.ui.theme.PurpuraCarbon
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Spacer
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import com.example.ourspace.ui.theme.PurpuraCarbonElevado
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible

@Composable
fun OurSpaceApp(
    mainViewModel: MainViewModel = viewModel()
) {
    val uiState by mainViewModel.uiState.collectAsState()

    when {
        uiState.isCheckingSession -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(NegroObsidiana),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = DoradoChampan)
            }
        }

        uiState.session == null || uiState.session?.role == UserRole.UNAUTHORIZED -> {
            LoginScreen(
                onLoginSuccess = {
                    // MainViewModel detecta automáticamente la nueva sesión desde observeAuthState()
                }
            )
        }

        else -> {
            RoleDashboardScaffold(
                session = uiState.session!!,
                uiState = uiState,
                onMarkTodayNoteAsRead = mainViewModel::markTodayNoteAsRead,
                onSignOut = mainViewModel::signOut
            )

            uiState.availableUpdate?.let { updateInfo ->
                UpdateAvailableDialog(
                    versionInfo = updateInfo,
                    onDismiss = mainViewModel::dismissUpdateDialog
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun RoleDashboardScaffold(
    session: UserSession,
    uiState: MainUiState,
    onMarkTodayNoteAsRead: () -> Unit,
    onSignOut: () -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isKeyboardOpen = WindowInsets.isImeVisible

    val hasUnreadTodayNote = uiState.todayNote != null && !uiState.todayNote.read
    val hasTodayTracks = !uiState.todayNote?.tracks.isNullOrEmpty()

    val navItems = getBottomNavItemsForRole(
        role = session.role,
        hasUnreadTodayNote = hasUnreadTodayNote,
        hasTodayTracks = hasTodayTracks
    )

    Scaffold(
        containerColor = NegroObsidiana,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Our Space",
                                style = MaterialTheme.typography.titleLarge,
                                color = BlancoHumo
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = DoradoChampanOscuro
                            ) {
                                Text(
                                    text = if (session.role == UserRole.SAHO) "Lady Vivian" else "Conde De Gabriel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DoradoChampan,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = onSignOut) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = "Cerrar sesión",
                                tint = GrisLavanda
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = NegroObsidiana
                    )
                )
                HorizontalDivider(color = BordeAmatista.copy(alpha = 0.5f), thickness = 1.dp)
            }
        },
        bottomBar = {
            AnimatedVisibility(
                visible = !isKeyboardOpen,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                val activeRoute = navItems.firstOrNull { item ->
                    currentDestination?.hierarchy?.any { it.route == item.route } == true
                }?.route

                FloatingOurSpaceNavBar(
                    items = navItems,
                    selectedRoute = activeRoute,
                    onItemClick = { item ->
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = OurSpaceRoute.TodayNote.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
        ) {
            composable(OurSpaceRoute.TodayNote.route) {
                TodayNoteScreen(
                    role = session.role,
                    todayNote = uiState.todayNote,
                    onMarkAsRead = onMarkTodayNoteAsRead
                )
            }

            composable(OurSpaceRoute.History.route) {
                HistoryScreen(
                    role = session.role,
                    notes = uiState.allNotes
                )
            }

            composable(OurSpaceRoute.DailySongs.route) {
                DailySongsScreen(
                    tracks = uiState.todayNote?.tracks.orEmpty()
                )
            }

            composable(OurSpaceRoute.SendNote.route) {
                SendNoteScreen(
                    existingTodayNote = uiState.todayNote,
                    onNoteSent = {
                        navController.navigate(OurSpaceRoute.TodayNote.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun FloatingOurSpaceNavBar(
    items: List<BottomNavItem>,
    selectedRoute: String?,
    onItemClick: (BottomNavItem) -> Unit
) {
    if (items.isEmpty()) return

    val selectedIndex = items.indexOfFirst { it.route == selectedRoute }.coerceAtLeast(0)
    val animatedIndex by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(
            dampingRatio = 0.82f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "floatingNavIndicatorIndex"
    )
    val clampedIndex = animatedIndex.coerceIn(0f, (items.size - 1).toFloat())

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = CircleShape,
                    ambientColor = MoradoAmatista.copy(alpha = 0.35f),
                    spotColor = NegroObsidiana
                ),
            shape = CircleShape,
            color = PurpuraCarbon.copy(alpha = 0.96f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                BordeAmatista,
                                MoradoAmatista.copy(alpha = 0.55f),
                                BordeAmatista
                            )
                        ),
                        shape = CircleShape
                    )
                    .padding(6.dp)
            ) {
                // Píldora animada que se desliza hacia el apartado activo
                Row(modifier = Modifier.fillMaxSize()) {
                    val leftWeight = clampedIndex
                    val rightWeight = (items.size - 1) - clampedIndex

                    if (leftWeight > 0.001f) {
                        Spacer(modifier = Modifier.weight(leftWeight))
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        MoradoAmatista.copy(alpha = 0.32f),
                                        PurpuraCarbonElevado
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = DoradoChampan.copy(alpha = 0.38f),
                                shape = CircleShape
                            )
                    )

                    if (rightWeight > 0.001f) {
                        Spacer(modifier = Modifier.weight(rightWeight))
                    }
                }

                // Fila con los 3 apartados
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEachIndexed { index, item ->
                        val isSelected = index == selectedIndex
                        val contentColor by animateColorAsState(
                            targetValue = if (isSelected) LavandaPastel else GrisLavanda,
                            label = "floatingNavContentColor"
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { onItemClick(item) }
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            BadgedBox(
                                badge = {
                                    if (item.showBadge && !isSelected) {
                                        Badge(containerColor = DoradoChampan)
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label,
                                    tint = contentColor,
                                    modifier = Modifier.size(21.dp)
                                )
                            }

                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = contentColor,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}