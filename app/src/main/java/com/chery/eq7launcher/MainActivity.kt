package com.chery.eq7launcher

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.chery.eq7launcher.audio.SpeedAlertPlayer
import com.chery.eq7launcher.data.*
import com.chery.eq7launcher.model.*
import com.chery.eq7launcher.ui.components.*
import com.chery.eq7launcher.ui.panels.*
import com.chery.eq7launcher.ui.screens.*
import com.chery.eq7launcher.ui.theme.*
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val alertPlayer = SpeedAlertPlayer()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hideSystemBars()
        setContent { LauncherRoot(alertPlayer) }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) return
        hideSystemBars()
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }

    override fun onDestroy() {
        alertPlayer.release()
        super.onDestroy()
    }
}

/** لوحة تصميم بارتفاع ثابت 756dp وعرض مرن لملء شاشة السيارة العريضة 1920×720 بالكامل دون هوامش أو قص. */
@Composable
private fun DesignCanvas(content: @Composable BoxScope.() -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().background(Color(0xFF060B10)), Alignment.Center) {
        val scale = constraints.maxHeight / 756f
        val canvasWidthDp = (constraints.maxWidth / scale).dp
        CompositionLocalProvider(
            LocalDensity provides Density(scale, 1f),
            LocalLayoutDirection provides LayoutDirection.Ltr
        ) {
            Box(Modifier.requiredSize(canvasWidthDp, 756.dp), content = content)
        }
    }
}

@Composable
private fun ComponentActivity.LauncherRoot(alertPlayer: SpeedAlertPlayer) {
    var state by remember { mutableStateOf(LauncherState()) }
    var loaded by remember { mutableStateOf(false) }
    var cleaning by remember { mutableStateOf(0) }
    val update: Update = { change -> state = state.change() }
    val audio = remember { getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val telemetry = remember { CarTelemetryBridge(applicationContext) }

    DisposableEffect(Unit) {
        telemetry.connect()
        onDispose { telemetry.disconnect() }
    }

    LaunchedEffect(Unit) {
        val saved = applicationContext.loadState()
        // مستوى الصوت يُقرأ من النظام ولا يُفرض عليه عند الإقلاع
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        state = saved.copy(volumePercent = audio.getStreamVolume(AudioManager.STREAM_MUSIC) * 100 / max)
        loaded = true
    }

    LaunchedEffect(loaded) {
        if (!loaded) return@LaunchedEffect
        while (true) {
            val updated = telemetry.readInto(state.vehicle)
            if (updated != state.vehicle) {
                state = state.copy(vehicle = updated)
            }
            delay(500)
        }
    }

    if (loaded) {
        val json = state.toJson()
        LaunchedEffect(json) { delay(200); applicationContext.saveState(json) }
        LaunchedEffect(state.brightnessPercent) {
            window.attributes = window.attributes.apply { screenBrightness = state.brightnessPercent / 100f }
        }
    }
    var lastVolume by remember { mutableStateOf(-1) }
    LaunchedEffect(state.volumePercent, loaded) {
        if (!loaded) return@LaunchedEffect
        if (lastVolume >= 0 && lastVolume != state.volumePercent) runCatching {
            val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, state.volumePercent * max / 100, 0)
        }
        lastVolume = state.volumePercent
    }
    LaunchedEffect(state.isOverSpeed, state.speedAlertToneEnabled) {
        while (state.isOverSpeed && state.speedAlertToneEnabled) {
            alertPlayer.playAlertIfDue(true, true)
            delay(1900)
        }
    }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            state = state.copy(wallpaper = Wallpaper.CUSTOM, wallpaperUri = uri.toString())
        }
    }
    val close = { state = state.copy(activePanel = ActivePanel.NONE) }
    fun open(p: ActivePanel) { state = state.copy(activePanel = p) }
    fun page(p: SubPage) { state = state.copy(subPage = p, activePanel = ActivePanel.NONE) }

    // اللانشر هو الشاشة الرئيسية: زر الرجوع يغلق اللوحة أو يعود للرئيسية فقط
    BackHandler {
        if (state.activePanel != ActivePanel.NONE) close() else page(SubPage.HOME)
    }

    CheryEQ7Theme(state.accent) {
        CompositionLocalProvider(LocalEn provides state.isEnglish) {
            DesignCanvas {
                if (!loaded) return@DesignCanvas
                if (state.subPage == SubPage.HOME) {
                    HomeBackground(state)
                    HomeStage(state, update)
                } else {
                    SubPagesContent(state) { page(it) }
                }
                TopStatusBar(
                    state,
                    onToggleLang = { state = state.copy(isEnglish = !state.isEnglish) },
                    onCycleTheme = {
                        val t = LauncherTheme.entries
                        state = state.copy(theme = t[(state.theme.ordinal + 1) % t.size], customAccent = null, subPage = SubPage.HOME)
                    },
                    onOpenStatus = { open(ActivePanel.VEHICLE_STATUS) },
                    onOpenApps = { page(SubPage.APPS) }
                )
                BottomGlassDock(state, onHome = { page(SubPage.HOME) }, onOpenPanel = { open(it) })

                when (state.activePanel) {
                    ActivePanel.SETTINGS -> ControlCenterPanel(
                        state, update, close,
                        onClean = { close(); cleaning = 30 },
                        onPickImage = { runCatching { imagePicker.launch(arrayOf("image/*")) } }
                    )
                    ActivePanel.CLIMATE -> ClimateControlPanel(state, update, close)
                    ActivePanel.VEHICLE_STATUS -> VehicleStatusPanel(state, update, close)
                    ActivePanel.NONE -> Unit
                }

                if (cleaning > 0) {
                    LaunchedEffect(cleaning) { delay(1000); cleaning-- }
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    Column(
                        Modifier.fillMaxSize().background(Color.Black)
                            .pointerInput(Unit) { detectTapGestures(onLongPress = { cleaning = 0 }) },
                        Arrangement.Center, Alignment.CenterHorizontally
                    ) {
                        T("$cleaning", 72, color = state.accent, bold = true)
                        T(tr("وضع تنظيف الشاشة — ضغطة مطولة للخروج", "Screen cleaning — long press to exit"), 18, color = TextSecondary)
                    }
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }
        }
    }
}
```[cite: 2]

---

بعد عمل **Commit** وبناء الـ APK وتثبيته على شاشة السيارة، نفّذ هذين الأمرين لمنح التطبيق صلاحيات قراءة السرعة والبطارية:
```cmd
adb shell pm grant com.chery.eq7launcher android.car.permission.CAR_SPEED
adb shell pm grant com.chery.eq7launcher android.car.permission.CAR_ENERGY
