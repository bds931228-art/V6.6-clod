package com.chery.eq7launcher.data

import android.content.Context
import com.chery.eq7launcher.model.VehicleData
import kotlin.math.roundToInt

class CarTelemetryBridge(private val context: Context) {
    private var carInstance: Any? = null
    private var propertyManager: Any? = null

    private companion object {
        const val PROP_SPEED = 0x11600207          // PERF_VEHICLE_SPEED (Float)
        const val PROP_EV_BATTERY = 0x11400309     // EV_BATTERY_LEVEL (Int/Float)
        const val PROP_RANGE = 0x11600308          // RANGE_REMAINING (Float)
        const val PROP_BATTERY_RANGE = 0x2160030d  // BATTERY_RANGE_REMAINING (Float)
    }

    fun connect() {
        runCatching {
            val carClass = Class.forName("android.car.Car")
            val createCar = carClass.getMethod("createCar", Context::class.java)
            carInstance = createCar.invoke(null, context.applicationContext)

            val connectMethod = carClass.getMethod("connect")
            runCatching { connectMethod.invoke(carInstance) }

            val getManager = carClass.getMethod("getCarManager", String::class.java)
            propertyManager = getManager.invoke(carInstance, "property")
        }
    }

    fun readInto(current: VehicleData): VehicleData {
        val mgr = propertyManager ?: return current
        val speedMs = readFloat(mgr, PROP_SPEED)
        val battery = readInt(mgr, PROP_EV_BATTERY)
        val rangeRaw = readFloat(mgr, PROP_RANGE) ?: readFloat(mgr, PROP_BATTERY_RANGE)

        val newSpeedKmh = if (speedMs != null) (speedMs * 3.6f).coerceAtLeast(0f) else current.speedKmh
        val newBattery = battery?.coerceIn(0, 100) ?: current.batteryPercent
        val newRangeKm = if (rangeRaw != null && rangeRaw >= 0f) {
            // بعض الأنظمة ترجع المدى بالمتر وبعضها بالكيلومتر
            val km = if (rangeRaw > 1500f) rangeRaw / 1000f else rangeRaw
            km.roundToInt()
        } else current.baseRangeCltcKm

        return current.copy(
            speedKmh = newSpeedKmh,
            batteryPercent = newBattery,
            baseRangeCltcKm = newRangeKm
        )
    }

    private fun readFloat(mgr: Any, propId: Int): Float? = runCatching {
        val valueObj = mgr.javaClass
            .getMethod("getFloatProperty", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)
            .invoke(mgr, propId, 0) as? Float
        valueObj ?: readPropertyValue(mgr, propId)?.let { (it as? Number)?.toFloat() }
    }.getOrNull()

    private fun readInt(mgr: Any, propId: Int): Int? = runCatching {
        val valueObj = mgr.javaClass
            .getMethod("getIntProperty", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)
            .invoke(mgr, propId, 0) as? Int
        valueObj ?: readPropertyValue(mgr, propId)?.let { (it as? Number)?.toInt() }
    }.getOrNull()

    private fun readPropertyValue(mgr: Any, propId: Int): Any? = runCatching {
        val propValue = mgr.javaClass
            .getMethod("getProperty", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)
            .invoke(mgr, propId, 0) ?: return null
        propValue.javaClass.getMethod("getValue").invoke(propValue)
    }.getOrNull()

    fun disconnect() {
        runCatching {
            carInstance?.javaClass?.getMethod("disconnect")?.invoke(carInstance)
        }
        propertyManager = null
        carInstance = null
    }
}
