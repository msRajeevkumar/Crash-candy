package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.FruityRepository
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.signOutUser
import com.example.game.SoundManager
import com.example.ui.components.JuicyButton
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BoosterShopDialog
import com.example.ui.screens.DailyRewardsDialog
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LevelMapScreen
import com.example.ui.screens.LivesDialog
import com.example.ui.screens.SettingsDialog
import com.example.ui.theme.BerryPink
import com.example.ui.theme.CandyWhite
import com.example.ui.theme.FruityCrashTheme
import com.example.ui.theme.SunlitGold
import com.example.viewmodel.AppScreen
import com.example.viewmodel.FruityViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    private lateinit var soundManager: SoundManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        soundManager = SoundManager(this)
        setContent {
            FruityCrashTheme {
                FruityCrashApp(soundManager = soundManager)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::soundManager.isInitialized) soundManager.onForegroundChanged(true)
    }

    override fun onPause() {
        super.onPause()
        if (::soundManager.isInitialized) soundManager.onForegroundChanged(false)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::soundManager.isInitialized) soundManager.release()
    }
}

@Composable
fun FruityCrashApp(soundManager: SoundManager) {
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
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedGameHost(
                currentUserId = user.uid,
                displayName = user.displayName,
                soundManager = soundManager,
            )
        }
    }
}

@Composable
private fun AuthenticatedGameHost(
    currentUserId: String,
    displayName: String?,
    soundManager: SoundManager,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val viewModel: FruityViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                FruityViewModel(
                    repository = FruityRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = displayName,
                    soundManager = soundManager,
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val levelsState by viewModel.levelsState.collectAsStateWithLifecycle()
    val screen by viewModel.screen.collectAsStateWithLifecycle()
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()
    val nextLifeInMs by viewModel.nextLifeInMs.collectAsStateWithLifecycle()
    val showDaily by viewModel.showDailyDialog.collectAsStateWithLifecycle()
    val showShop by viewModel.showShopDialog.collectAsStateWithLifecycle()
    val showSettings by viewModel.showSettingsDialog.collectAsStateWithLifecycle()
    val showLives by viewModel.showLivesDialog.collectAsStateWithLifecycle()
    val previewLevel by viewModel.selectedMapLevel.collectAsStateWithLifecycle()

    var showPauseDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (val ps = profileState) {
            is UiState.Loading -> {
                LoadingOrchardScreen()
            }
            is UiState.Error -> {
                ErrorOrchardScreen(
                    message = ps.message,
                    onSignOut = {
                        signOutUser(credentialManager, scope)
                    }
                )
            }
            is UiState.Success -> {
                val profile = ps.data ?: UserProfile(
                    userId = currentUserId,
                    displayName = displayName?.takeIf { it.isNotBlank() } ?: "Berry Player"
                )
                val levelsList = (levelsState as? UiState.Success)?.data.orEmpty()

                when (val s = screen) {
                    is AppScreen.Home -> {
                        HomeScreen(
                            profile = profile,
                            nextLifeInMs = nextLifeInMs,
                            onPlayClick = { viewModel.startPlayCurrentUnlocked() },
                            onMapClick = { viewModel.navigateToLevelMap() },
                            onDailyClick = { viewModel.setDailyDialogVisible(true) },
                            onShopClick = { viewModel.setShopDialogVisible(true) },
                            onSettingsClick = { viewModel.setSettingsDialogVisible(true) },
                            onLivesClick = { viewModel.setLivesDialogVisible(true) },
                        )
                    }
                    is AppScreen.LevelMap -> {
                        LevelMapScreen(
                            profile = profile,
                            levelsProgress = levelsList,
                            nextLifeInMs = nextLifeInMs,
                            previewLevel = previewLevel,
                            onBack = { viewModel.navigateToHome() },
                            onSelectLevel = { viewModel.previewLevel(it) },
                            onDismissPreview = { viewModel.previewLevel(null) },
                            onStartLevel = { viewModel.startLevel(it) },
                            onShopClick = { viewModel.setShopDialogVisible(true) },
                            onLivesClick = { viewModel.setLivesDialogVisible(true) },
                        )
                    }
                    is AppScreen.Game -> {
                        val gs = gameState
                        if (gs != null) {
                            GameScreen(
                                gameState = gs,
                                profile = profile,
                                onCellTapped = { viewModel.onCellTapped(it) },
                                onSwipeSwap = { a, b -> viewModel.onSwipeSwap(a, b) },
                                onBoosterSelected = { viewModel.selectBooster(it) },
                                onHintClick = { viewModel.showHintNow() },
                                onPauseClick = { showPauseDialog = true },
                                onNextLevel = { viewModel.startLevel((gs.level.number + 1).coerceAtMost(15)) },
                                onReplayLevel = { viewModel.startLevel(gs.level.number) },
                                onBackToMap = {
                                    showPauseDialog = false
                                    viewModel.navigateToLevelMap()
                                },
                                onUseExtraMovesRescue = {
                                    viewModel.selectBooster(com.example.data.BoosterType.EXTRA_MOVES)
                                },
                                showPauseDialog = showPauseDialog,
                                onDismissPause = { showPauseDialog = false },
                                onSettingsClick = { viewModel.setSettingsDialogVisible(true) },
                            )
                        } else {
                            LoadingOrchardScreen()
                        }
                    }
                }

                if (showDaily) {
                    DailyRewardsDialog(
                        profile = profile,
                        onClaim = { viewModel.claimDailyReward() },
                        onDismiss = { viewModel.setDailyDialogVisible(false) }
                    )
                }
                if (showShop) {
                    BoosterShopDialog(
                        profile = profile,
                        onBuy = { viewModel.buyBooster(it) },
                        onDismiss = { viewModel.setShopDialogVisible(false) }
                    )
                }
                if (showLives) {
                    LivesDialog(
                        profile = profile,
                        nextLifeInMs = nextLifeInMs,
                        onRefillWithCoins = { viewModel.refillLivesWithCoins() },
                        onDismiss = { viewModel.setLivesDialogVisible(false) }
                    )
                }
                if (showSettings) {
                    SettingsDialog(
                        profile = profile,
                        onToggleSfx = { viewModel.updateAudio(it, profile.musicEnabled, profile.hapticsEnabled) },
                        onToggleMusic = { viewModel.updateAudio(profile.sfxEnabled, it, profile.hapticsEnabled) },
                        onToggleHaptics = { viewModel.updateAudio(profile.sfxEnabled, profile.musicEnabled, it) },
                        onSignOut = {
                            viewModel.setSettingsDialogVisible(false)
                            showPauseDialog = false
                            signOutUser(credentialManager, scope)
                        },
                        onDismiss = { viewModel.setSettingsDialogVisible(false) }
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp, start = 16.dp, end = 16.dp)
        )
    }
}

@Composable
private fun LoadingOrchardScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BerryPink, Color(0xFF471691)))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = SunlitGold, strokeWidth = 5.dp)
            Spacer(Modifier.height(14.dp))
            Text("Preparing orchard...", color = CandyWhite, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun ErrorOrchardScreen(message: String, onSignOut: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF471691), Color(0xFF1A0D2E))))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Oops! Could not load your orchard.",
                color = SunlitGold,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = message,
                color = CandyWhite,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(20.dp))
            JuicyButton(text = "Sign Out", onClick = onSignOut)
        }
    }
}
