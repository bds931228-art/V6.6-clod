package com.chery.eq7launcher.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.chery.eq7launcher.model.*
import kotlinx.coroutines.flow.first
import org.json.JSONObject

private val Context.dataStore by preferencesDataStore(name = "eq7_settings")
private val KEY = stringPreferencesKey("state_json")

private inline fun <reified T : Enum<T>> JSONObject.enum(k: String, d: T): T =
    enumValues<T>().firstOrNull { it.name == optString(k) } ?: d

fun LauncherState.toJson(): String = JSONObject().apply {
    put("theme", theme.name); put("car", carColor.name)
    customAccent?.let { put("accent", it.toArgb()) }
    put("limit", speedLimitKmh); put("tone", speedAlertToneEnabled); put("charge", chargeLimitPercent)
    put("range", rangeStandard.name); put("drive", driveMode.name); put("link", driveModeLinksAccent)
    put("city", city); put("bright", brightnessPercent); put("volume", volumePercent)
    put("hold", autoHold); put("esc", escOn); put("ambient", ambientLightOn); put("cam", camera360On)
    put("locked", doorsLocked); put("trunk", trunkOpen); put("port", chargePortOpen); put("mirrors", mirrorsFolded)
    put("tDriver", driverTempC.toDouble()); put("tPass", passengerTempC.toDouble()); put("fan", fanLevel)
    put("flow", airflow); put("defF", defrostFront); put("defR", defrostRear)
    put("seatD", driverSeat); put("seatP", passengerSeat)
    put("auto", acAuto); put("sync", acSync); put("recirc", acRecirc); put("aqs", acAqs); put("ac", acCooling)
    put("wheel", steeringHeat); put("ion", ionizerOn); put("scent", scentLevel)
    put("en", isEnglish); put("wall", wallpaper.name); put("wallUri", wallpaperUri)
}.toString()

private fun fromJson(s: String, d: LauncherState): LauncherState = JSONObject(s).run {
    d.copy(
        theme = enum("theme", d.theme), carColor = enum("car", d.carColor),
        customAccent = if (has("accent")) Color(getInt("accent")) else null,
        speedLimitKmh = optInt("limit", d.speedLimitKmh), speedAlertToneEnabled = optBoolean("tone", true),
        chargeLimitPercent = optInt("charge", d.chargeLimitPercent), rangeStandard = enum("range", d.rangeStandard),
        driveMode = enum("drive", d.driveMode), driveModeLinksAccent = optBoolean("link", true),
        city = optInt("city"), brightnessPercent = optInt("bright", d.brightnessPercent),
        volumePercent = optInt("volume", d.volumePercent),
        autoHold = optBoolean("hold", true), escOn = optBoolean("esc", true),
        ambientLightOn = optBoolean("ambient", true), camera360On = optBoolean("cam"),
        doorsLocked = optBoolean("locked", true), trunkOpen = optBoolean("trunk"),
        chargePortOpen = optBoolean("port"), mirrorsFolded = optBoolean("mirrors"),
        driverTempC = optDouble("tDriver", 21.5).toFloat(), passengerTempC = optDouble("tPass", 22.0).toFloat(),
        fanLevel = optInt("fan", 3), airflow = optInt("flow", 1),
        defrostFront = optBoolean("defF"), defrostRear = optBoolean("defR"),
        driverSeat = optInt("seatD", 1), passengerSeat = optInt("seatP", 1),
        acAuto = optBoolean("auto", true), acSync = optBoolean("sync", true), acRecirc = optBoolean("recirc"),
        acAqs = optBoolean("aqs"), acCooling = optBoolean("ac", true), steeringHeat = optBoolean("wheel"),
        ionizerOn = optBoolean("ion", true), scentLevel = optInt("scent", 1).coerceIn(0, 2),
        isEnglish = optBoolean("en"), wallpaper = enum("wall", d.wallpaper), wallpaperUri = optString("wallUri")
    )
}

suspend fun Context.loadState(): LauncherState {
    val d = LauncherState()
    return runCatching { dataStore.data.first()[KEY]?.let { fromJson(it, d) } }.getOrNull() ?: d
}

suspend fun Context.saveState(json: String) {
    runCatching { dataStore.edit { it[KEY] = json } }
}
