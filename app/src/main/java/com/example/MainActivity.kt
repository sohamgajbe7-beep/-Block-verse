package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ads.AdMobManager
import com.example.data.AppScreen
import com.example.data.LocalGameStore
import com.example.data.MascotOutfit
import com.example.data.SkinStyle
import com.example.data.VisualTheme
import com.example.ui.components.AchievementToastBanner
import com.example.ui.screens.AchievementsQuestsScreen
import com.example.ui.screens.AdventureMapScreen
import com.example.ui.screens.BrainTrainingScreen
import com.example.ui.screens.DailyEventsHubScreen
import com.example.ui.screens.GamePlayScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.PhotoPuzzleScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopCustomizationScreen
import com.example.ui.theme.BlockverseTheme
import com.example.ui.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    private lateinit var gameViewModel: GameViewModel
    private lateinit var adMobManager: AdMobManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        gameViewModel = ViewModelProvider(this)[GameViewModel::class.java]
        adMobManager = AdMobManager(applicationContext).also { it.initialize() }

        setContent {
            BlockverseApp(
                viewModel = gameViewModel,
                activity = this,
                adMobManager = adMobManager
            )
        }
    }

    override fun onPause() {
        super.onPause()
        gameViewModel.onAppPause()
    }

    override fun onResume() {
        super.onResume()
        gameViewModel.onAppResume()
    }
}

@Composable
fun BlockverseApp(
    viewModel: GameViewModel,
    activity: ComponentActivity,
    adMobManager: AdMobManager
) {
    val screen by viewModel.screen.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val quests by viewModel.quests.collectAsStateWithLifecycle()
    val achievements by viewModel.achievements.collectAsStateWithLifecycle()
    val savedSession by viewModel.savedSession.collectAsStateWithLifecycle()
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()
    val mascotMood by viewModel.mascotMood.collectAsStateWithLifecycle()
    val mascotMessage by viewModel.mascotMessage.collectAsStateWithLifecycle()
    val particles by viewModel.particles.collectAsStateWithLifecycle()
    val floatingTexts by viewModel.floatingTexts.collectAsStateWithLifecycle()
    val leaderboard by viewModel.leaderboard.collectAsStateWithLifecycle()
    val achievementToast by viewModel.achievementToast.collectAsStateWithLifecycle()
    val rewardedReady by adMobManager.isRewardedReady.collectAsStateWithLifecycle()

    val visualTheme = VisualTheme.entries.find { it.id == profile.selectedThemeId } ?: VisualTheme.ELECTRIC_NEON
    val skin = SkinStyle.entries.find { it.id == profile.selectedSkinId } ?: SkinStyle.GLOSSY_3D
    val outfit = MascotOutfit.entries.find { it.id == profile.selectedOutfitId } ?: MascotOutfit.CYBER_VISOR
    val today = androidx.compose.runtime.remember { LocalGameStore(viewModel.getApplication()).todayKey() }

    // Ensure hardware back button works gracefully inside every secondary screen
    if (screen != AppScreen.HOME) {
        BackHandler { viewModel.navigateBack() }
    }

    BlockverseTheme(
        darkTheme = settings.darkMode,
        visualTheme = visualTheme,
        colorBlindMode = settings.colorBlindMode,
        reducedMotion = settings.reducedMotion
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (screen) {
                AppScreen.HOME -> HomeScreen(
                    profile = profile,
                    settings = settings,
                    savedSession = savedSession,
                    mascotMood = mascotMood,
                    mascotMessage = mascotMessage,
                    outfit = outfit,
                    onPlayClassic = { viewModel.startClassic() },
                    onContinue = { viewModel.continueSavedGame() },
                    onOpenScreen = { viewModel.navigateTo(it) },
                    onStartTimeAttack = { viewModel.startTimeAttack() },
                    onStartZen = { viewModel.startZen() },
                    onStartDaily = { viewModel.startDailyChallenge() },
                    onToggleMute = { viewModel.toggleMute() },
                    onShareChallenge = {
                        viewModel.shareScoreText(
                            headline = "Best Classic Score",
                            score = profile.bestClassicScore,
                            combo = profile.highestCombo,
                            lines = profile.totalLinesCleared
                        )
                    }
                )

                AppScreen.PLAY -> GamePlayScreen(
                    state = gameState,
                    profile = profile,
                    settings = settings,
                    skin = skin,
                    outfit = outfit,
                    mascotMood = mascotMood,
                    mascotMessage = mascotMessage,
                    particles = particles,
                    floatingTexts = floatingTexts,
                    rewardedReady = rewardedReady,
                    onBack = {
                        val roundEnded = gameState.isGameOver || gameState.isLevelWon
                        if (roundEnded) {
                            adMobManager.showInterstitialIfEligible(
                                activity = activity,
                                onAdOpened = { viewModel.onAppPause() },
                                onComplete = {
                                    viewModel.onAppResume()
                                    viewModel.goHome()
                                }
                            )
                        } else {
                            viewModel.goHome()
                        }
                    },
                    onPickup = { viewModel.pickupSfx() },
                    onPlace = { idx, r, c -> viewModel.tryPlacePiece(idx, r, c) },
                    onPowerUp = { viewModel.activatePowerUp(it) },
                    onTargetCell = { viewModel.applyTargetedPowerUp(it) },
                    onHint = { viewModel.requestHint() },
                    onTogglePause = { viewModel.togglePause() },
                    onToggleMute = { viewModel.toggleMute() },
                    onRestart = {
                        adMobManager.showInterstitialIfEligible(
                            activity = activity,
                            onAdOpened = { viewModel.onAppPause() },
                            onComplete = {
                                viewModel.onAppResume()
                                viewModel.restartCurrentMode()
                            }
                        )
                    },
                    onNextAdventureLevel = {
                        val next = ((gameState.levelDef?.levelNumber ?: 1) + 1).coerceAtMost(1200)
                        adMobManager.showInterstitialIfEligible(
                            activity = activity,
                            onAdOpened = { viewModel.onAppPause() },
                            onComplete = {
                                viewModel.onAppResume()
                                viewModel.startAdventureLevel(next)
                            }
                        )
                    },
                    onShareScore = { headline, sc, cb, ln -> viewModel.shareScoreText(headline, sc, cb, ln) },
                    onWatchAdForRescue = {
                        adMobManager.showRewarded(
                            activity = activity,
                            onAdOpened = { viewModel.onAppPause() },
                            onRewardEarned = { viewModel.grantFreeRescue() },
                            onClosed = { viewModel.onAppResume() },
                            onUnavailable = { viewModel.notifyAdUnavailable() }
                        )
                    },
                    onWatchAdForCoins = {
                        adMobManager.showRewarded(
                            activity = activity,
                            onAdOpened = { viewModel.onAppPause() },
                            onRewardEarned = { viewModel.grantRewardedCoins(100) },
                            onClosed = { viewModel.onAppResume() },
                            onUnavailable = { viewModel.notifyAdUnavailable() }
                        )
                    }
                )

                AppScreen.ADVENTURE_MAP -> AdventureMapScreen(
                    profile = profile,
                    onBack = { viewModel.navigateBack() },
                    onStartLevel = { viewModel.startAdventureLevel(it) }
                )

                AppScreen.DAILY_HUB -> DailyEventsHubScreen(
                    profile = profile,
                    onBack = { viewModel.navigateBack() },
                    onStartDaily = { viewModel.startDailyChallenge() },
                    onStartTimeAttack = { viewModel.startTimeAttack() },
                    onShareChallenge = {
                        viewModel.shareScoreText(
                            headline = "Challenge Me!",
                            score = profile.bestClassicScore,
                            combo = profile.highestCombo,
                            lines = profile.totalLinesCleared
                        )
                    }
                )

                AppScreen.BRAIN_TRAINING -> BrainTrainingScreen(
                    profile = profile,
                    onBack = { viewModel.navigateBack() },
                    onStartChallenge = { viewModel.startBrainChallenge(it) }
                )

                AppScreen.PHOTO_PUZZLE -> PhotoPuzzleScreen(
                    profile = profile,
                    onBack = { viewModel.navigateBack() },
                    onSolved = { gs, sec -> viewModel.onPhotoPuzzleSolved(gs, sec) },
                    onClickSfx = { viewModel.clickSfx() }
                )

                AppScreen.SHOP -> ShopCustomizationScreen(
                    profile = profile,
                    rewardedReady = rewardedReady,
                    onBack = { viewModel.navigateBack() },
                    onTheme = { viewModel.buyOrEquipTheme(it) },
                    onSkin = { viewModel.buyOrEquipSkin(it) },
                    onOutfit = { viewModel.buyOrEquipOutfit(it) },
                    onAvatar = { viewModel.buyOrEquipAvatar(it) },
                    onBuyPowerUp = { viewModel.buyPowerUp(it) },
                    onWatchAdForCoins = {
                        adMobManager.showRewarded(
                            activity = activity,
                            onAdOpened = { viewModel.onAppPause() },
                            onRewardEarned = { viewModel.grantRewardedCoins(100) },
                            onClosed = { viewModel.onAppResume() },
                            onUnavailable = { viewModel.notifyAdUnavailable() }
                        )
                    }
                )

                AppScreen.LEADERBOARD -> LeaderboardScreen(
                    profile = profile,
                    entries = leaderboard,
                    isOnline = viewModel.leaderboardRepo.isOnline,
                    onBack = { viewModel.navigateBack() }
                )

                AppScreen.QUESTS_ACHIEVEMENTS -> AchievementsQuestsScreen(
                    profile = profile,
                    quests = quests,
                    achievements = achievements,
                    todayClaimed = profile.lastDailyClaimDay == today,
                    onBack = { viewModel.navigateBack() },
                    onClaimStreak = { viewModel.claimDailyStreakReward() },
                    onClaimQuest = { viewModel.claimQuest(it) }
                )

                AppScreen.SETTINGS -> SettingsScreen(
                    profile = profile,
                    settings = settings,
                    onBack = { viewModel.navigateBack() },
                    onUpdateSettings = { viewModel.updateSettings(it) },
                    onUpdateName = { viewModel.updatePlayerName(it) },
                    onResetProgress = { viewModel.resetAllProgress() }
                )
            }

            // Global animated Achievement Unlock Banner
            AnimatedVisibility(
                visible = achievementToast != null,
                enter = slideInVertically { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(top = 8.dp)
            ) {
                achievementToast?.let { ach ->
                    AchievementToastBanner(
                        title = ach.title,
                        rewardCoins = ach.rewardCoins,
                        onDismiss = { viewModel.dismissAchievementToast() }
                    )
                }
            }
        }
    }
}
