package com.example.autocallblocker

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Rule
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.autocallblocker.presentation.history.HistoryScreen
import com.example.autocallblocker.presentation.history.HistoryViewModel
import com.example.autocallblocker.presentation.home.HomeScreen
import com.example.autocallblocker.presentation.home.HomeViewModel
import com.example.autocallblocker.presentation.rules.RulesScreen
import com.example.autocallblocker.presentation.rules.RulesViewModel
import com.example.autocallblocker.presentation.theme.AutoCallBlockerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AutoCallBlockerTheme {
                AutoCallBlockerAppRoot()
            }
        }
    }
}

private sealed class Dest(val route: String) {
    data object Home : Dest("home")
    data object Rules : Dest("rules")
    data object History : Dest("history")
}

@Composable
fun AutoCallBlockerAppRoot() {
    val context = LocalContext.current
    val app = context.applicationContext as AutoCallBlockerApp
    val container = app.container
    val navController = rememberNavController()

    val homeViewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.factory(
            ensureDefaultPrefixesUseCase = container.ensureDefaultPrefixesUseCase,
            observeBlockingRulesUseCase = container.observeBlockingRulesUseCase,
            observeBlockedCallCountUseCase = container.observeBlockedCallCountUseCase,
            observeAllowSavedContactsUseCase = container.observeAllowSavedContactsUseCase,
            setAllowSavedContactsUseCase = container.setAllowSavedContactsUseCase,
            roleManager = container.callScreeningRoleManager
        )
    )
    val rulesViewModel: RulesViewModel = viewModel(
        factory = RulesViewModel.factory(
            observeBlockingRulesUseCase = container.observeBlockingRulesUseCase,
            addBlockingPrefixUseCase = container.addBlockingPrefixUseCase,
            removeBlockingPrefixUseCase = container.removeBlockingPrefixUseCase
        )
    )
    val historyViewModel: HistoryViewModel = viewModel(
        factory = HistoryViewModel.factory(
            observeBlockedCallsUseCase = container.observeBlockedCallsUseCase,
            clearBlockedHistoryUseCase = container.clearBlockedHistoryUseCase
        )
    )

    val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val rulesState by rulesViewModel.uiState.collectAsStateWithLifecycle()
    val historyState by historyViewModel.uiState.collectAsStateWithLifecycle()

    var hasContactsPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        hasContactsPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
        homeViewModel.refreshStatus(hasContactsPermission)
    }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasContactsPermission = granted
        homeViewModel.refreshStatus(hasContactsPermission)
    }

    fun refresh() {
        hasContactsPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED
        homeViewModel.refreshStatus(hasContactsPermission)
    }

    // Refresh on resume (covers returning from system role screen/settings).
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) { refresh() }

    fun requestRole() {
        val intent = homeViewModel.roleRequestIntent()
        if (intent != null) {
            roleLauncher.launch(intent)
        } else {
            // Role unavailable or cannot be requested; refresh status.
            refresh()
        }
    }

    fun requestContacts() {
        contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
    }

    val items = listOf(Dest.Home, Dest.Rules, Dest.History)

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                items.forEach { dest ->
                    val (label, icon) = when (dest) {
                        Dest.Home -> stringResource(R.string.nav_home) to Icons.Default.Home
                        Dest.Rules -> stringResource(R.string.nav_rules) to Icons.AutoMirrored.Filled.Rule
                        Dest.History -> stringResource(R.string.nav_history) to Icons.Default.History
                    }
                    NavigationBarItem(
                        selected = currentRoute == dest.route,
                        onClick = {
                            if (currentRoute == dest.route) return@NavigationBarItem
                            val navigatingToStart = dest.route == Dest.Home.route
                            navController.navigate(dest.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = !navigatingToStart
                                    inclusive = false
                                }
                                launchSingleTop = true
                                restoreState = !navigatingToStart
                            }
                        },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Dest.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Dest.Home.route) {
                HomeScreen(
                    state = homeState,
                    onManageScreening = { requestRole() },
                    onGrantContacts = { requestContacts() },
                    onManagePrefixes = {
                        navController.navigate(Dest.Rules.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onViewHistory = {
                        navController.navigate(Dest.History.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onAllowSavedContactsChanged = { enabled ->
                        homeViewModel.setAllowSavedContacts(enabled)
                        // Android Telecom does not pass calls from saved contacts to the
                        // CallScreeningService unless READ_CONTACTS is granted.
                        if (!enabled && !homeState.hasContactsPermission) {
                            requestContacts()
                        }
                    }
                )
            }
            composable(Dest.Rules.route) {
                RulesScreen(
                    state = rulesState,
                    onInputChanged = rulesViewModel::onInputChanged,
                    onAddPrefix = rulesViewModel::addPrefix,
                    onRemovePrefix = rulesViewModel::removePrefix
                )
            }
            composable(Dest.History.route) {
                HistoryScreen(
                    state = historyState,
                    onClearHistory = historyViewModel::clearHistory
                )
            }
        }
    }
}
