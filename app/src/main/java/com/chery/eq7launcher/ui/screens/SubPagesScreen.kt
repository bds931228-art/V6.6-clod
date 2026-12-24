package com.chery.eq7launcher.ui.screens

import android.content.ComponentName
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.chery.eq7launcher.model.LauncherState
import com.chery.eq7launcher.model.SubPage
import com.chery.eq7launcher.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private class AppEntry(val label: String, val component: ComponentName, val icon: ImageBitmap)

private fun Modifier.tile() = glass(14, Color(0xFF232F3A), Color(0x385DDCEB), Color(0xFF17222C))

@Composable
fun SubPagesContent(state: LauncherState, onSelectPage: (SubPage) -> Unit) {
    Box(Modifier.at(68, 101, 1209, 58).glass(10, Color(0xFF232F3A), Color(0x33FFFFFF)))
    // ترتيب التبويبات من اليسار كما في التصميم
    val tabs = listOf(SubPage.HOME to 296, SubPage.APPS to 442, SubPage.FILES to 600, SubPage.STORE to 756, SubPage.UPDATES to 898)
    tabs.forEach { (page, x) ->
        val on = state.subPage == page
        Box(
            Modifier.at(x, 102, 142, 56).background(if (on) state.accent.copy(alpha = 0.10f) else Color.Transparent)
                .tap { onSelectPage(page) },
            Alignment.Center
        ) { T(tr(page.ar, page.en), 17, color = if (on) state.accent else Color(0xFFB7C3CE), bold = true, title = true) }
        if (on) Box(Modifier.at(x + 18, 156, 106, 3).background(state.accent))
    }

    when (state.subPage) {
        SubPage.APPS -> AppGrid()
        SubPage.FILES -> InfoPage(Icons.Default.Folder, tr("مدير الملفات", "Files"), tr("اضغط لفتح مستعرض ملفات النظام", "Tap to open the system file browser"), state.accent) {
            Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*")
        }
        SubPage.STORE -> InfoPage(Icons.Default.ShoppingBag, tr("المتجر", "Store"), tr("اضغط لفتح متجر التطبيقات المثبت", "Tap to open the installed app store"), state.accent) {
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MARKET)
        }
        SubPage.UPDATES -> InfoPage(Icons.Default.SystemUpdate, tr("التحديثات", "Updates"), "Chery eQ7 Launcher v6.6.0 • Android 9 (API 28)", state.accent) {
            Intent(Settings.ACTION_DEVICE_INFO_SETTINGS)
        }
        SubPage.HOME -> Unit
    }
}

@Composable
private fun AppGrid() {
    val context = LocalContext.current
    val apps by produceState(emptyList<AppEntry>()) {
        value = withContext(Dispatchers.IO) {
            val pm = context.packageManager
            pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
                .filter { it.activityInfo.packageName != context.packageName }
                .mapNotNull { info ->
                    runCatching {
                        AppEntry(
                            info.loadLabel(pm).toString(),
                            ComponentName(info.activityInfo.packageName, info.activityInfo.name),
                            info.loadIcon(pm).toBitmap(128, 128).asImageBitmap()
                        )
                    }.getOrNull()
                }
                .sortedBy { it.label.lowercase() }
        }
    }
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = Modifier.at(68, 194, 1209, 446),
        horizontalArrangement = Arrangement.spacedBy(22.dp),
        verticalArrangement = Arrangement.spacedBy(21.dp)
    ) {
        items(apps, key = { it.component.flattenToString() }) { app ->
            Column(
                Modifier.height(134.dp).tile().tap {
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                                .setComponent(app.component).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                }.padding(horizontal = 10.dp),
                Arrangement.Center, Alignment.CenterHorizontally
            ) {
                Image(app.icon, app.label, Modifier.size(68.dp))
                Spacer(Modifier.height(10.dp))
                T(app.label, 19, bold = true)
            }
        }
    }
}

@Composable
private fun InfoPage(icon: ImageVector, title: String, subtitle: String, accent: Color, intent: () -> Intent) {
    val context = LocalContext.current
    Column(
        Modifier.at(68, 194, 1209, 446).tile().tap {
            runCatching { context.startActivity(intent().addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        },
        Arrangement.Center, Alignment.CenterHorizontally
    ) {
        Ic(icon, accent, 72)
        Spacer(Modifier.height(16.dp))
        T(title, 28, bold = true, title = true)
        Spacer(Modifier.height(8.dp))
        T(subtitle, 17, color = TextSecondary)
    }
}
