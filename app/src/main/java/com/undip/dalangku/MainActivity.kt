package com.undip.dalangku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.undip.dalangku.data.model.AccessibilitySettings
import com.undip.dalangku.ui.screens.AccessibilityScreen
import com.undip.dalangku.ui.screens.HomeScreen
import com.undip.dalangku.ui.screens.MissionScreen
import com.undip.dalangku.ui.screens.OpeningScreen
import com.undip.dalangku.ui.screens.RecordingsScreen
import com.undip.dalangku.ui.screens.StoryChoiceScreen
import com.undip.dalangku.ui.screens.StoryDetailScreen
import com.undip.dalangku.ui.screens.StoryListScreen
import com.undip.dalangku.ui.screens.StoryPlayerScreen
import com.undip.dalangku.ui.screens.StudioScreen
import com.undip.dalangku.ui.theme.DALANGKUTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DalangkuApp()
        }
    }
}

@Composable
fun DalangkuApp() {
    val context = LocalContext.current
    val app = context.applicationContext as DalangkuApplication
    val container = app.container

    // Collect settings untuk reactive theme
    val settings by container.settingsRepository.settingsFlow
        .collectAsState(initial = AccessibilitySettings())

    // Update haptic enabled setiap kali settings berubah
    container.hapticFeedbackManager.isEnabled = settings.hapticEnabled

    DALANGKUTheme(largeText = settings.largeText) {
        val navController = rememberNavController()
        val lifecycleOwner = LocalLifecycleOwner.current

        // Hentikan semua audio & rekaman aktif saat app di-background (ON_STOP)
        DisposableEffect(lifecycleOwner) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_STOP) {
                    container.hybridAudioPlayer.stopAll()
                    if (container.voiceRecorderManager.state == com.undip.dalangku.audio.VoiceRecorderManager.State.RECORDING) {
                        container.voiceRecorderManager.cancel()
                    }
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }

        // Hentikan audio saat berpindah layar (route change)
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: "opening"
        DisposableEffect(currentRoute) {
            onDispose {
                // stopAll dipanggil setiap kali route di-dispose (layar ditinggalkan)
                container.hybridAudioPlayer.stopAll()
            }
        }

        NavHost(
            navController = navController,
            startDestination = "opening"
        ) {
            // ── Opening ──────────────────────────────
            composable("opening") {
                OpeningScreen(
                    onMulaiClick = {
                        navController.navigate("home") {
                            popUpTo("opening") { inclusive = true }
                        }
                    }
                )
            }

            // ── Home ─────────────────────────────────
            composable("home") {
                HomeScreen(
                    onNavigateToStory = { navController.navigate("story_list") { launchSingleTop = true } },
                    onNavigateToStudio = { navController.navigate("studio") { launchSingleTop = true } },
                    onNavigateToMission = { navController.navigate("mission") { launchSingleTop = true } },
                    onNavigateToAccessibility = { navController.navigate("accessibility") { launchSingleTop = true } },
                    onCurrentRouteChange = { route ->
                        when (route) {
                            "story_list" -> navController.navigate("story_list") { launchSingleTop = true }
                            "studio" -> navController.navigate("studio") { launchSingleTop = true }
                            "mission" -> navController.navigate("mission") { launchSingleTop = true }
                        }
                    },
                    currentRoute = "home",
                    onReadGuideClick = {
                        container.hybridAudioPlayer.speakText(
                            "Halaman Beranda. Pilih Panggung Cerita, Studio Dalang, atau Misi Budaya.",
                            settings.speechRate
                        )
                    }
                )
            }

            // ── Story List ───────────────────────────
            composable("story_list") {
                val episodes = remember { container.contentRepository.getEpisodes() }
                StoryListScreen(
                    episodes = episodes,
                    currentRoute = "story_list",
                    onNavigate = { route ->
                        when (route) {
                            "home" -> navController.navigate("home") {
                                popUpTo("home") { inclusive = true }
                            }
                            "studio" -> navController.navigate("studio") { launchSingleTop = true }
                            "mission" -> navController.navigate("mission") { launchSingleTop = true }
                        }
                    },
                    onEpisodeClick = { episode ->
                        navController.navigate("story_detail/${episode.episodeId}")
                    },
                    onBack = { navController.popBackStack() },
                    onReadGuideClick = {
                        container.hybridAudioPlayer.speakText(
                            "Daftar Panggung Cerita. Pilih episode yang sudah disetujui untuk mulai mendengarkan.",
                            settings.speechRate
                        )
                    }
                )
            }

            // ── Story Detail ─────────────────────────
            composable(
                route = "story_detail/{episodeId}",
                arguments = listOf(navArgument("episodeId") { type = NavType.StringType })
            ) { backStack ->
                val episodeId = backStack.arguments?.getString("episodeId") ?: ""
                val episode = remember(episodeId) { container.contentRepository.getEpisodeById(episodeId) }
                episode?.let {
                    StoryDetailScreen(
                        episode = it,
                        onBack = { navController.popBackStack() },
                        onMulaiMendengar = {
                            navController.navigate("story_player/${it.episodeId}/${it.startSceneId}")
                        },
                        onReadGuideClick = {
                            container.hybridAudioPlayer.speakText(
                                "Detail cerita ${it.title}. ${it.summary}. Tekan Mulai Mendengar untuk memulai adegan.",
                                settings.speechRate
                            )
                        }
                    )
                }
            }

            // ── Story Player ─────────────────────────
            composable(
                route = "story_player/{episodeId}/{sceneId}",
                arguments = listOf(
                    navArgument("episodeId") { type = NavType.StringType },
                    navArgument("sceneId") { type = NavType.StringType }
                )
            ) { backStack ->
                val episodeId = backStack.arguments?.getString("episodeId") ?: ""
                val sceneId = backStack.arguments?.getString("sceneId") ?: ""
                val scene = remember(episodeId, sceneId) {
                    container.contentRepository.getSceneById(episodeId, sceneId)
                }
                scene?.let {
                    StoryPlayerScreen(
                        scene = it,
                        audioPlayer = container.hybridAudioPlayer,
                        settings = settings,
                        haptic = container.hapticFeedbackManager,
                        onChooseAction = {
                            navController.navigate("story_choice/$episodeId/$sceneId")
                        },
                        onFinished = {
                            navController.navigate("home") {
                                popUpTo("home") { inclusive = true }
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            // ── Story Choice ─────────────────────────
            composable(
                route = "story_choice/{episodeId}/{sceneId}",
                arguments = listOf(
                    navArgument("episodeId") { type = NavType.StringType },
                    navArgument("sceneId") { type = NavType.StringType }
                )
            ) { backStack ->
                val episodeId = backStack.arguments?.getString("episodeId") ?: ""
                val sceneId = backStack.arguments?.getString("sceneId") ?: ""
                val scene = remember(episodeId, sceneId) {
                    container.contentRepository.getSceneById(episodeId, sceneId)
                }
                scene?.let {
                    StoryChoiceScreen(
                        choicePrompt = it.choicePrompt,
                        choices = it.choices,
                        audioPlayer = container.hybridAudioPlayer,
                        settings = settings,
                        haptic = container.hapticFeedbackManager,
                        onLanjutkan = { nextSceneId ->
                            navController.navigate("story_player/$episodeId/$nextSceneId") {
                                popUpTo("story_choice/$episodeId/$sceneId") { inclusive = true }
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            // ── Studio Dalang ────────────────────────
            composable("studio") {
                StudioScreen(
                    recorderManager = container.voiceRecorderManager,
                    recordingRepository = container.recordingRepository,
                    audioPlayer = container.hybridAudioPlayer,
                    haptic = container.hapticFeedbackManager,
                    currentRoute = "studio",
                    onNavigate = { route ->
                        when (route) {
                            "home" -> navController.navigate("home") {
                                popUpTo("home") { inclusive = true }
                            }
                            "story_list" -> navController.navigate("story_list") { launchSingleTop = true }
                            "mission" -> navController.navigate("mission") { launchSingleTop = true }
                        }
                    },
                    onNavigateToRecordings = {
                        navController.navigate("recordings") { launchSingleTop = true }
                    },
                    onReadGuideClick = {
                        container.hybridAudioPlayer.speakText(
                            "Studio Dalang. Tekan tombol tengah untuk merekam suara hingga 30 detik, lalu putar atau simpan karyamu.",
                            settings.speechRate
                        )
                    }
                )
            }

            // ── Misi Budaya ──────────────────────────
            composable("mission") {
                val missions = remember { container.contentRepository.getMissions() }
                MissionScreen(
                    questions = missions,
                    audioPlayer = container.hybridAudioPlayer,
                    settings = settings,
                    haptic = container.hapticFeedbackManager,
                    currentRoute = "mission",
                    onNavigate = { route ->
                        when (route) {
                            "home" -> navController.navigate("home") {
                                popUpTo("home") { inclusive = true }
                            }
                            "story_list" -> navController.navigate("story_list") { launchSingleTop = true }
                            "studio" -> navController.navigate("studio") { launchSingleTop = true }
                        }
                    },
                    onReadGuideClick = {
                        container.hybridAudioPlayer.speakText(
                            "Misi Budaya. Tekan Putar bunyi untuk mendengarkan instrumen gamelan, lalu pilih jawaban A, B, atau C.",
                            settings.speechRate
                        )
                    }
                )
            }

            // ── Pengaturan Aksesibilitas ─────────────
            composable("accessibility") {
                AccessibilityScreen(
                    settings = settings,
                    settingsRepository = container.settingsRepository,
                    haptic = container.hapticFeedbackManager,
                    onBack = { navController.popBackStack() },
                    onReadGuideClick = {
                        container.hybridAudioPlayer.speakText(
                            "Pengaturan Aksesibilitas. Atur suara otomatis, getar, kecepatan narasi, mode teks besar, atau buka Panduan Pendamping.",
                            settings.speechRate
                        )
                    }
                )
            }

            // ── Hasil Karya (Daftar Rekaman) ─────────
            composable("recordings") {
                RecordingsScreen(
                    recordingRepository = container.recordingRepository,
                    audioPlayer = container.hybridAudioPlayer,
                    haptic = container.hapticFeedbackManager,
                    onBack = { navController.popBackStack() },
                    onReadGuideClick = {
                        container.hybridAudioPlayer.speakText(
                            "Daftar Hasil Karya. Putar, hapus, atau ekspor rekaman suaramu bersama pendamping.",
                            settings.speechRate
                        )
                    }
                )
            }
        }
    }
}
