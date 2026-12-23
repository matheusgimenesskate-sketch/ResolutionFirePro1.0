package com.resolutionfirepro.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.resolutionfirepro.app.ui.AppPickerScreen
import com.resolutionfirepro.app.ui.FireProTheme
import com.resolutionfirepro.app.ui.HomeScreen
import com.resolutionfirepro.app.ui.InstalledApp
import com.resolutionfirepro.app.ui.PureBlack
import com.resolutionfirepro.app.ui.SettingsScreen
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ShizukuManager.init(applicationContext)

        val metrics = resources.displayMetrics
        val deviceWidth = metrics.widthPixels
        val deviceHeight = metrics.heightPixels
        val deviceDensity = metrics.densityDpi
        AppPreferences.saveDeviceDefaults(applicationContext, deviceWidth, deviceHeight, deviceDensity)

        setContent {
            FireProTheme {
                FireProApp()
            }
        }
    }

    override fun onResume() {
        super.onResume()
    }

    override fun onDestroy() {
        super.onDestroy()
        performFullReset(applicationContext)
    }
}

private sealed class Screen {
    data object Home : Screen()
    data object Picker : Screen()
    data class Settings(val packageName: String) : Screen()
}

@Composable
private fun FireProApp() {
    val context = LocalContext.current

    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    var games by remember { mutableStateOf(AppPreferences.getGames(context)) }
    var shizukuActive by remember { mutableStateOf(false) }
    var usagePermission by remember { mutableStateOf(ForegroundMonitor.hasUsagePermission(context)) }
    var overlayPermission by remember { mutableStateOf(canDrawOverlay(context)) }
    var showPermissionDialog by remember { mutableStateOf(false) }
    var refreshing by remember { mutableStateOf(false) }

    val deviceWidth = remember { AppPreferences.getDeviceWidth(context) }
    val deviceHeight = remember { AppPreferences.getDeviceHeight(context) }
    val deviceDensity = remember { AppPreferences.getDeviceDensity(context) }

    val activity = context as? ComponentActivity

    // Atualizar status periodicamente enquanto estiver na tela
    LaunchedEffect(screen, refreshing) {
        while (true) {
            usagePermission = ForegroundMonitor.hasUsagePermission(context)
            overlayPermission = canDrawOverlay(context)
            shizukuActive = ShizukuManager.isShizukuRunning() && ShizukuManager.hasPermission()
            if (shizukuActive && !ShizukuManager.isServiceReady()) {
                ShizukuManager.bindService(context) { }
            }
            delay(1500)
        }
    }

    // Monitor de primeiro plano
    DisposableEffect(games) {
        val enabled = games.firstOrNull { it.enabled }
        if (enabled == null) {
            onDispose { }
        } else {
            val monitor = object : ForegroundMonitor {
                override fun onForegroundPackage(packageName: String?) {
                    if (packageName == null) return
                    if (packageName == enabled.packageName) {
                        // Jogo está em primeiro plano: aplicar resolução
                        applyResolutionForGame(context, enabled)
                        if (enabled.fpsCounterEnabled && canDrawOverlay(context)) {
                            FpsOverlayService.start(context, enabled.packageName, enabled.fpsCounterSize)
                        }
                    } else {
                        // Jogo saiu do primeiro plano: resetar
                        if (packageName != context.packageName) {
                            resetResolution(context)
                            FpsOverlayService.stop(context)
                        }
                    }
                }
            }
            ForegroundMonitor.startMonitor(context, monitor)
            onDispose {
                ForegroundMonitor.stopMonitor()
            }
        }
    }

    when (val currentScreen = screen) {
        is Screen.Home -> {
            HomeScreen(
                games = games,
                shizukuActive = shizukuActive,
                usagePermission = usagePermission,
                overlayPermission = overlayPermission,
                onShizukuClick = {
                    handleShizukuClick(
                        context = context,
                        onActive = { shizukuActive = true }
                    )
                },
                onUsagePermissionClick = {
                    if (!ForegroundMonitor.hasUsagePermission(context)) {
                        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        try {
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            Toast.makeText(context, "Não foi possível abrir as configurações de uso", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(context, "Permissão já concedida", Toast.LENGTH_SHORT).show()
                    }
                },
                onOverlayPermissionClick = {
                    if (!canDrawOverlay(context)) {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}")
                        ).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        try {
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            Toast.makeText(context, "Não foi possível abrir as configurações de sobreposição", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(context, "Permissão já concedida", Toast.LENGTH_SHORT).show()
                    }
                },
                onAddAppClick = {
                    screen = Screen.Picker
                },
                onGameToggle = { game, enabled ->
                    if (enabled) {
                        // Desativar outros
                        val updated = games.map { it.copy(enabled = it.packageName == game.packageName) }
                        games = updated
                        AppPreferences.saveGames(context, updated)
                        applyResolutionForGame(context, game)
                        launchApp(context, game.packageName)
                        if (game.fpsCounterEnabled && canDrawOverlay(context)) {
                            FpsOverlayService.start(context, game.packageName, game.fpsCounterSize)
                        }
                    } else {
                        val updated = games.map { it.copy(enabled = false) }
                        games = updated
                        AppPreferences.saveGames(context, updated)
                        resetResolution(context)
                        FpsOverlayService.stop(context)
                    }
                },
                onGameSettingsClick = { game ->
                    screen = Screen.Settings(game.packageName)
                },
                onGameRemove = { game ->
                    val updated = games.filter { it.packageName != game.packageName }
                    games = updated
                    AppPreferences.saveGames(context, updated)
                    if (game.enabled) {
                        resetResolution(context)
                        FpsOverlayService.stop(context)
                    }
                },
                onResetAllClick = {
                    performFullReset(context)
                    games = AppPreferences.getGames(context).map { it.copy(enabled = false) }
                    AppPreferences.saveGames(context, games)
                    FpsOverlayService.stop(context)
                    Toast.makeText(context, "Tudo restaurado", Toast.LENGTH_SHORT).show()
                },
                onHomeTabClick = { screen = Screen.Home },
                onSettingsTabClick = {
                    val first = games.firstOrNull()
                    if (first != null) {
                        screen = Screen.Settings(first.packageName)
                    } else {
                        Toast.makeText(context, "Adicione um aplicativo primeiro", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }

        is Screen.Picker -> {
            AppPickerScreen(
                onBack = { screen = Screen.Home },
                onAppSelected = { app ->
                    val existing = games.firstOrNull { it.packageName == app.packageName }
                    if (existing == null) {
                        val newGame = GameConfig(
                            packageName = app.packageName,
                            appName = app.appName,
                            width = deviceWidth,
                            height = deviceHeight,
                            density = deviceDensity,
                            enabled = false,
                            fpsCounterEnabled = false,
                            fpsCounterSize = 14f
                        )
                        val updated = games + newGame
                        games = updated
                        AppPreferences.saveGames(context, updated)
                    } else {
                        Toast.makeText(context, "Aplicativo já adicionado", Toast.LENGTH_SHORT).show()
                    }
                    screen = Screen.Home
                }
            )
        }

        is Screen.Settings -> {
            val game = games.firstOrNull { it.packageName == currentScreen.packageName }
            if (game == null) {
                screen = Screen.Home
            } else {
                SettingsScreen(
                    appName = game.appName,
                    deviceWidth = deviceWidth,
                    deviceHeight = deviceHeight,
                    deviceDensity = deviceDensity,
                    initialWidth = game.width,
                    initialHeight = game.height,
                    initialDensity = game.density,
                    initialFpsEnabled = game.fpsCounterEnabled,
                    initialFpsSize = game.fpsCounterSize,
                    onSave = { width, height, density, fpsEnabled, fpsSize ->
                        val updated = games.map {
                            if (it.packageName == game.packageName) {
                                it.copy(
                                    width = width,
                                    height = height,
                                    density = density,
                                    fpsCounterEnabled = fpsEnabled,
                                    fpsCounterSize = fpsSize
                                )
                            } else it
                        }
                        games = updated
                        AppPreferences.saveGames(context, updated)
                        if (game.enabled) {
                            applyResolutionForGame(context, updated.first { it.packageName == game.packageName })
                            if (fpsEnabled && canDrawOverlay(context)) {
                                FpsOverlayService.start(context, game.packageName, fpsSize)
                            } else {
                                FpsOverlayService.stop(context)
                            }
                        }
                        Toast.makeText(context, "Configurações salvas", Toast.LENGTH_SHORT).show()
                        screen = Screen.Home
                    },
                    onRestore = {
                        val updated = games.map {
                            if (it.packageName == game.packageName) {
                                it.copy(
                                    width = deviceWidth,
                                    height = deviceHeight,
                                    density = deviceDensity,
                                    fpsCounterEnabled = false,
                                    fpsCounterSize = 14f
                                )
                            } else it
                        }
                        games = updated
                        AppPreferences.saveGames(context, updated)
                        if (game.enabled) {
                            resetResolution(context)
                            FpsOverlayService.stop(context)
                        }
                        Toast.makeText(context, "Resolução restaurada", Toast.LENGTH_SHORT).show()
                        screen = Screen.Home
                    },
                    onHomeTabClick = { screen = Screen.Home },
                    onSettingsTabClick = { }
                )
            }
        }
    }
}

private fun handleShizukuClick(
    context: Context,
    onActive: () -> Unit
) {
    if (!ShizukuManager.isShizukuInstalled(context)) {
        ShizukuManager.openShizuku(context)
        Toast.makeText(context, "Instale o Shizuku pela Play Store", Toast.LENGTH_LONG).show()
        return
    }
    if (!ShizukuManager.isShizukuRunning()) {
        ShizukuManager.openShizuku(context)
        Toast.makeText(context, "Inicie o Shizuku e volte", Toast.LENGTH_LONG).show()
        return
    }
    ShizukuManager.requestPermission { granted ->
        if (granted) {
            ShizukuManager.bindService(context) { bound ->
                if (bound) {
                    onActive()
                } else {
                    Toast.makeText(context, "Falha ao conectar o serviço Shizuku", Toast.LENGTH_LONG).show()
                }
            }
        } else {
            Toast.makeText(context, "Permissão negada pelo Shizuku", Toast.LENGTH_LONG).show()
        }
    }
}

private fun applyResolutionForGame(context: Context, game: GameConfig) {
    if (!ShizukuManager.isServiceReady()) {
        Toast.makeText(context, "Shizuku parado ou sem permissão", Toast.LENGTH_SHORT).show()
        return
    }
    ShizukuManager.execShell("wm size ${game.width}x${game.height}")
    ShizukuManager.execShell("wm density ${game.density}")
}

private fun resetResolution(context: Context) {
    if (ShizukuManager.isServiceReady()) {
        ShizukuManager.execShell("wm size reset")
        ShizukuManager.execShell("wm density reset")
    }
}

private fun performFullReset(context: Context) {
    resetResolution(context)
    AppPreferences.disableAllGames(context)
    FpsOverlayService.stop(context)
}

private fun launchApp(context: Context, packageName: String) {
    try {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } else {
            Toast.makeText(context, "Não foi possível abrir o aplicativo", Toast.LENGTH_SHORT).show()
        }
    } catch (_: Exception) {
        Toast.makeText(context, "Erro ao abrir o aplicativo", Toast.LENGTH_SHORT).show()
    }
}

private fun canDrawOverlay(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        Settings.canDrawOverlays(context)
    } else {
        true
    }
}
