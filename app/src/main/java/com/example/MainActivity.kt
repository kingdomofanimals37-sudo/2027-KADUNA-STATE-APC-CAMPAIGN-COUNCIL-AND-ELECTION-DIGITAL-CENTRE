package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.ConnectivityObserver
import com.example.core.configureAppCheck
import com.example.core.signOutFromCommandCentre
import com.example.data.ExecutiveAiRepository
import com.example.data.KsdcpcRepository
import com.example.ui.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DirectorySearchScreen
import com.example.ui.screens.OperationsHubScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SituationRoomScreen
import com.example.ui.theme.BrandEnvironment
import com.example.ui.theme.KsdcpcTheme
import com.example.viewmodel.KsdcpcViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

const val ROUTE_DASHBOARD = "dashboard"
const val ROUTE_REPORTS = "reports"
const val ROUTE_DIRECTORY = "directory"
const val ROUTE_SITUATION = "situation"
const val ROUTE_OPERATIONS = "operations"

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val TopLevelDestinations = listOf(
    NavDestinationItem(ROUTE_DASHBOARD, "Command", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    NavDestinationItem(ROUTE_REPORTS, "Reports", Icons.Filled.Assessment, Icons.Outlined.Assessment),
    NavDestinationItem(ROUTE_DIRECTORY, "Directory", Icons.Filled.Groups, Icons.Outlined.Groups),
    NavDestinationItem(ROUTE_SITUATION, "Situation", Icons.Filled.Radar, Icons.Outlined.Radar),
    NavDestinationItem(ROUTE_OPERATIONS, "Operations", Icons.Filled.AccountBalance, Icons.Outlined.AccountBalance)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            AppRootContent()
        }
    }
}

@Composable
private fun AppRootContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        KsdcpcTheme(environment = BrandEnvironment.GOVERNMENT) {
            Surface(modifier = Modifier.fillMaxSize()) {
                AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
            }
        }
    } else {
        val uid = user.uid
        // Key composition & ViewModel by authenticated UID to isolate state & tear down listeners cleanly
        key(uid) {
            KsdcpcCommandShell(
                currentUserId = uid,
                userDisplayName = user.displayName ?: "Executive Officer",
                userEmail = user.email ?: ""
            )
        }
    }
}

@Composable
private fun KsdcpcCommandShell(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: KsdcpcViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                val db = KsdcpcRepository.createOfflineEnabledFirestore(app)
                KsdcpcViewModel(
                    repository = KsdcpcRepository(db),
                    aiRepository = ExecutiveAiRepository(),
                    connectivityObserver = ConnectivityObserver(app),
                    currentUserId = currentUserId,
                    userDisplayName = userDisplayName,
                    userEmail = userEmail
                )
            }
        }
    )

    val uiState by viewModel.commandState.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val aiBriefState by viewModel.aiBriefState.collectAsStateWithLifecycle()
    val customGovSeal by viewModel.customGovSealUri.collectAsStateWithLifecycle()
    val customCampaignLogo by viewModel.customCampaignLogoUri.collectAsStateWithLifecycle()
    val customLeaderOne by viewModel.customLeaderPortraitOneUri.collectAsStateWithLifecycle()
    val customLeaderTwo by viewModel.customLeaderPortraitTwoUri.collectAsStateWithLifecycle()

    val environment = when (val s = uiState) {
        is UiState.Success -> BrandEnvironment.fromWire(s.data.profile?.activeEnvironment)
        else -> BrandEnvironment.GOVERNMENT
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_DASHBOARD

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    KsdcpcTheme(environment = environment) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar {
                            TopLevelDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label) },
                                    modifier = Modifier.testTag("nav_${dest.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        NavigationRail(modifier = Modifier.fillMaxHeight()) {
                            TopLevelDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label) },
                                    modifier = Modifier.testTag("nav_rail_${dest.route}")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        when (val state = uiState) {
                            is UiState.Loading -> {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator()
                                }
                            }
                            is UiState.Error -> {
                                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = state.message,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            }
                            is UiState.Success -> {
                                val data = state.data
                                NavHost(
                                    navController = navController,
                                    startDestination = ROUTE_DASHBOARD,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    composable(ROUTE_DASHBOARD) {
                                        DashboardScreen(
                                            data = data,
                                            environment = environment,
                                            isOnline = isOnline,
                                            aiBriefState = aiBriefState,
                                            onSwitchEnvironment = {
                                                val next = if (environment == BrandEnvironment.GOVERNMENT) {
                                                    BrandEnvironment.CAMPAIGN
                                                } else {
                                                    BrandEnvironment.GOVERNMENT
                                                }
                                                viewModel.switchEnvironment(next)
                                            },
                                            onGenerateAiBrief = { viewModel.generateExecutiveIntelligenceBrief(it) },
                                            onResetAiBrief = { viewModel.resetAiBrief() },
                                            onNavigateToTab = { navigateTopLevel(it) }
                                        )
                                    }
                                    composable(ROUTE_REPORTS) {
                                        ReportsScreen(
                                            data = data,
                                            environment = environment,
                                            onSubmitReport = viewModel::submitReport,
                                            onTransitionStatus = viewModel::transitionReportStatus,
                                            onNotify = viewModel::showMessage
                                        )
                                    }
                                    composable(ROUTE_DIRECTORY) {
                                        DirectorySearchScreen(
                                            data = data,
                                            onAddPersonnel = viewModel::addPersonnel
                                        )
                                    }
                                    composable(ROUTE_SITUATION) {
                                        SituationRoomScreen(
                                            data = data,
                                            onLogIncident = viewModel::logIncident,
                                            onResolveIncident = viewModel::resolveIncident,
                                            onImportPollingUnits = viewModel::importPollingUnits,
                                            onNotify = viewModel::showMessage
                                        )
                                    }
                                    composable(ROUTE_OPERATIONS) {
                                        OperationsHubScreen(
                                            data = data,
                                            environment = environment,
                                            customGovSealUri = customGovSeal,
                                            customCampaignLogoUri = customCampaignLogo,
                                            customLeaderOneUri = customLeaderOne,
                                            customLeaderTwoUri = customLeaderTwo,
                                            onSetCustomGovSeal = viewModel::setCustomGovSealUri,
                                            onSetCustomCampaignLogo = viewModel::setCustomCampaignLogoUri,
                                            onSetCustomLeaderOne = viewModel::setCustomLeaderPortraitOneUri,
                                            onSetCustomLeaderTwo = viewModel::setCustomLeaderPortraitTwoUri,
                                            onAddFinance = viewModel::addFinanceRecord,
                                            onUpdateFinanceStatus = viewModel::updateFinanceStatus,
                                            onAddLogistics = viewModel::addLogisticsAsset,
                                            onCycleLogisticsStatus = viewModel::cycleLogisticsStatus,
                                            onCreateDocument = viewModel::createOfficialDocument,
                                            onSwitchEnvironment = viewModel::switchEnvironment,
                                            onUpdateRole = viewModel::updateRole,
                                            onToggleMfa = viewModel::toggleMfa,
                                            onSignOut = {
                                                signOutFromCommandCentre(credentialManager, scope)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
