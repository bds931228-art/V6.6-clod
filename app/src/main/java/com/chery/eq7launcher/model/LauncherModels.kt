package com.chery.eq7launcher.model

import androidx.compose.ui.graphics.Color
import com.chery.eq7launcher.R

enum class LauncherTheme(val titleAr: String, val titleEn: String, val accent: Color) {
    SPATIAL("الفضائي", "Spatial", Color(0xFF4FD8E8)),
    DIAGONAL("القطري", "Diagonal", Color(0xFF4DA8E8)),
    HORIZON("الأفق", "Horizon", Color(0xFFE8B45B)),
    CLASSIC("الكلاسيكي", "Classic", Color(0xFF5DDCEB))
}

/** لون السيارة مستقل تماماً عن لون الثيم. */
enum class CarColor(val ar: String, val en: String, val swatch: Color, val side: Int, val top: Int) {
    GRAY("رصاصي", "Gray", Color(0xFF8D959D), R.drawable.car_eq7_gray, R.drawable.car_top_gray),
    SKY("سمائي", "Sky", Color(0xFF7DB4E8), R.drawable.car_eq7_sky, R.drawable.car_top_sky),
    WHITE("أبيض", "White", Color(0xFFEDF1F5), R.drawable.car_eq7_white, R.drawable.car_top_white),
    BLACK("أسود", "Black", Color(0xFF101317), R.drawable.car_eq7_black, R.drawable.car_top_black)
}

enum class DriveMode(val accent: Color) {
    ECO(Color(0xFF34D399)), COMFORT(Color(0xFF4FD8E8)), SPORT(Color(0xFFEF5A4C))
}

enum class RangeStandard(val factor: Float) { CLTC(1.0f), NEDC(0.91f), WLTP(0.80f) }

enum class SubPage(val ar: String, val en: String) {
    HOME("الرئيسية", "Home"), APPS("تطبيقاتي", "My Apps"), FILES("مدير الملفات", "Files"),
    STORE("المتجر", "Store"), UPDATES("التحديثات", "Updates")
}

enum class ActivePanel { NONE, SETTINGS, CLIMATE, VEHICLE_STATUS }

enum class Wallpaper { THEME, GLASSHOUSE, CUSTOM }

/** بيانات المركبة: قيم ثابتة حتى يتم ربط ناقل بيانات السيارة. */
data class VehicleData(
    val speedKmh: Float = 0f,
    val powerKw: Float = 0f,
    val batteryPercent: Int = 84,
    val baseRangeCltcKm: Int = 430,
    val outsideTempC: Int = 24,
    val tireBar: List<Float> = listOf(2.4f, 2.4f, 2.5f, 2.5f),   // FL FR RL RR
    val tireTemp: List<Int> = listOf(31, 32, 30, 31)
)

data class LauncherState(
    val theme: LauncherTheme = LauncherTheme.HORIZON,
    val carColor: CarColor = CarColor.GRAY,
    val customAccent: Color? = null,
    val subPage: SubPage = SubPage.HOME,
    val activePanel: ActivePanel = ActivePanel.NONE,
    val vehicle: VehicleData = VehicleData(),
    val speedLimitKmh: Int = 120,
    val speedAlertToneEnabled: Boolean = true,
    val chargeLimitPercent: Int = 90,
    val rangeStandard: RangeStandard = RangeStandard.CLTC,
    val driveMode: DriveMode = DriveMode.COMFORT,
    val driveModeLinksAccent: Boolean = true,
    val city: Int = 0,
    val brightnessPercent: Int = 82,
    val volumePercent: Int = 65,
    val autoHold: Boolean = true,
    val escOn: Boolean = true,
    val ambientLightOn: Boolean = true,
    val camera360On: Boolean = false,
    val doorsLocked: Boolean = true,
    val trunkOpen: Boolean = false,
    val chargePortOpen: Boolean = false,
    val mirrorsFolded: Boolean = false,
    val driverTempC: Float = 21.5f,
    val passengerTempC: Float = 22.0f,
    val fanLevel: Int = 3,
    val airflow: Int = 1,               // وجه، وجه+قدمين، قدمين
    val defrostFront: Boolean = false,
    val defrostRear: Boolean = false,
    val driverSeat: Int = 1,            // 1 تسخين، 0 إيقاف، -1 تبريد
    val passengerSeat: Int = 1,
    val acAuto: Boolean = true,
    val acSync: Boolean = true,
    val acRecirc: Boolean = false,
    val acAqs: Boolean = false,
    val acCooling: Boolean = true,
    val steeringHeat: Boolean = false,
    val ionizerOn: Boolean = true,
    val scentLevel: Int = 1,
    val isEnglish: Boolean = false,
    val wallpaper: Wallpaper = Wallpaper.THEME,
    val wallpaperUri: String = ""
) {
    val accent: Color get() = customAccent ?: theme.accent
    val isOverSpeed: Boolean get() = vehicle.speedKmh > speedLimitKmh
    val rangeKm: Int get() = (vehicle.baseRangeCltcKm * rangeStandard.factor).toInt()
}
