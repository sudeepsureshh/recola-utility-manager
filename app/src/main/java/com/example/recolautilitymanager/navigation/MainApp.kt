package com.example.recolautilitymanager.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.recolautilitymanager.location.LocationViewModel
import com.example.recolautilitymanager.ui.components.FloatingBottomBar

@Composable
fun MainApp(
    isDarkTheme: Boolean,
    locationViewModel: LocationViewModel,
    onThemeToggle: (Boolean) -> Unit
) {
    val navController = rememberNavController()
    val listState = rememberLazyListState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isScrolling by remember {
        derivedStateOf { listState.isScrollInProgress }
    }
    val isMainTabRoute = currentRoute in listOf(
        Screen.Home.route,
        Screen.Tenants.route,
        Screen.Bills.route,
        Screen.Settings.route
    )
    val chromeVisible = !isScrolling && isMainTabRoute
    val visible = !isScrolling
    val fabOffsetY by animateDpAsState(
        targetValue = if (chromeVisible) 90.dp else 32.dp,
        label = "fabOffsetY"
    )
    val fabAlpha by animateFloatAsState(
        targetValue = if (chromeVisible) 1f else 0f,
        label = "fabAlpha"
    )
    Box(modifier = androidx.compose.ui.Modifier.fillMaxSize()) {
        NavGraph(navController = navController, listState = listState, isDarkTheme = isDarkTheme, onThemeToggle = onThemeToggle,locationViewModel = locationViewModel)
        AnimatedVisibility(
            visible = chromeVisible,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it })
        ) {
            FloatingBottomBar(navController = navController,isDarkTheme = isDarkTheme)
        }
        if (currentRoute == Screen.Home.route) {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.BottomEnd
            ) {
                AnimatedVisibility(
                    visible = chromeVisible,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    FloatingActionButton(
                        onClick = { navController.navigate("addProperty") },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .padding(end = 32.dp, bottom = fabOffsetY)
                            .alpha(fabAlpha)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Property")
                    }
                }
            }

        }
    }
}

@Composable
fun rememberScrollDirection(state: LazyListState): Boolean {
    var previousIndex by remember { mutableStateOf(0) }
    var previousScrollOffset by remember { mutableStateOf(0) }
    var scrollingUp by remember { mutableStateOf(true) }

    LaunchedEffect(state.firstVisibleItemIndex, state.firstVisibleItemScrollOffset) {
        val currentIndex = state.firstVisibleItemIndex
        val currentOffset = state.firstVisibleItemScrollOffset
        scrollingUp = when {
            currentIndex < previousIndex -> true
            currentIndex > previousIndex -> false
            currentOffset < previousScrollOffset -> true
            currentOffset > previousScrollOffset -> false
            else -> scrollingUp
        }
        previousIndex = currentIndex
        previousScrollOffset = currentOffset
    }

    return scrollingUp
}
